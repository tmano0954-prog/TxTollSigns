package com.txtollsigns;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

/**
 * Everything on a guide sign. Positions are in sign units, 64 to a block, measured from the top left of the panel
 * to the center of each piece. Tabs sit above the panel, so their y is negative.
 */
public class GuideData {

    public static final int UNIT = 64;
    public static final int TEXT = 0, PLATE = 1, ARROW = 2, SHIELD = 3, LOGO = 4, LINE = 5;
    public static final int MAX_ELEMENTS = 48, MAX_TEXT = 40, MAX_COLUMNS = 4, MAX_ROWS = 4;

    public static final String[] COLOR_NAMES = { "Guide Green", "White", "Yellow", "Black", "Blue", "Brown", "Orange",
        "Red", "Toll Purple", "Fluorescent Yellow-Green" };
    public static final int[] COLORS = { 0x007852, 0xFFFFFF, 0xFFCD00, 0x000000, 0x003F87, 0x693F23, 0xE37222,
        0xAF1E2D, 0x801C6E, 0xC4D600 };
    public static final String[] CORNER_NAMES = { "Round", "Sharp", "Square" };
    public static final String[] EDGE_NAMES = { "Auto", "White", "Black", "Yellow", "Off" };
    public static final int EDGE_OFF = 4;
    public static final int GREEN = 0, WHITE = 1, YELLOW = 2, BLACK = 3;

    public static final String[] ARROW_NAMES = { "Up Right", "Down", "Left", "Right", "Roundabout", "Curve Left",
        "Curve Right", "Split Left", "Split Right" };
    public static final String[] LOGO_NAMES = { "EZ TAG", "TxTag", "T Marker" };

    public static class Element {

        public int type, color = WHITE, bg = WHITE, font = 5, rot;
        /** A shield keeps its usual number color until one is picked. */
        public boolean recolored;
        /** Where the lettering sits (fractions of the height), how big it is and how wide. */
        public float tx, ty, textSize = 1F, stretch = 1F;
        public float x, y, w = 96, h = 24;
        /** Sign style id for a shield, or the arrow or logo number. */
        public String ref = "";
        public String text = "";

        public boolean hasText() {
            if (type == SHIELD) return Styles.byId(ref)
                .hasText();
            return type == TEXT || type == PLATE;
        }

        public Element copy() {
            Element e = new Element();
            e.read(write());
            return e;
        }

        NBTTagCompound write() {
            NBTTagCompound t = new NBTTagCompound();
            t.setByte("type", (byte) type);
            t.setByte("color", (byte) color);
            t.setByte("bg", (byte) bg);
            t.setByte("font", (byte) font);
            t.setByte("rot", (byte) rot);
            t.setBoolean("recolored", recolored);
            t.setFloat("tx", tx);
            t.setFloat("ty", ty);
            t.setFloat("textSize", textSize);
            t.setFloat("stretch", stretch);
            t.setFloat("x", x);
            t.setFloat("y", y);
            t.setFloat("w", w);
            t.setFloat("h", h);
            t.setString("ref", ref);
            t.setString("text", text);
            return t;
        }

        /** Every value is clamped, because this also reads what a client sends. */
        void read(NBTTagCompound t) {
            type = clamp(t.getByte("type"), 0, LINE);
            color = clamp(t.getByte("color"), 0, COLORS.length - 1);
            bg = clamp(t.getByte("bg"), 0, COLORS.length - 1);
            font = clamp(t.getByte("font"), 0, Styles.FONTS.length - 1);
            rot = clamp(t.getByte("rot"), 0, 7);
            recolored = t.getBoolean("recolored");
            tx = clamp(t.getFloat("tx"), -2F, 2F);
            ty = clamp(t.getFloat("ty"), -1F, 1F);
            textSize = t.hasKey("textSize") ? clamp(t.getFloat("textSize"), 0.3F, 2.5F) : 1F;
            stretch = t.hasKey("stretch") ? clamp(t.getFloat("stretch"), 0.5F, 1.8F) : 1F;
            x = clamp(t.getFloat("x"), 0, 16 * UNIT);
            y = clamp(t.getFloat("y"), -2 * UNIT, 10 * UNIT);
            w = clamp(t.getFloat("w"), 2, 16 * UNIT);
            h = clamp(t.getFloat("h"), 2, 6 * UNIT);
            ref = t.getString("ref");
            if (ref.length() > 40) ref = "";
            text = clean(t.getString("text"));
        }

        /** The number of an arrow or logo, kept inside its list. */
        public int index(int count) {
            try {
                return clamp(Integer.parseInt(ref), 0, count - 1);
            } catch (NumberFormatException e) {
                return 0;
            }
        }
    }

