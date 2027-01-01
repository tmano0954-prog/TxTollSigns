package com.txtollsigns;

import net.minecraft.nbt.NBTTagCompound;

/**
 * The signal program of a control box. Two phases take turns: A (main street) and B (cross street). Each runs
 * turn arrow, arrow yellow, green, yellow, then the all-red delay. Everything is worked out from the world clock,
 * so lights wired to one box stay in step.
 */
public class Timing {

    public static final int OFF = 0, AUTO = 1, MANUAL = 2, FLASH_RED = 3, FLASH_YELLOW = 4;
    public static final String[] MODES = { "Off", "Auto", "Manual", "Flash red", "Flash yellow" };
    /** Seconds: green, yellow, delay, turn arrow, arrow yellow, start offset. */
    public static final String[] NAMES = { "Green", "Yellow", "Delay (all red)", "Turn arrow", "Arrow yellow",
        "Start offset" };
    public static final int[] AUTO_SECONDS = { 20, 4, 2, 8, 3, 0 };
    /** States of a movement: red, yellow, green, turn allowed after yielding, and that permission ending. */
    public static final int RED = 0, YELLOW = 1, GREEN = 2, YIELD = 3, CLEARING = 4;

    public int mode = AUTO;
    /** How many times the program runs before the lights stay red; 0 runs for ever. */
    public int repeat;
    /** World time, in seconds, when the box was last set. Repeats count from here. */
    public double start;
    public final int[] seconds = AUTO_SECONDS.clone();

    public int[] active() {
        return mode == MANUAL ? seconds : AUTO_SECONDS;
    }

    /** How long a phase lasts; the arrow part is skipped when none of its lights has a turn arrow. */
    public int length(boolean arrows) {
        int[] s = active();
        return (arrows ? s[3] + s[4] : 0) + s[0] + s[1] + s[2];
    }

    /** { through, turn } states of one phase at a time in seconds. */
    public int[] state(int phase, boolean arrowsA, boolean arrowsB, double time) {
        int[] s = active();
        int a = length(arrowsA), cycle = a + length(arrowsB);
        if (cycle <= 0) return new int[] { RED, RED };
        if (repeat > 0 && (time < start + s[5] || time >= start + s[5] + (double) repeat * cycle))
            return new int[] { RED, RED };
        double t = (time - (repeat > 0 ? start : 0D) - s[5]) % cycle;
        if (t < 0) t += cycle;
        if (phase != (t < a ? 0 : 1)) return new int[] { RED, RED };
        if (phase == 1) t -= a;
        if (phase == 0 ? arrowsA : arrowsB) {
            if (t < s[3]) return new int[] { RED, GREEN };
            if (t < s[3] + s[4]) return new int[] { RED, YELLOW };
            t -= s[3] + s[4];
        }
        if (t < s[0]) return new int[] { GREEN, YIELD };
        if (t < s[0] + s[1]) return new int[] { YELLOW, CLEARING };
        return new int[] { RED, RED };
    }

    public NBTTagCompound write() {
        NBTTagCompound t = new NBTTagCompound();
        t.setInteger("mode", mode);
        t.setInteger("repeat", repeat);
        t.setDouble("start", start);
        t.setIntArray("seconds", seconds.clone());
        return t;
    }

    public void read(NBTTagCompound t) {
        if (!t.hasKey("mode")) return;
        mode = Math.max(0, Math.min(MODES.length - 1, t.getInteger("mode")));
        repeat = Math.max(0, Math.min(999, t.getInteger("repeat")));
        start = t.getDouble("start");
        int[] s = t.getIntArray("seconds");
        for (int i = 0; i < seconds.length && i < s.length; i++) {
            seconds[i] = Math.max(0, Math.min(999, s[i]));
        }
    }
}
