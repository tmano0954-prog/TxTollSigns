package com.txtollsigns;

import com.txdotapi.Wired;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class TileGuide extends TileEntity implements Wired {

    private int[] link;

    @Override
    public int[] getLink() {
        return link;
    }

    @Override
    public void setLink(int[] value) {
        link = value;
        powerChecked = -100;
    }

    /** How far in front of the block's center the sign face sits. Negative is toward the gantry behind it. */
    public static final float FACE = -0.3F;

    public final GuideData data = new GuideData();
    /** Cached by the renderer so the power search runs once a second, not every frame. */
    public long powerChecked = -100;
    public boolean powered = true;
    public String toll = "";

    /** Where the face is, counting the sign's length. */
    public float face() {
        return FACE + data.length - 1;
    }

    public void apply(NBTTagCompound tag) {
        data.read(tag);
        markDirty();
        if (worldObj != null) worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setTag("guide", data.write());
        Wire.write(tag, link);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        if (tag.hasKey("guide")) data.read(tag.getCompoundTag("guide"));
        link = Wire.read(tag);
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
    @SideOnly(Side.CLIENT)
    public AxisAlignedBB getRenderBoundingBox() {
        int w = data.width + data.length, h = data.height + 3;
        return Wire.reach(
            AxisAlignedBB
                .getBoundingBox(xCoord - w, yCoord - h, zCoord - w, xCoord + w + 1, yCoord + h + 1, zCoord + w + 1),
            link);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public double getMaxRenderDistanceSquared() {
        return 192D * 192D;
    }
}
