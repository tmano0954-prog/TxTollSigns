package com.txtollsigns;

import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import com.txdotapi.Lettering;

/**
 * Draws a guide sign in sign units with y pointing down. The editor and the world renderer both use it, so the
 * preview is the sign. Each layer is nudged toward the viewer to stop flickering.
 */
public class GuideDraw {

    /** The exit number of the sign being drawn or measured. */
    static String exit = "";
    private static int corners;

    private static String fill(String text, String toll) {
        return text.replace("{toll}", toll)
            .replace("{exit}", exit);
    }

    public static void sign(GuideData d, String toll) {
        Lettering.begin();
        exit = d.exit;
        corners = d.corners;
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        for (int r = 0; r < d.rows; r++) {
            for (int c = 0; c < d.columns[r]; c++) {
                float[] s = d.section(r, c);
                panel(s[0], s[1], s[2], s[3], d.colors[r * GuideData.MAX_COLUMNS + c], d.edge, d.corners);
            }
        }
        for (GuideData.Element e : d.elements) {
            element(e, toll);
        }
        GL11.glColor4f(1F, 1F, 1F, 1F);
    }

    /** A rounded panel with the usual inset border: white on dark colors, black on light ones. */
    public static void panel(float x, float y, float w, float h, int color, boolean border) {
        panel(x, y, w, h, color, border ? 0 : GuideData.EDGE_OFF, 0);
    }

    /**
     * edge picks the border color (see GuideData.EDGE_NAMES). corners: 0 rounds everything, 1 has a sharp panel with a
     * rounded border line, 2 is square all over.
     */
    public static void panel(float x, float y, float w, float h, int color, int edge, int corners) {
        float r = Math.min(8F, Math.min(w, h) / 4F);
        round(x, y, w, h, corners == 0 ? r : 0F, GuideData.COLORS[color]);
        if (edge == GuideData.EDGE_OFF) return;
        float m = Math.min(3F, h / 14F), line = Math.min(3F, h / 14F);
        int rgb = edge == 1 ? 0xFFFFFF
            : edge == 2 ? 0x000000
                : edge == 3 ? GuideData.COLORS[GuideData.YELLOW] : light(color) ? 0x000000 : 0xFFFFFF;
        round(x + m, y + m, w - 2 * m, h - 2 * m, corners == 2 ? 0F : Math.max(1F, r - m), rgb);
        float in = m + line;
        round(x + in, y + in, w - 2 * in, h - 2 * in, corners == 2 ? 0F : Math.max(1F, r - in), GuideData.COLORS[color]);
    }

    private static boolean light(int color) {
        return color == GuideData.WHITE || color == GuideData.YELLOW || color == 6 || color == 9;
    }

    public static void element(GuideData.Element e, String toll) {
        float[] b = bounds(e, toll);
        String text = fill(e.text, toll);
        switch (e.type) {
            case GuideData.TEXT:
                lettering(text, e.font, GuideData.COLORS[e.color], e.x, e.y, 4096F, 4096F, e.h, e.stretch);
                break;
            case GuideData.PLATE:
                panel(b[0], b[1], e.w, e.h, e.bg, 0, corners == 2 ? 2 : 0);
                lettering(
                    text,
                    e.font,
                    GuideData.COLORS[e.color],
                    e.x + e.tx * e.h,
                    e.y + e.ty * e.h,
                    e.w - 14F,
                    e.h * 0.9F,
                    e.h * 0.52F * e.textSize,
                    e.stretch);
                break;
            case GuideData.ARROW:
                GL11.glPushMatrix();
                GL11.glTranslatef(e.x, e.y, 0F);
                GL11.glRotatef(e.rot * 45F, 0F, 0F, 1F);
                image(
                    "guide/arrow_" + e.index(GuideData.ARROW_NAMES.length),
                    -e.h / 2F,
                    -e.h / 2F,
                    e.h,
                    e.h,
                    GuideData.COLORS[e.color]);
                GL11.glPopMatrix();
                break;
            case GuideData.SHIELD:
                Styles.Style s = Styles.byId(e.ref);
                float w = b[2] - b[0];
                image("signs/" + s.id, b[0], b[1], w, e.h, 0xFFFFFF);
                if (s.hasText()) {
                    int rgb = e.recolored ? GuideData.COLORS[e.color] : s.color;
                    signText(s, text, e.font, rgb, b[0], b[1], w, e.h, e.tx, e.ty, e.textSize, e.stretch);
                }
                break;
            case GuideData.LOGO:
                image("guide/logo_" + e.index(GuideData.LOGO_NAMES.length), b[0], b[1], e.h, e.h, 0xFFFFFF);
                break;
            default:
                round(b[0], b[1], e.w, e.h, 0F, GuideData.COLORS[e.color]);
        }
    }

    /** Left, top, right, bottom of a piece, for drawing and for clicking on it. */
    public static float[] bounds(GuideData.Element e, String toll) {
        float w = e.h;
        if (e.type == GuideData.TEXT) {
            w = Math.max(e.h, textWidth(fill(e.text, toll), e.font) * e.stretch * e.h / Styles.CAP_HEIGHT);
        } else if (e.type == GuideData.PLATE || e.type == GuideData.LINE) {
            w = e.w;
        } else if (e.type == GuideData.SHIELD) {
            Styles.Style s = Styles.byId(e.ref);
            w = e.h * s.width / s.height;
        }
        return new float[] { e.x - w / 2F, e.y - e.h / 2F, e.x + w / 2F, e.y + e.h / 2F };
    }

    public static int textWidth(String t, int font) {
        return Lettering.textWidth(t, font);
    }

    public static void lettering(String t, int font, int rgb, float cx, float cy, float maxWidth, float maxHeight,
        float cap, float stretch) {
        Lettering.lettering(t, font, rgb, cx, cy, maxWidth, maxHeight, cap, stretch);
    }

    public static void lettering(String t, int font, int rgb, float cx, float cy, float maxWidth, float cap) {
        lettering(t, font, rgb, cx, cy, maxWidth, 4096F, cap, 1F);
    }

    /**
     * The number or name on a sign drawn w by h with its top left at (x, y). tx and ty move it, as fractions of the
     * sign's height; size and stretch change the letters.
     */
    public static void signText(Styles.Style s, String text, int font, int rgb, float x, float y, float w, float h,
        float tx, float ty, float size, float stretch) {
        float boxW = (s.u1 - s.u0) * w, boxH = (s.v1 - s.v0) * h;
        lettering(
            text,
            font,
            rgb,
            x + (s.u0 + s.u1) / 2F * w + tx * h,
            y + (s.v0 + s.v1) / 2F * h + ty * h,
            boxW * size,
            boxH * size,
            boxH * size,
            stretch);
    }

    /** Starts the layering again for something drawn outside sign(). */
    public static void begin() {
        Lettering.begin();
    }

    public static void image(String name, float x, float y, float w, float h, int rgb) {
        Lettering.image(new ResourceLocation(TxTollSigns.ID, "textures/" + name + ".png"), x, y, w, h, rgb);
    }

    public static void round(float x, float y, float w, float h, float r, int rgb) {
        Lettering.round(x, y, w, h, r, rgb);
    }
}
