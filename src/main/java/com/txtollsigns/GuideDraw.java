package com.txtollsigns;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

/**
 * Draws a guide sign in sign units with y pointing down. The editor and the world renderer both use it, so the
 * preview is the sign. Each layer is nudged toward the viewer to stop flickering.
 */
public class GuideDraw {

    private static float z;
    /** The exit number of the sign being drawn or measured. */
    static String exit = "";
    private static int corners;

    private static String fill(String text, String toll) {
        return text.replace("{toll}", toll)
            .replace("{exit}", exit);
    }

    public static void sign(GuideData d, String toll) {
        z = 0F;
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
        int total = -Styles.GLYPH_GAP;
        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);
            if (c >= 32 && c <= 126) total += Styles.GLYPH_WIDTHS[font][c - 32] + Styles.GLYPH_GAP;
        }
        return Math.max(0, total);
    }

    /**
     * Text centered on a point, with capitals `cap` tall unless that would be too big for the box. A | starts a new
     * line. `stretch` makes the letters wider or narrower.
     */
    public static void lettering(String t, int font, int rgb, float cx, float cy, float maxWidth, float maxHeight,
        float cap, float stretch) {
        String[] lines = t.split("\\|", -1);
        int widest = 0;
        for (String line : lines) {
            widest = Math.max(widest, textWidth(line, font));
        }
        if (widest == 0) return;
        float tall = 1F + (lines.length - 1) * 1.35F;
        float scale = Math.min(Math.min(cap, maxHeight / tall) / Styles.CAP_HEIGHT, maxWidth / (widest * stretch));
        float step = Styles.CAP_HEIGHT * scale * 1.35F;
        for (int i = 0; i < lines.length; i++) {
            line(lines[i], font, rgb, cx, cy + (i - (lines.length - 1) / 2F) * step, scale, stretch);
        }
    }

    public static void lettering(String t, int font, int rgb, float cx, float cy, float maxWidth, float cap) {
        lettering(t, font, rgb, cx, cy, maxWidth, 4096F, cap, 1F);
    }

    private static void line(String t, int font, int rgb, float cx, float cy, float scale, float stretch) {
        float sx = scale * stretch;
        float x = cx - textWidth(t, font) * sx / 2F;
        float top = cy - Styles.CAP_HEIGHT * scale / 2F - Styles.CAP_TOP * scale;
        z += 0.3F;
        color(rgb);
        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);
            if (c < 32 || c > 126) continue;
            int gw = Styles.GLYPH_WIDTHS[font][c - 32];
            if (c != ' ') {
                bind("fonts/" + Styles.FONTS[font] + "/" + String.format("%03d", (int) c));
                quad(x, top, x + gw * sx, top + Styles.GLYPH_SIZE * scale, gw / (float) Styles.GLYPH_SIZE);
            }
            x += (gw + Styles.GLYPH_GAP) * sx;
        }
        GL11.glColor4f(1F, 1F, 1F, 1F);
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
        z = 0F;
    }

    public static void image(String name, float x, float y, float w, float h, int rgb) {
        z += 0.3F;
        color(rgb);
        bind(name);
        quad(x, y, x + w, y + h, 1F);
        GL11.glColor4f(1F, 1F, 1F, 1F);
    }

    /** A filled rectangle with rounded corners. */
    public static void round(float x, float y, float w, float h, float r, int rgb) {
        z += 0.3F;
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        color(rgb);
        Tessellator t = Tessellator.instance;
        t.startDrawing(GL11.GL_POLYGON);
        // Counter-clockwise on screen: bottom right, top right, top left, bottom left.
        float[][] corners = { { x + w - r, y + h - r, -90 }, { x + w - r, y + r, 0 }, { x + r, y + r, 90 },
            { x + r, y + h - r, 180 } };
        for (float[] c : corners) {
            for (int i = 0; i <= 4; i++) {
                double a = Math.toRadians(c[2] + i * 22.5);
                t.addVertex(c[0] + r * Math.cos(a), c[1] - r * Math.sin(a), z);
            }
        }
        t.draw();
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glColor4f(1F, 1F, 1F, 1F);
    }

    private static void color(int rgb) {
        GL11.glColor4f((rgb >> 16 & 255) / 255F, (rgb >> 8 & 255) / 255F, (rgb & 255) / 255F, 1F);
    }

    private static void bind(String name) {
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(new ResourceLocation(TxTollSigns.ID, "textures/" + name + ".png"));
    }

    private static void quad(float x0, float y0, float x1, float y1, float u1) {
        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        t.addVertexWithUV(x0, y1, z, 0, 1);
        t.addVertexWithUV(x1, y1, z, u1, 1);
        t.addVertexWithUV(x1, y0, z, u1, 0);
        t.addVertexWithUV(x0, y0, z, 0, 0);
        t.draw();
    }
}
