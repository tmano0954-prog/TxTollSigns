package com.txrail;

import java.util.List;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** A block with a settings menu. Settings can be set by players; state is worked out by the server. */
public abstract class TileBase extends TileEntity implements Menu {

    /** Degrees turned; 0 faces south. */
    public int angle;
    public float size = 1F;
    private static final float[] SIZES = { 0.75F, 1F, 1.25F, 1.5F };

    public void writeSettings(NBTTagCompound t) {
        t.setInteger("angle", angle);
        t.setFloat("size", size);
    }

    public void readSettings(NBTTagCompound t) {
        angle = (t.getInteger("angle") % 360 + 360) % 360;
        size = t.hasKey("size") ? Math.max(0.5F, Math.min(2F, t.getFloat("size"))) : 1F;
    }

    protected void writeState(NBTTagCompound t) {}

    protected void readState(NBTTagCompound t) {}

    public void options(List<Option> list) {
        angleOptions(list);
        list.add(new Option() {

            public String label() {
                return "Size: " + Math.round(size * 100) + "%";
            }

            public void next() {
                for (int i = 0; i < SIZES.length; i++) {
                    if (SIZES[i] > size + 0.01F) {
                        size = SIZES[i];
                        return;
                    }
                }
                size = SIZES[0];
            }
        });
    }

    protected void angleOptions(List<Option> list) {
        list.add(new Option() {

            public String label() {
                return "Angle: " + angle + " (+15)";
            }

            public void next() {
                angle = (angle + 15) % 360;
            }
        });
        list.add(new Option() {

            public String label() {
                return "Nudge angle +5";
            }

            public void next() {
                angle = (angle + 5) % 360;
            }
        });
    }

    /** Labels of the text boxes in the menu, and their contents. */
    public String[] textLabels() {
        return new String[0];
    }

    public String[] texts() {
        return new String[0];
    }

    protected static String clip(String s) {
        return s.length() > 32 ? s.substring(0, 32) : s;
    }

    public String title() {
        return "Crossing Equipment";
    }

    public Menu editCopy() {
        try {
            TileBase copy = getClass().newInstance();
            NBTTagCompound tag = new NBTTagCompound();
            writeSettings(tag);
            copy.readSettings(tag);
            return copy;
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    public void done(Menu edited) {
        NBTTagCompound tag = new NBTTagCompound();
        ((TileBase) edited).writeSettings(tag);
        TxRail.network.sendToServer(new MessageConfig(this, tag));
    }

    public void sync() {
        markDirty();
        if (worldObj != null) worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        writeSettings(tag);
        writeState(tag);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        readSettings(tag);
        readState(tag);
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
        return AxisAlignedBB
            .getBoundingBox(xCoord - 24, yCoord - 1, zCoord - 24, xCoord + 25, yCoord + 16, zCoord + 25);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public double getMaxRenderDistanceSquared() {
        return 160D * 160D;
    }
}
