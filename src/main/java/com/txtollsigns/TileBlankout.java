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

public class TileBlankout extends TileEntity implements Wired {

    private int[] link;

    @Override
    public int[] getLink() {
        return link;
    }

    @Override
    public void setLink(int[] value) {
        link = value;
    }

    public final BlankoutSetup setup = new BlankoutSetup();

    /** Where the case hangs, from the bottom center of its block. */
    public float centerY() {
        float half = BlankoutSetup.BLOCKS[setup.size] / 2F;
        return setup.mount == BlankoutSetup.ARM ? 1.5F
            : setup.mount == BlankoutSetup.POST ? half + 0.25F : 0.5F;
    }

    public float centerZ() {
        return setup.mount == BlankoutSetup.ARM ? 0.25F : setup.mount == BlankoutSetup.SIDE ? -0.6F : 0F;
    }

    public AxisAlignedBB clickBox() {
        double half = BlankoutSetup.BLOCKS[setup.size] / 2D, cy = centerY();
        return Editable.box(this, half, cy - half, cy + half, centerZ());
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setTag("blankout", setup.write());
        Wire.write(tag, link);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        setup.read(tag.getCompoundTag("blankout"));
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