    /** Length is front to back; all three are in blocks. */
    public int width = 6, height = 4, length = 1, beacons;
    /** Shown wherever a text says {exit}. */
    public String exit = "1";
    public boolean rigidBack = true;
    /** Corner style of the panels and the color of their border line; see CORNER_NAMES and EDGE_NAMES. */
    public int corners, edge;
    /** The face is split into rows, top to bottom, and each row into sections side by side. */
    public int rows = 1;
    public final int[] columns = { 1, 1, 1, 1 };
    public final float[] rowSizes = { 1F, 1F, 1F, 1F };
    /** One color per section: row * MAX_COLUMNS + column. */
    public final int[] colors = new int[MAX_ROWS * MAX_COLUMNS];
    public final List<Element> elements = new ArrayList<Element>();

    /** Left, top, width and height of a section. */
    public float[] section(int row, int column) {
        float total = 0F, above = 0F;
        for (int i = 0; i < rows; i++) {
            total += rowSizes[i];
            if (i < row) above += rowSizes[i];
        }
        float ph = height * UNIT, w = width * UNIT / (float) columns[row];
        return new float[] { column * w, ph * above / total, w, ph * rowSizes[row] / total };
    }

    /** The row and column under a point, or null when it is off the face. */
    public int[] sectionAt(float x, float y) {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < columns[r]; c++) {
                float[] s = section(r, c);
                if (x >= s[0] && x < s[0] + s[2] && y >= s[1] && y < s[1] + s[3]) return new int[] { r, c };
            }
        }
        return null;
    }

    public NBTTagCompound write() {
        NBTTagCompound t = new NBTTagCompound();
        t.setInteger("width", width);
        t.setInteger("height", height);
        t.setInteger("length", length);
        t.setString("exit", exit);
        t.setInteger("rows", rows);
        t.setInteger("corners", corners);
        t.setInteger("edge", edge);
        t.setIntArray("columns", columns.clone());
        t.setIntArray("colors", colors.clone());
        for (int i = 0; i < MAX_ROWS; i++) {
            t.setFloat("rowSize" + i, rowSizes[i]);
        }
        t.setInteger("beacons", beacons);
        t.setBoolean("rigid", rigidBack);
        NBTTagList list = new NBTTagList();
        for (Element e : elements) {
            list.appendTag(e.write());
        }
        t.setTag("elements", list);
        return t;
    }

    public void read(NBTTagCompound t) {
        width = clamp(t.getInteger("width"), 2, 16);
        height = clamp(t.getInteger("height"), 1, 10);
        length = clamp(t.getInteger("length"), 1, 4);
        exit = t.hasKey("exit") ? clean(t.getString("exit")) : "1";
        if (exit.length() > 6) exit = exit.substring(0, 6);
        beacons = clamp(t.getInteger("beacons"), 0, 2);
        rigidBack = t.getBoolean("rigid");
        corners = clamp(t.getInteger("corners"), 0, CORNER_NAMES.length - 1);
        boolean old = !t.hasKey("rows");
        rows = old ? 1 : clamp(t.getInteger("rows"), 1, MAX_ROWS);
        // Signs saved before rows existed had one row of columns and a border that was only on or off.
        edge = old ? (t.getBoolean("border") ? 0 : EDGE_OFF) : clamp(t.getInteger("edge"), 0, EDGE_OFF);
        int[] across = old ? new int[] { t.getInteger("columns") } : t.getIntArray("columns");
        int[] c = t.getIntArray(old ? "columnColors" : "colors");
        for (int i = 0; i < MAX_ROWS; i++) {
            columns[i] = i < across.length ? clamp(across[i], 1, MAX_COLUMNS) : 1;
            rowSizes[i] = t.hasKey("rowSize" + i) ? clamp(t.getFloat("rowSize" + i), 0.4F, 3F) : 1F;
        }
        for (int i = 0; i < colors.length; i++) {
            colors[i] = i < c.length ? clamp(c[i], 0, COLORS.length - 1) : GREEN;
        }
        elements.clear();
        NBTTagList list = t.getTagList("elements", 10);
        for (int i = 0; i < Math.min(MAX_ELEMENTS, list.tagCount()); i++) {
            Element e = new Element();
            e.read(list.getCompoundTagAt(i));
            elements.add(e);
        }
    }

    public static String clean(String in) {
        StringBuilder out = new StringBuilder();
        for (char c : in.toCharArray()) {
            if (c >= 32 && c <= 126 && out.length() < MAX_TEXT) out.append(c);
        }
        return out.toString();
    }

    static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    static float clamp(float v, float lo, float hi) {
        return Float.isNaN(v) ? lo : Math.max(lo, Math.min(hi, v));
    }
}
