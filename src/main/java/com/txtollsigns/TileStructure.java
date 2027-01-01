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

/** Lets a structure be drawn from its OBJ model, and holds its wire if it has one. */
public class TileStructure extends TileEntity implements Wired {

    public long powerChecked = -100;
    public boolean powered;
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

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        Wire.write(tag, link);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        setLink(Wire.read(tag));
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

    // Several models reach past their own block (curve, pylon, raised letters).
    @Override
    @SideOnly(Side.CLIENT)
    public AxisAlignedBB getRenderBoundingBox() {
        return Wire.reach(
            AxisAlignedBB
                .getBoundingBox(xCoord - 8, yCoord - 1, zCoord - 8, xCoord + 9, yCoord + 10, zCoord + 9),
            link);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public double getMaxRenderDistanceSquared() {
        return 128D * 128D;
    }
}
