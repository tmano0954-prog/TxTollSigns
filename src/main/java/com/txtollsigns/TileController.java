package com.txtollsigns;

import net.minecraft.nbt.NBTTagCompound;

public class TileController extends TileStructure {

    public String price = "$0.00";
    public final Timing timing = new Timing();
    /** Which phases have lights with turn arrows, and how many lights each has; refreshed once a second. */
    public final boolean[] arrows = new boolean[2];
    public final int[] lights = new int[2];
    private long counted = -100;

    public void setPrice(String value) {
        price = GuideData.clean(value);
        changed();
    }

    public void setTiming(NBTTagCompound tag) {
        timing.read(tag);
        // Repeats start over each time the box is set.
        if (worldObj != null) timing.start = worldObj.getTotalWorldTime() / 20D;
        changed();
    }

    private void changed() {
        markDirty();
        if (worldObj != null) worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
    }

    /** Looks over the lights wired to this box. */
    public void count() {
        long now = worldObj.getTotalWorldTime();
        if (now - counted < 20 && now >= counted) return;
        counted = now;
        arrows[0] = arrows[1] = false;
        lights[0] = lights[1] = 0;
        for (Object o : worldObj.loadedTileEntityList) {
            if (!(o instanceof TileSignal)) continue;
            TileSignal s = (TileSignal) o;
            int[] l = s.getLink();
            if (l == null || l[0] != xCoord || l[1] != yCoord || l[2] != zCoord) continue;
            lights[s.setup.phase]++;
            if (s.setup.hasTurnArrow()) arrows[s.setup.phase] = true;
        }
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setString("price", price);
        tag.setTag("timing", timing.write());
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        price = GuideData.clean(tag.getString("price"));
        timing.read(tag.getCompoundTag("timing"));
    }
}
