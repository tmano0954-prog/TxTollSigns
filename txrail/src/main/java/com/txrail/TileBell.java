package com.txrail;

import java.util.List;

import net.minecraft.nbt.NBTTagCompound;

/** The bell on top of a mast. */
public class TileBell extends TileCrossing {

    public boolean ringing = true;

    @Override
    public void writeSettings(NBTTagCompound t) {
        super.writeSettings(t);
        t.setBoolean("ringing", ringing);
    }

    @Override
    public void readSettings(NBTTagCompound t) {
        super.readSettings(t);
        ringing = !t.hasKey("ringing") || t.getBoolean("ringing");
    }

    @Override
    protected boolean hasBell() {
        return ringing;
    }

    @Override
    public void options(List<Option> list) {
        super.options(list);
        list.add(new Option() {

            public String label() {
                return "Bell: " + onOff(ringing);
            }

            public void next() {
                ringing = !ringing;
            }
        });
    }
}
