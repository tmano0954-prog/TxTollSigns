package com.txtollsigns;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

/** What one LED blank-out sign shows and when. Kept on the held item and on the placed block. */
public class BlankoutSetup {

    public static final int LINES = 3, MAX_TEXT = 12;
    public static final String[] COLOR_NAMES = { "White", "Amber", "Red", "Green" };
    public static final int[] COLORS = { 0xFFFFFF, 0xFFB000, 0xFF2323, 0x28EB46 };
    public static final String[] WHEN = { "On red", "On green", "On yellow + red", "Box on", "On train" };
    public static final String[] MOUNTS = { "Post top", "Under arm", "Side of pole" };
    public static final int POST = 0, ARM = 1, SIDE = 2;
    public static final String[] SIZES = { "Small", "Medium", "Large" };
    public static final float[] BLOCKS = { 1F, 1.5F, 2F };

    public int symbol = 1, color, when, phase, mount, size;
    public final String[] text = { "", "", "" };

    /** How many text lines take up room on the board. */
    public int lines() {
        for (int i = LINES; i > 0; i--) {
            if (text[i - 1].length() > 0) return i;
        }
        return 0;
    }

    /** Signs with several messages in one case, which pick the message from the light themselves. */
    public boolean followsLight() {
        String id = LedArt.IDS[symbol];
        return id.equals("lane") || id.equals("turn_yield");
    }

    /**
     * What the board shows: null when dark, else the name of the picture to draw ("none" for text only). through is
     * the Timing state of this sign's phase; blink flashes, swap takes turns between two messages. A train at a
     * linked crossing lights every sign with its stopping message. Without a control box, timing is null.
     */
    public String picture(Timing timing, int through, boolean blink, boolean swap, boolean train) {
        String id = LedArt.IDS[symbol];
        if (train) {
            if (id.equals("lane")) return "lane_x";
            if (id.equals("turn_yield")) return "turn_no";
            if (id.equals("no_left_train")) return swap ? "train" : "no_left";
            if (id.equals("no_right_train")) return swap ? "train" : "no_right";
            return id;
        }
        if (timing == null || timing.mode == Timing.OFF || when == 4 && !followsLight()) return null;
        boolean flashRed = timing.mode == Timing.FLASH_RED, flashYellow = timing.mode == Timing.FLASH_YELLOW;
        if ((flashRed || flashYellow) && !blink) return null;
        if (id.equals("lane")) {
            if (flashRed) return "lane_x";
            if (flashYellow) return "lane_merge";
            return through == Timing.GREEN ? "lane_green" : through == Timing.YELLOW ? "lane_merge" : "lane_x";
        }
        if (id.equals("turn_yield")) {
            if (flashRed) return "turn_no";
            if (flashYellow) return "turn_go";
            return through == Timing.RED ? "turn_no" : "turn_go";
        }
        boolean on = flashRed ? when != 1
            : flashYellow ? when >= 2
                : when == 0 ? through == Timing.RED
                    : when == 1 ? through == Timing.GREEN : when == 2 ? through != Timing.GREEN : true;
        if (!on) return null;
        // A turn ban with a train takes turns between the two, as the real boards do.
        if (id.equals("no_left_train")) return swap ? "train" : "no_left";
        if (id.equals("no_right_train")) return swap ? "train" : "no_right";
        return id;
    }

    public NBTTagCompound write() {
        NBTTagCompound t = new NBTTagCompound();
        t.setString("symbol", LedArt.IDS[symbol]);
        t.setInteger("color", color);
        t.setInteger("when", when);
        t.setInteger("phase", phase);
        t.setInteger("mount", mount);
        t.setInteger("size", size);
        for (int i = 0; i < LINES; i++) {
            t.setString("text" + i, text[i]);
        }
        return t;
    }

    /** Clamped, because this also reads what a client sends. An empty tag leaves the defaults. */
    public void read(NBTTagCompound t) {
        if (!t.hasKey("symbol")) return;
        for (int i = 0; i < LedArt.IDS.length; i++) {
            if (LedArt.IDS[i].equals(t.getString("symbol"))) symbol = i;
        }
        color = clamp(t.getInteger("color"), COLORS.length);
        when = clamp(t.getInteger("when"), WHEN.length);
        phase = clamp(t.getInteger("phase"), 2);
        mount = clamp(t.getInteger("mount"), MOUNTS.length);
        size = clamp(t.getInteger("size"), SIZES.length);
        for (int i = 0; i < LINES; i++) {
            String s = t.getString("text" + i);
            text[i] = s.length() > MAX_TEXT ? s.substring(0, MAX_TEXT) : s;
        }
    }

    private static int clamp(int v, int count) {
        return Math.max(0, Math.min(count - 1, v));
    }

    public static BlankoutSetup of(ItemStack stack) {
        BlankoutSetup s = new BlankoutSetup();
        if (stack != null && stack.hasTagCompound()) s.read(
            stack.getTagCompound()
                .getCompoundTag("blankout"));
        return s;
    }

    public void put(ItemStack stack) {
        if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
        stack.getTagCompound()
            .setTag("blankout", write());
    }
}
