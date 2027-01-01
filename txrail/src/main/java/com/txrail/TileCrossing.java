package com.txrail;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

/** Equipment a control box switches on and off. */
public abstract class TileCrossing extends TileBase {

    /** Ticks before a raised gate starts down, and how long it takes to move. */
    public static final int GATE_DELAY = 60, GATE_TIME = 100;

    public int[] link;

    private boolean active;
    private long changedAt = -1000;
    /** How far down the gate was (0 to 1) when the crossing last changed. */
    private float from;

    public boolean flashing(long time) {
        return active || down(time) > 0F;
    }

    /** Whether this piece of equipment rings while the crossing is on. */
    protected boolean hasBell() {
        return false;
    }

    public float down(float time) {
        float t = time - changedAt;
        if (!active) return Math.max(0F, from - Math.max(0F, t) / GATE_TIME);
        if (from <= 0F) t -= GATE_DELAY;
        return Math.min(1F, from + Math.max(0F, t) / GATE_TIME);
    }

    @Override
    public void updateEntity() {
        long now = worldObj.getTotalWorldTime();
        if (worldObj.isRemote) {
            if (hasBell() && now % 5 == 0 && flashing(now)) worldObj.playSound(
                xCoord + 0.5D,
                yCoord + 3D,
                zCoord + 0.5D,
                TxRail.ID + ":crossing_bell",
                1.6F,
                1F,
                false);
            return;
        }
        if (now % 5 != 0) return;
        boolean wanted = false;
        if (link != null) {
            if (!worldObj.blockExists(link[0], link[1], link[2])) return;
            TileEntity te = worldObj.getTileEntity(link[0], link[1], link[2]);
            if (te instanceof TileControl) wanted = ((TileControl) te).active;
        }
        if (wanted == active) return;
        from = down(now);
        active = wanted;
        changedAt = now;
        sync();
    }

    @Override
    protected void writeState(NBTTagCompound t) {
        if (link != null) t.setIntArray("link", link);
        t.setBoolean("active", active);
        t.setLong("changedAt", changedAt);
        t.setFloat("from", from);
    }

    @Override
    protected void readState(NBTTagCompound t) {
        int[] l = t.getIntArray("link");
        link = l.length == 3 ? l : null;
        active = t.getBoolean("active");
        changedAt = t.getLong("changedAt");
        from = t.getFloat("from");
    }
}
