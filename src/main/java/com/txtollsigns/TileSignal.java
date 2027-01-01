package com.txtollsigns;

import com.txdotapi.Editable;

import com.txdotapi.Wired;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class TileSignal extends TileEntity implements Wired {

    private int[] link;

    @Override
    public int[] getLink() {
        return link;
    }

    @Override
    public void setLink(int[] value) {
        link = value;
    }

    public final SignalSetup setup = new SignalSetup();

    /** Where the head is, for clicking on it: it often hangs outside its own block. */
    public AxisAlignedBB clickBox() {
        double w = setup.across() * 0.19D + 0.08D, h = setup.tall() * 0.19D + 0.08D;
        double cy = setup.mount == 0 ? h + 0.12D : setup.mount == 1 ? 1.5D : 0.5D;
        double cz = setup.mount == 1 ? 0.23D : setup.mount == 2 ? -0.6D : 0D;
        return Editable.box(this, w, cy - h, cy + h, cz);
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setTag("signal", setup.write());
        Wire.write(tag, link);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        setup.read(tag.getCompoundTag("signal"));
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
        return Wire.reach(
            AxisAlignedBB.getBoundingBox(xCoord - 2, yCoord - 2, zCoord - 2, xCoord + 3, yCoord + 4, zCoord + 3),
            link);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public double getMaxRenderDistanceSquared() {
        return 128D * 128D;
    }
}
