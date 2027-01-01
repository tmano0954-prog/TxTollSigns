package com.txrail;

import java.util.List;

import net.minecraft.nbt.NBTTagCompound;

/** A crossing sign on a post. */
public class TileMarker extends TileBase {

    public static final String[] NAMES = { "Crossbuck", "STOP", "Do not stop on tracks", "No turn on red",
        "Stop here on red", "No train horn", "Emergency (blue)", "Advance warning", "Your own text" };

    public int type;
    private final String[] texts = { "", "", "" };

    @Override
    public void writeSettings(NBTTagCompound t) {
        super.writeSettings(t);
        t.setInteger("type", type);
        for (int i = 0; i < texts.length; i++) {
            t.setString("text" + i, texts[i]);
        }
    }

    @Override
    public void readSettings(NBTTagCompound t) {
        super.readSettings(t);
        type = Math.max(0, Math.min(NAMES.length - 1, t.getInteger("type")));
        for (int i = 0; i < texts.length; i++) {
            texts[i] = clip(t.getString("text" + i));
        }
    }

    @Override
    public String[] textLabels() {
        return new String[] { "Line 1", "Line 2", "Line 3" };
    }

    @Override
    public String[] texts() {
        return texts;
    }

    @Override
    public void options(List<Option> list) {
        super.options(list);
        list.add(new Option() {

            public String label() {
                return NAMES[type];
            }

            public void next() {
                type = (type + 1) % NAMES.length;
            }
        });
    }
}
