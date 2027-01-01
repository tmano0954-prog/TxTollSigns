package com.txrail;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityMinecart;
import net.minecraft.nbt.NBTTagCompound;

import com.txdotapi.TrainDetector;

/** The signal bungalow: watches for trains and tells the linked masts what to do. */
public class TileControl extends TileBase implements TrainDetector {

    public static final String[] MODES = { "Automatic", "Redstone only", "Forced on", "Off" };
    private static final int[] RANGES = { 16, 32, 48, 64, 96, 128 };
    private static final int[] DELAYS = { 2, 4, 6, 10, 15 };

    public int mode, range = 48, delay = 4;
    public boolean parked, output;
    private final String[] texts = { "RIVER BEND BOULEVARD", "252.64", "848267L", "1-800-848-8715", "U.P.R.R.",
        "TRAFFIC INTERCONNECT" };

    public boolean active;
    private long lastSeen = -100000;
    private Map<Integer, double[]> spots = new HashMap<Integer, double[]>();

    @Override
    public boolean trainApproaching() {
        return active;
    }

    @Override
    public void updateEntity() {
        if (worldObj.isRemote) return;
        long now = worldObj.getTotalWorldTime();
        if (now % 5 != 0) return;
        boolean powered = !output && worldObj.isBlockIndirectlyGettingPowered(xCoord, yCoord, zCoord);
        if (powered || mode == 0 && trainNear()) lastSeen = now;
        boolean next = mode == 2 || mode != 3 && now - lastSeen <= delay * 20;
        if (next == active) return;
        active = next;
        sync();
        worldObj.notifyBlocksOfNeighborChange(xCoord, yCoord, zCoord, getBlockType());
    }

    private static boolean isTrain(Entity e) {
        return e instanceof EntityMinecart || e.getClass()
            .getName()
            .startsWith("cam72cam.");
    }

    private boolean trainNear() {
        Map<Integer, double[]> seen = new HashMap<Integer, double[]>();
        boolean found = false;
        for (Object o : worldObj.loadedEntityList) {
            Entity e = (Entity) o;
            if (!isTrain(e)) continue;
            double dx = e.posX - xCoord, dz = e.posZ - zCoord;
            if (dx * dx + dz * dz > (double) range * range || Math.abs(e.posY - yCoord) > 12) continue;
            double[] last = spots.get(e.getEntityId());
            seen.put(e.getEntityId(), new double[] { e.posX, e.posZ });
            boolean moving = last != null && Math.abs(e.posX - last[0]) + Math.abs(e.posZ - last[1]) > 0.02D;
            if (parked || moving) found = true;
        }
        spots = seen;
        return found;
    }

    @Override
    public void writeSettings(NBTTagCompound t) {
        super.writeSettings(t);
        t.setInteger("mode", mode);
        t.setInteger("range", range);
        t.setInteger("delay", delay);
        t.setBoolean("parked", parked);
        t.setBoolean("output", output);
        for (int i = 0; i < texts.length; i++) {
            t.setString("text" + i, texts[i]);
        }
    }

    @Override
    public void readSettings(NBTTagCompound t) {
        super.readSettings(t);
        if (!t.hasKey("mode")) return;
        mode = Math.max(0, Math.min(MODES.length - 1, t.getInteger("mode")));
        range = Math.max(16, Math.min(128, t.getInteger("range")));
        delay = Math.max(2, Math.min(15, t.getInteger("delay")));
        parked = t.getBoolean("parked");
        output = t.getBoolean("output");
        for (int i = 0; i < texts.length; i++) {
            if (t.hasKey("text" + i)) texts[i] = clip(t.getString("text" + i));
        }
    }

    @Override
    protected void writeState(NBTTagCompound t) {
        t.setBoolean("active", active);
    }

    @Override
    protected void readState(NBTTagCompound t) {
        active = t.getBoolean("active");
    }

    @Override
    public String[] textLabels() {
        return new String[] { "Road name", "Milepost", "DOT number", "Hotline", "Railroad", "Blue label" };
    }

    @Override
    public String[] texts() {
        return texts;
    }

    private static int after(int[] values, int now) {
        for (int v : values) {
            if (v > now) return v;
        }
        return values[0];
    }

    @Override
    public void options(List<Option> list) {
        super.options(list);
        list.add(new Option() {

            public String label() {
                return "Mode: " + MODES[mode];
            }

            public void next() {
                mode = (mode + 1) % MODES.length;
            }
        });
        list.add(new Option() {

            public String label() {
                return "Detects: " + range + " blocks";
            }

            public void next() {
                range = after(RANGES, range);
            }
        });
        list.add(new Option() {

            public String label() {
                return "Clear delay: " + delay + " s";
            }

            public void next() {
                delay = after(DELAYS, delay);
            }
        });
        list.add(new Option() {

            public String label() {
                return "Parked trains: " + (parked ? "count" : "ignored");
            }

            public void next() {
                parked = !parked;
            }
        });
        list.add(new Option() {

            public String label() {
                return "Redstone: " + (output ? "output" : "input");
            }

            public void next() {
                output = !output;
            }
        });
    }
}
