package com.txtollsigns;

import com.txdotapi.Editable;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class TileStreet extends TileEntity {

    public final StreetSetup setup = new StreetSetup();

    /** Where the panel is, for clicking on it: it often hangs outside its own block. */
    public AxisAlignedBB clickBox() {
        double y = setup.mount == StreetSetup.ARM ? 1.5D : setup.mount == StreetSetup.POST ? 0.8D : 0.5D;
        double z = setup.mount == StreetSetup.ARM ? 0.13D : setup.mount == StreetSetup.SIDE ? -0.8D : 0D;
        // Rough half width: wide enough for any text without measuring it on the server.
        double half = Math.max(1D, setup.name.length() * 0.11D + 0.4D);
        return Editable.box(this, half, y - 0.3D, y + 0.3D, z);
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setTag("street", setup.write());
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        setup.read(tag.getCompoundTag("street"));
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
        return AxisAlignedBB.getBoundingBox(xCoord - 4, yCoord - 1, zCoord - 4, xCoord + 5, yCoord + 3, zCoord + 5);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public double getMaxRenderDistanceSquared() {
        return 128D * 128D;
    }
}
