package com.txrail;

import java.util.List;

import net.minecraft.nbt.NBTTagCompound;

/** A whole mast in one block: a flasher post, a gate, or one of the three cantilevers. */
public class TileAssembly extends TileCrossing {

    /** One of the BlockPart kinds. */
    public int kind;
    public boolean front = true, back = true, overhead = true, ringing = true, black, right;
    public int width = 6;

    public boolean hasLamps() {
        return kind != BlockPart.ARM;
    }

    @Override
    protected boolean hasBell() {
        return ringing && kind != BlockPart.ARM;
    }

    @Override
    public void writeSettings(NBTTagCompound t) {
        super.writeSettings(t);
        t.setInteger("kind", kind);
        t.setBoolean("front", front);
        t.setBoolean("back", back);
        t.setBoolean("overhead", overhead);
        t.setBoolean("ringing", ringing);
        t.setBoolean("black", black);
        t.setBoolean("right", right);
        t.setInteger("width", width);
    }

    @Override
    public void readSettings(NBTTagCompound t) {
        super.readSettings(t);
        size = 1F;
        // What kind of mast it is never changes once placed.
        if (kind == 0) kind = t.getInteger("kind");
        if (!t.hasKey("front")) return;
        front = t.getBoolean("front");
        back = t.getBoolean("back");
        overhead = t.getBoolean("overhead");
        ringing = t.getBoolean("ringing");
        black = t.getBoolean("black");
        right = t.getBoolean("right");
        width = Math.max(3, Math.min(16, t.getInteger("width")));
    }

    @Override
    public void options(List<Option> list) {
        angleOptions(list);
        if (kind == BlockPart.ARM) return;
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
        if (kind == BlockPart.ARM_SIGNAL) list.add(new Option() {

            public String label() {
                return "Overhead lights: " + onOff(overhead);
            }

            public void next() {
                overhead = !overhead;
            }
        });
        list.add(new Option() {

            public String label() {
                return "Bell: " + onOff(ringing);
            }

            public void next() {
                ringing = !ringing;
            }
        });
        list.add(new Option() {

            public String label() {
                return "Crossbuck: " + (black ? "black" : "white");
            }

            public void next() {
                black = !black;
            }
        });
        if (kind != BlockPart.GATE_POST) return;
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
