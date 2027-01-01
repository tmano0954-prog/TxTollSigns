package com.txtollsigns;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

import com.txdotapi.TrainDetector;

public class TileController extends TileStructure {

    public static final String[] TRAIN_MODES = { "every light red", "phase A keeps green, turns red",
        "phase B keeps green, turns red" };
    /** The railroad crossing this box is interconnected with, or null. */
    public int[] rail;
    public int railMode;
    public boolean train;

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

    /** { through, turn } of a phase, with a train at the linked crossing taking priority. */
    public int[] state(int phase, double time) {
        int[] state = timing.state(phase, arrows[0], arrows[1], time);
        if (!train) return state;
        // No turning toward the tracks; the parallel street may keep going straight.
        return new int[] { railMode == phase + 1 ? Timing.GREEN : Timing.RED, Timing.RED };
    }

    public void interconnect(int[] crossing) {
        boolean same = rail != null && rail[0] == crossing[0] && rail[1] == crossing[1] && rail[2] == crossing[2];
        railMode = same ? (railMode + 1) % TRAIN_MODES.length : 0;
        rail = crossing;
        changed();
    }

    @Override
    public void updateEntity() {
        if (worldObj.isRemote || rail == null || worldObj.getTotalWorldTime() % 5 != 0) return;
        if (!worldObj.blockExists(rail[0], rail[1], rail[2])) return;
        TileEntity te = worldObj.getTileEntity(rail[0], rail[1], rail[2]);
        boolean now = te instanceof TrainDetector && ((TrainDetector) te).trainApproaching();
        if (now == train) return;
        train = now;
        changed();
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
        if (rail != null) tag.setIntArray("rail", rail.clone());
        tag.setInteger("railMode", railMode);
        tag.setBoolean("train", train);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        price = GuideData.clean(tag.getString("price"));
        timing.read(tag.getCompoundTag("timing"));
        int[] r = tag.getIntArray("rail");
        rail = r.length == 3 ? r : null;
        railMode = Math.max(0, Math.min(TRAIN_MODES.length - 1, tag.getInteger("railMode")));
        train = tag.getBoolean("train");
    }
}
