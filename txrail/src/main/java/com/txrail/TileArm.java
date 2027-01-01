package com.txrail;

import java.util.List;

import net.minecraft.nbt.NBTTagCompound;

/** A cantilever truss reaching over the road. */
public class TileArm extends TileCrossing {

    public int arm = 8, pairs = 2;
    public boolean crossbuck, black;

    @Override
    public void writeSettings(NBTTagCompound t) {
        super.writeSettings(t);
        t.setInteger("arm", arm);
        t.setInteger("pairs", pairs);
        t.setBoolean("crossbuck", crossbuck);
        t.setBoolean("black", black);
    }

    @Override
    public void readSettings(NBTTagCompound t) {
        super.readSettings(t);
        if (!t.hasKey("arm")) return;
        arm = Math.max(3, Math.min(16, t.getInteger("arm")));
        pairs = Math.max(0, Math.min(3, t.getInteger("pairs")));
        crossbuck = t.getBoolean("crossbuck");
        black = t.getBoolean("black");
    }

    @Override
    public void options(List<Option> list) {
        super.options(list);
        list.add(new Option() {

            public String label() {
                return "Arm length: " + arm;
            }

            public void next() {
                arm = arm >= 16 ? 3 : arm + 1;
            }
        });
        list.add(new Option() {

            public String label() {
                return "Light pairs: " + pairs;
            }

            public void next() {
                pairs = (pairs + 1) % 4;
            }
        });
        list.add(new Option() {

            public String label() {
                return "Crossbuck: " + onOff(crossbuck);
            }

            public void next() {
                crossbuck = !crossbuck;
            }
        });
        list.add(new Option() {

            public String label() {
                return "Crossbuck color: " + (black ? "black" : "white");
            }

            public void next() {
                black = !black;
            }
        });
    }
}
