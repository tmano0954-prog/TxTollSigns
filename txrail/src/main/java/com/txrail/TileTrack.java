package com.txrail;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;

import cpw.mods.fml.common.Optional;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import trackapi.lib.ITrackV2;
import trackapi.lib.PathingData;

/** One block of track. Trains from Immersive Railroading ask it, through TrackAPI, where to go next. */
@Optional.Interface(iface = "trackapi.lib.ITrackV2", modid = "trackapi")
public class TileTrack extends TileEntity implements ITrackV2 {

    /** Every piece that runs through this block. */
    public final List<TrackSpec> pieces = new ArrayList<TrackSpec>();
    /** The drawing kept by the renderer. */
    public int displayList = -1;
    public boolean redraw = true;
    /** The block a sunk piece replaced here, put back when the track is lifted. */
    public String under = "";
    public int underMeta;

    public boolean flush() {
        for (TrackSpec piece : pieces) {
            if (piece.flush) return true;
        }
        return false;
    }

    public boolean crossing() {
        for (TrackSpec piece : pieces) {
            if (piece.crossing > 0) return true;
        }
        return false;
    }

    /** Whether this block draws a whole piece, and so must be kept in view from far off. */
    private boolean master() {
        for (TrackSpec s : pieces) {
            if (s.master[0] == xCoord && s.master[1] == yCoord && s.master[2] == zCoord) return true;
        }
        return false;
    }

    @Override
    @Optional.Method(modid = "trackapi")
    public double[] getTrackGauges() {
        return new double[] { TrackSpec.GAUGES[pieces.isEmpty() ? 0 : pieces.get(0).gauge] };
    }

    @Override
    @Optional.Method(modid = "trackapi")
    public <D extends PathingData> void getNextPosition(D data, Vec3 motion, double gauge) {
        if (pieces.isEmpty()) return;
        List<TrackPath> all = new ArrayList<TrackPath>();
        int favored = -1;
        for (TrackSpec piece : pieces) {
            TrackPath[] paths = piece.paths();
            // Switches and wyes have a chosen route.
            if (piece.type >= 5 && piece.type <= 7) favored = all.size() + (piece.diverge ? 1 : 0);
            for (TrackPath p : paths) {
                all.add(p);
            }
        }
        Vec3 pos = data.getPos();
        double[] next = TrackPath.move(all.toArray(new TrackPath[0]), favored, pos.xCoord, pos.zCoord, motion.xCoord,
            motion.zCoord);
        data.setPos(Vec3.createVectorHelper(next[0], pieces.get(0)
            .railTop(), next[1]));
    }

    public void sync() {
        markDirty();
        if (worldObj != null) worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        NBTTagList list = new NBTTagList();
        for (TrackSpec piece : pieces) {
            list.appendTag(piece.write());
        }
        tag.setTag("pieces", list);
        tag.setString("under", under);
        tag.setInteger("underMeta", underMeta);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        pieces.clear();
        under = tag.getString("under");
        underMeta = tag.getInteger("underMeta");
        NBTTagList list = tag.getTagList("pieces", 10);
        for (int i = 0; i < list.tagCount(); i++) {
            pieces.add(TrackSpec.read(list.getCompoundTagAt(i)));
        }
        redraw = true;
    }

    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound tag = new NBTTagCompound();
        writeToNBT(tag);
        return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 0, tag);
    }

    @Override
    public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity packet) {
        readFromNBT(packet.func_148857_g());
    }

    @Override
    public boolean canUpdate() {
        return false;
    }

    @Override
    public void invalidate() {
        super.invalidate();
        freeDrawing();
    }

    @Override
    public void onChunkUnload() {
        freeDrawing();
    }

    private void freeDrawing() {
        if (displayList >= 0) TxRail.proxy.deleteList(displayList);
        displayList = -1;
        redraw = true;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public AxisAlignedBB getRenderBoundingBox() {
        if (!master()) return AxisAlignedBB.getBoundingBox(xCoord, yCoord, zCoord, xCoord + 1, yCoord + 2, zCoord + 1);
        return AxisAlignedBB
            .getBoundingBox(xCoord - 100, yCoord - 1, zCoord - 100, xCoord + 101, yCoord + 2, zCoord + 101);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public double getMaxRenderDistanceSquared() {
        return 192D * 192D;
    }
}
