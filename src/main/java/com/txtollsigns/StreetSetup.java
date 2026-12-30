package com.txtollsigns;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

/** What one street name sign says and how it hangs. Kept on the held item and on the placed block. */
public class StreetSetup {

    public static final String[] DESIGNS = { "houston_district", "highway_split", "green", "sienna" };
    public static final String[] MOUNTS = { "Post top", "Under mast arm", "Side of pole" };
    public static final String[] ARROWS = { "none", "left", "right" };
    public static final int POST = 0, ARM = 1, SIDE = 2, MAX_NAME = 28, MAX_SHORT = 8;

    public String name = "", suffix = "", left = "", right = "";
    public int arrow, mount;

    public boolean blank() {
        return name.length() + suffix.length() + left.length() + right.length() == 0;
    }

    public NBTTagCompound write() {
        NBTTagCompound t = new NBTTagCompound();
        t.setString("name", name);
        t.setString("suffix", suffix);
        t.setString("left", left);
        t.setString("right", right);
        t.setInteger("arrow", arrow);
        t.setInteger("mount", mount);
        return t;
    }

    /** Cleaned and clamped, because this also reads what a client sends. */
    public void read(NBTTagCompound t) {
        name = clean(t.getString("name"), MAX_NAME);
        suffix = clean(t.getString("suffix"), MAX_SHORT);
        left = clean(t.getString("left"), MAX_SHORT);
        right = clean(t.getString("right"), MAX_SHORT);
        arrow = Math.max(0, Math.min(ARROWS.length - 1, t.getInteger("arrow")));
        mount = Math.max(0, Math.min(MOUNTS.length - 1, t.getInteger("mount")));
    }

    private static String clean(String in, int max) {
        StringBuilder out = new StringBuilder();
        for (char c : in.toCharArray()) {
            if (c >= 32 && c <= 126 && c != '|' && out.length() < max) out.append(c);
        }
        return out.toString();
    }

    public static StreetSetup of(ItemStack stack) {
        StreetSetup s = new StreetSetup();
        if (stack != null && stack.hasTagCompound()) s.read(
            stack.getTagCompound()
                .getCompoundTag("street"));
        return s;
    }

    public void put(ItemStack stack) {
        if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
        stack.getTagCompound()
            .setTag("street", write());
    }
}
