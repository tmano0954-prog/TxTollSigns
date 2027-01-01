package com.txrail;

import java.util.List;

import net.minecraft.nbt.NBTTagCompound;

/** A crossbuck on its own length of pole. */
public class TileBuck extends TileBase {

    public boolean black;
    public int tracks = 1;

    @Override
    public void writeSettings(NBTTagCompound t) {
        super.writeSettings(t);
        t.setBoolean("black", black);
        t.setInteger("tracks", tracks);
    }

    @Override
    public void readSettings(NBTTagCompound t) {
        super.readSettings(t);
        black = t.getBoolean("black");
        tracks = Math.max(1, Math.min(4, t.getInteger("tracks")));
    }

    @Override
    public void options(List<Option> list) {
        super.options(list);
        list.add(new Option() {

            public String label() {
                return "Color: " + (black ? "black" : "white");
            }

            public void next() {
                black = !black;
            }
        });
        list.add(new Option() {

            public String label() {
                return "Tracks plate: " + (tracks < 2 ? "none" : tracks + " TRACKS");
            }

            public void next() {
                tracks = tracks % 4 + 1;
            }
        });
    }
}
