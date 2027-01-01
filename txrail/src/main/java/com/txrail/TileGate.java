package com.txrail;

import java.util.List;

import net.minecraft.nbt.NBTTagCompound;

/** A gate arm and its mechanism. */
public class TileGate extends TileCrossing {

    public int width = 6;
    public boolean right;

    @Override
    public void writeSettings(NBTTagCompound t) {
        super.writeSettings(t);
        t.setInteger("width", width);
        t.setBoolean("right", right);
    }

    @Override
    public void readSettings(NBTTagCompound t) {
        super.readSettings(t);
        width = t.hasKey("width") ? Math.max(3, Math.min(16, t.getInteger("width"))) : 6;
        right = t.getBoolean("right");
    }

    @Override
    public void options(List<Option> list) {
        super.options(list);
        list.add(new Option() {

            public String label() {
                return "Gate width: " + width + " blocks";
            }

            public void next() {
                width = width >= 16 ? 3 : width + 1;
            }
        });
        list.add(new Option() {

            public String label() {
                return "Arm goes: " + (right ? "right" : "left");
            }

            public void next() {
                right = !right;
            }
        });
    }
}
