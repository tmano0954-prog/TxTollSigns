package com.txtollsigns;

import java.util.ArrayList;
import java.util.List;

import com.txdotapi.Fonts;

/** Generated list of sign styles. Only append to a group: item damage is the position in it. */
public final class Styles {

    public static final String[] GROUPS = { "interstate", "txtoll", "ntta", "hctra", "fortbend", "markers", "arrows", "texpress", "beltway8", "dnt" };
    public static final String[] FONTS = Fonts.FONTS;
    public static final String[] FONT_NAMES = Fonts.FONT_NAMES;
    public static final int[][] GLYPH_WIDTHS = Fonts.GLYPH_WIDTHS;
    public static final int CAP_HEIGHT = Fonts.CAP_HEIGHT, CAP_TOP = Fonts.CAP_TOP, GLYPH_SIZE = Fonts.GLYPH_SIZE,
        GLYPH_GAP = Fonts.GLYPH_GAP;

    public static final class Style {

        public String group, id, defaultText;
        public float width, height, u0, v0, u1, v1;
        public int color;

        public boolean hasText() {
            return defaultText != null;
        }
    }

    private static final List<Style> ALL = new ArrayList<Style>();

    private static void add(String group, String id, float width, float height) {
        Style s = new Style();
        s.group = group;
        s.id = id;
        s.width = width;
        s.height = height;
        ALL.add(s);
    }

    private static void add(String group, String id, float width, float height, String text, int color, float u0,
        float v0, float u1, float v1) {
        add(group, id, width, height);
        Style s = ALL.get(ALL.size() - 1);
        s.defaultText = text;
        s.color = color;
        s.u0 = u0;
        s.v0 = v0;
        s.u1 = u1;
        s.v1 = v1;
    }

