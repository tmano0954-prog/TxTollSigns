package com.txtollsigns;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

/** How one traffic light is built. Kept on the held item and on the placed block. */
public class SignalSetup {

    public static final int MAX = 5;
    public static final String[] COLORS = { "red", "yellow", "green", "flash" };
    public static final String[] COLOR_NAMES = { "Red", "Yellow", "Green", "Flashing yellow" };
    public static final String[] SHAPES = { "ball", "left", "right", "uturn_left", "uturn_right", "up_left",
        "up_right", "straight" };
    public static final String[] MOUNTS = { "Post top", "Under arm", "Side of pole" };
    public static final String[] LAYOUTS = { "Vertical", "Horizontal", "Doghouse (5)" };
    public static final int VERTICAL = 0, HORIZONTAL = 1, DOGHOUSE = 2;
    private static final float[][] DOG = { { 0F, 1F }, { -0.5F, 0F }, { 0.5F, 0F }, { -0.5F, -1F }, { 0.5F, -1F } };

    public int sections = 3, mount, layout, phase;
    /** A bulb is color * 8 + shape. Top to bottom, or left to right. */
    public final int[] bulbs = { 0, 8, 16, 17, 17 };
    public boolean backplate = true, yellowEdge = true, yellowBody;

    public int count() {
        return layout == DOGHOUSE ? 5 : sections;
    }

    /** Width and height of the head, in sections. */
    public int across() {
        return layout == VERTICAL ? 1 : layout == HORIZONTAL ? sections : 2;
    }

    public int tall() {
        return layout == VERTICAL ? sections : layout == HORIZONTAL ? 1 : 3;
    }

    /** Where a section sits from the middle of the head, in sections; up is positive. */
    public float[] place(int i) {
        if (layout == DOGHOUSE) return DOG[i];
        float off = i - (sections - 1) / 2F;
        return layout == HORIZONTAL ? new float[] { off, 0F } : new float[] { 0F, -off };
    }

    public boolean hasTurnArrow() {
        for (int i = 0; i < count(); i++) {
            int shape = bulbs[i] % 8;
            if (shape >= 1 && shape <= 4) return true;
        }
        return false;
    }

    private boolean hasFlashing(int shape) {
        for (int i = 0; i < count(); i++) {
            if (bulbs[i] == 24 + shape) return true;
        }
        return false;
    }

    /** Whether a bulb is lit; through and turn are the Timing states, blink the flasher clock. */
    public boolean lit(int bulb, Timing timing, int through, int turn, boolean blink) {
        int color = bulb / 8, shape = bulb % 8;
        if (timing.mode == Timing.OFF) return false;
        if (timing.mode == Timing.FLASH_RED) return color == 0 && blink;
        if (timing.mode == Timing.FLASH_YELLOW) return (color == 1 || color == 3) && blink;
        // Balls and straight or bear arrows follow the through traffic.
        if (shape == 0 || shape >= 5) return color == 3 ? through == Timing.GREEN && blink : color == through;
        if (color == 3) return turn == Timing.YIELD && blink;
        if (turn == Timing.YIELD) return color == 0 && !hasFlashing(shape);
        if (turn == Timing.CLEARING) return color == (hasFlashing(shape) ? 1 : 0);
        return color == turn;
    }

    public static String texture(int bulb, boolean on) {
        int color = bulb / 8;
        return "textures/signal/" + COLORS[color == 3 ? 1 : color] + "_" + SHAPES[bulb % 8] + (on ? "_on" : "")
            + ".png";
    }

    public NBTTagCompound write() {
        NBTTagCompound t = new NBTTagCompound();
        t.setInteger("sections", sections);
        t.setInteger("mount", mount);
        t.setInteger("layout", layout);
        t.setInteger("phase", phase);
        t.setIntArray("lamps", bulbs.clone());
        t.setBoolean("backplate", backplate);
        t.setBoolean("yellowEdge", yellowEdge);
        t.setBoolean("yellowBody", yellowBody);
        return t;
    }

    /** Clamped, because this also reads what a client sends. An empty tag leaves the usual three lights. */
    public void read(NBTTagCompound t) {
        if (!t.hasKey("sections")) return;
        sections = clamp(t.getInteger("sections"), 1, MAX);
        mount = clamp(t.getInteger("mount"), 0, MOUNTS.length - 1);
        layout = clamp(t.getInteger("layout"), 0, LAYOUTS.length - 1);
        phase = clamp(t.getInteger("phase"), 0, 1);
        int[] b = t.getIntArray("lamps");
        for (int i = 0; i < MAX && i < b.length; i++) {
            bulbs[i] = clamp(b[i], 0, COLORS.length * SHAPES.length - 1);
        }
        backplate = t.getBoolean("backplate");
        yellowEdge = t.getBoolean("yellowEdge");
        yellowBody = t.getBoolean("yellowBody");
    }

    private static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    public static SignalSetup of(ItemStack stack) {
        SignalSetup s = new SignalSetup();
        if (stack != null && stack.hasTagCompound()) s.read(
            stack.getTagCompound()
                .getCompoundTag("signal"));
        return s;
    }

    public void put(ItemStack stack) {
        if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
        stack.getTagCompound()
            .setTag("signal", write());
    }
}
