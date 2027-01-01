package com.txrail;

import java.util.List;

import net.minecraft.nbt.NBTTagCompound;

/** A pair of flashing lamps on each side. */
public class TileLights extends TileCrossing {

    public boolean front = true, back = true;

    @Override
    public void writeSettings(NBTTagCompound t) {
        super.writeSettings(t);
        t.setBoolean("front", front);
        t.setBoolean("back", back);
    }

    @Override
    public void readSettings(NBTTagCompound t) {
        super.readSettings(t);
        front = !t.hasKey("front") || t.getBoolean("front");
        back = !t.hasKey("back") || t.getBoolean("back");
    }

    @Override
    public void options(List<Option> list) {
        super.options(list);
        list.add(new Option() {

            public String label() {
                return "Front lights: " + onOff(front);
            }

            public void next() {
                front = !front;
            }
        });
        list.add(new Option() {

            public String label() {
                return "Back lights: " + onOff(back);
            }

            public void next() {
                back = !back;
            }
        });
    }
}