    static {
        add("txtoll", "express_interstate", 1.0000F, 1.0000F, "", 0xFFFFFF, 0.1833F, 0.4158F, 0.8180F, 0.6491F);
        add("txtoll", "toll_interstate", 1.0000F, 1.0000F, "", 0xFFFFFF, 0.1500F, 0.2200F, 0.8500F, 0.5700F);
        add("txtoll", "toll_state", 1.0000F, 1.0000F, "", 0x000000, 0.1200F, 0.1000F, 0.8800F, 0.5400F);
        add("txtoll", "toll_us", 1.0000F, 1.0000F, "", 0x000000, 0.1600F, 0.1500F, 0.8400F, 0.4900F);
        add("ntta", "dnt", 1.0000F, 1.0000F);
        add("ntta", "pgbt", 1.0000F, 1.0000F);
        add("ntta", "srt", 1.0000F, 1.0000F);
        add("ntta", "ctp", 1.0000F, 1.0000F);
        add("ntta", "aatt", 1.0000F, 1.0000F);
        add("ntta", "mclb", 1.0000F, 1.0000F);
        add("ntta", "blank", 1.0000F, 1.0000F, "", 0xFFFFFF, 0.0800F, 0.1000F, 0.9200F, 0.5700F);
        add("ntta", "dnt_full", 0.7969F, 1.0000F);
        add("ntta", "pgbt_full", 0.6680F, 1.0000F);
        add("ntta", "pgbt_old", 1.0000F, 0.9693F);
        add("ntta", "srt_full", 0.7969F, 1.0000F);
        add("ntta", "ctp_full", 0.7969F, 1.0000F);
        add("ntta", "aatt_full", 0.6680F, 1.0000F);
        add("ntta", "mclb_full", 0.6680F, 1.0000F);
        add("ntta", "lltb_full", 0.6680F, 1.0000F);
        add("ntta", "blank_full", 0.7969F, 1.0000F, "", 0xFFFFFF, 0.1200F, 0.0700F, 0.8800F, 0.6800F);
        add("hctra", "sam_houston", 1.0000F, 1.0000F);
        add("hctra", "hardy", 1.0000F, 1.0000F);
        add("hctra", "westpark", 1.0000F, 1.0000F);
        add("hctra", "fort_bend", 1.0000F, 1.0000F);
        add("hctra", "tomball", 1.0000F, 1.0000F);
        add("hctra", "north", 0.8000F, 0.4032F);
        add("hctra", "south", 0.8000F, 0.4032F);
        add("hctra", "east", 0.8000F, 0.4032F);
        add("hctra", "west", 0.8000F, 0.4032F);
        add("hctra", "hctra_to", 0.8000F, 0.4032F);
        add("hctra", "blank_hctra", 1.0000F, 1.0000F, "", 0xFFCD00, 0.1800F, 0.1400F, 0.8200F, 0.3800F);
        add("fortbend", "parkway", 0.9336F, 1.0000F);
        add("fortbend", "fb_westpark", 0.9375F, 1.0000F);
        add("fortbend", "wpt", 0.8750F, 1.0000F);
        add("fortbend", "blank_wpt", 0.8750F, 1.0000F, "", 0xFFFFFF, 0.0600F, 0.2000F, 0.9400F, 0.6000F);
        add("markers", "beltway", 1.0000F, 1.0000F, "", 0x000000, 0.1400F, 0.4200F, 0.8600F, 0.8600F);
        add("markers", "business", 1.0000F, 1.0000F, "", 0x000000, 0.1400F, 0.4200F, 0.8600F, 0.8600F);
        add("markers", "loop", 1.0000F, 1.0000F, "", 0x000000, 0.1400F, 0.4200F, 0.8600F, 0.8600F);
        add("markers", "spur", 1.0000F, 1.0000F, "", 0x000000, 0.1400F, 0.4200F, 0.8600F, 0.8600F);
        add("markers", "park_road", 1.0000F, 1.0000F, "", 0x000000, 0.1400F, 0.5800F, 0.8600F, 0.8900F);
        add("markers", "nasa_road", 1.0000F, 1.0000F, "", 0x000000, 0.1400F, 0.5800F, 0.8600F, 0.8900F);
        add("markers", "star", 1.0000F, 1.0000F, "", 0x000000, 0.3100F, 0.3400F, 0.6900F, 0.6100F);
        add("markers", "rec_road", 1.0000F, 1.0000F, "", 0x693F23, 0.3400F, 0.4000F, 0.8000F, 0.6500F);
        add("markers", "farm_road", 1.0000F, 1.0000F, "", 0x000000, 0.3100F, 0.4000F, 0.7900F, 0.6500F);
        add("markers", "ranch_road", 1.0000F, 1.0000F, "", 0x000000, 0.3100F, 0.4000F, 0.7900F, 0.6500F);
        add("markers", "state_highway", 1.0000F, 1.0000F, "", 0x000000, 0.1200F, 0.1200F, 0.8800F, 0.6200F);
        add("markers", "pa", 1.0000F, 1.0000F, "", 0x000000, 0.1200F, 0.1400F, 0.8800F, 0.6000F);
        add("interstate", "i_2d", 1.0000F, 1.0000F, "", 0xFFFFFF, 0.1400F, 0.3600F, 0.8600F, 0.8000F);
        add("interstate", "i_3d", 1.0000F, 0.8040F, "", 0xFFFFFF, 0.1400F, 0.3600F, 0.8600F, 0.8000F);
        add("interstate", "bl_2d", 1.0000F, 1.0000F, "", 0xFFFFFF, 0.1600F, 0.4400F, 0.8400F, 0.8000F);
        add("interstate", "bl_3d", 1.0000F, 0.8040F, "", 0xFFFFFF, 0.1600F, 0.4400F, 0.8400F, 0.8000F);
        add("interstate", "bs_2d", 1.0000F, 1.0000F, "", 0xFFFFFF, 0.1600F, 0.4400F, 0.8400F, 0.8000F);
        add("interstate", "bs_3d", 1.0000F, 0.8040F, "", 0xFFFFFF, 0.1600F, 0.4400F, 0.8400F, 0.8000F);
        add("interstate", "br_2d", 1.0000F, 1.0000F, "", 0xFFFFFF, 0.1600F, 0.4400F, 0.8400F, 0.8000F);
        add("interstate", "dl_2d", 1.0000F, 1.0000F, "", 0xFFFFFF, 0.1600F, 0.4400F, 0.8400F, 0.8000F);
        add("interstate", "dl_3d", 1.0000F, 0.8040F, "", 0xFFFFFF, 0.1600F, 0.4400F, 0.8400F, 0.8000F);
        add("interstate", "ds_2d", 1.0000F, 1.0000F, "", 0xFFFFFF, 0.1600F, 0.4400F, 0.8400F, 0.8000F);
        add("interstate", "ds_3d", 1.0000F, 0.8040F, "", 0xFFFFFF, 0.1600F, 0.4400F, 0.8400F, 0.8000F);
        add("arrows", "to", 0.6000F, 0.3024F);
        add("arrows", "green_turn_left", 0.7000F, 0.5040F);
        add("arrows", "green_turn_right", 0.7000F, 0.5040F);
        add("arrows", "green_bear_left", 0.7000F, 0.5040F);
        add("arrows", "green_left", 0.7000F, 0.5040F);
        add("arrows", "green_bear_right", 0.7000F, 0.5040F);
        add("arrows", "green_right", 0.7000F, 0.5040F);
        add("arrows", "green_up_left", 0.7000F, 0.5040F);
        add("arrows", "green_up_right", 0.7000F, 0.5040F);
        add("arrows", "green_ahead", 0.7000F, 0.5040F);
        add("arrows", "blue_turn_left", 0.7000F, 0.5040F);
        add("arrows", "blue_turn_right", 0.7000F, 0.5040F);
        add("arrows", "blue_bear_left", 0.7000F, 0.5040F);
        add("arrows", "blue_left", 0.7000F, 0.5040F);
        add("arrows", "blue_bear_right", 0.7000F, 0.5040F);
        add("arrows", "blue_right", 0.7000F, 0.5040F);
        add("arrows", "blue_up_left", 0.7000F, 0.5040F);
        add("arrows", "blue_up_right", 0.7000F, 0.5040F);
        add("arrows", "blue_ahead", 0.7000F, 0.5040F);
        add("arrows", "brown_turn_left", 0.7000F, 0.5040F);
        add("arrows", "brown_turn_right", 0.7000F, 0.5040F);
        add("arrows", "brown_bear_left", 0.7000F, 0.5040F);
        add("arrows", "brown_left", 0.7000F, 0.5040F);
        add("arrows", "brown_bear_right", 0.7000F, 0.5040F);
        add("arrows", "brown_right", 0.7000F, 0.5040F);
        add("arrows", "brown_up_left", 0.7000F, 0.5040F);
        add("arrows", "brown_up_right", 0.7000F, 0.5040F);
        add("arrows", "brown_ahead", 0.7000F, 0.5040F);
        add("arrows", "tag_only", 0.7000F, 0.5988F);
        add("arrows", "tag_only_yellow", 0.7000F, 0.6344F);
        add("arrows", "toll_yellow", 0.7000F, 0.4375F);
        add("fortbend", "fb_to", 0.8000F, 0.4203F);
        add("fortbend", "fb_begin", 0.8000F, 0.4203F);
        add("fortbend", "fb_business", 0.8000F, 0.4203F);
        add("fortbend", "fb_up_left", 0.8000F, 0.6453F);
        add("fortbend", "fb_bypass", 0.8000F, 0.4203F);
        add("fortbend", "fb_east", 0.8000F, 0.4203F);
        add("fortbend", "fb_end", 0.8000F, 0.4203F);
        add("fortbend", "fb_north", 0.8000F, 0.4203F);
        add("fortbend", "fb_west", 0.8000F, 0.4203F);
        add("fortbend", "fb_alt", 0.8000F, 0.4203F);
        add("fortbend", "fb_right", 0.8000F, 0.6453F);
        add("fortbend", "fb_curve_right", 0.8000F, 0.6453F);
        add("fortbend", "fb_curve_left", 0.8000F, 0.6453F);
        add("fortbend", "fbp", 0.8750F, 1.0000F);
        add("arrows", "tag_only_wide", 1.6000F, 0.5594F);
        add("arrows", "tag_only_nocash", 2.0000F, 1.1992F);
        add("arrows", "tag_only_tall", 0.5500F, 1.0240F);
        add("texpress", "texpress_interstate", 1.0000F, 0.8970F, "", 0xFFFFFF, 0.1400F, 0.2100F, 0.8600F, 0.6100F);
        add("texpress", "texpress_183", 0.9332F, 1.0000F, "", 0xFFFFFF, 0.0647F, 0.2699F, 0.9314F, 0.6900F);
        add("texpress", "texpress_183_star", 1.0000F, 1.0000F, "", 0xFFFFFF, 0.0817F, 0.2453F, 0.9144F, 0.6622F);
        add("beltway8", "bw8_toll_bridge", 0.7500F, 1.0000F);
        add("beltway8", "bw8_toll_bridge_ahead", 0.7500F, 1.0000F);
        add("beltway8", "bw8_toll_bridge_left", 0.7500F, 1.0000F);
        add("beltway8", "bw8_toll_bridge_right", 0.7500F, 1.0000F);
        add("beltway8", "bw8_toll_bridge_up_left", 0.7500F, 1.0000F);
        add("beltway8", "bw8_toll_bridge_up_right", 0.7500F, 1.0000F);
        add("beltway8", "bw8_toll_bridge_uturn_left", 0.7500F, 1.0000F);
        add("beltway8", "bw8_toll_bridge_uturn_right", 0.7500F, 1.0000F);
        add("texpress", "express_white_interstate", 1.0000F, 1.0000F, "", 0xFFFFFF, 0.2169F, 0.4180F, 0.7831F, 0.6263F);
        add("ntta", "pgbt_green", 1.0000F, 0.8347F);
        add("dnt", "dnt_circle_ahead", 1.0000F, 1.0000F);
        add("dnt", "dnt_circle_left", 1.0000F, 1.0000F);
        add("dnt", "dnt_circle_right", 1.0000F, 1.0000F);
        add("dnt", "dnt_circle_up_left", 1.0000F, 1.0000F);
        add("dnt", "dnt_circle_up_right", 1.0000F, 1.0000F);
        add("dnt", "dnt_circle_uturn_left", 1.0000F, 1.0000F);
        add("dnt", "dnt_circle_uturn_right", 1.0000F, 1.0000F);
        add("dnt", "dnt_circle_plain", 1.0000F, 1.0000F);
        add("txtoll", "express_interstate_box", 1.0000F, 1.0000F, "", 0xFFFFFF, 0.1833F, 0.4158F, 0.8180F, 0.6491F);
        add("texpress", "express_white_interstate_box", 1.0000F, 1.0000F, "", 0xFFFFFF, 0.2169F, 0.4180F, 0.7831F, 0.6263F);
    }

    public static List<Style> group(String group) {
        List<Style> out = new ArrayList<Style>();
        for (Style s : ALL) {
            // The boxed logo versions are a switch in the editors, not signs of their own.
            if (s.group.equals(group) && !s.id.endsWith(BOX)) out.add(s);
        }
        return out;
    }

    /** Ending of the version of a sign with a white square around its logo. */
    public static final String BOX = "_box";

    public static String baseId(String id) {
        return id.endsWith(BOX) ? id.substring(0, id.length() - BOX.length()) : id;
    }

    public static boolean canBox(Style s) {
        String boxed = baseId(s.id) + BOX;
        return byId(boxed).id.equals(boxed);
    }

    public static Style byId(String id) {
        for (Style s : ALL) {
            if (s.id.equals(id)) return s;
        }
        return ALL.get(0);
    }
}
