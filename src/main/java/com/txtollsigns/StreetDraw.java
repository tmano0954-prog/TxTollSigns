package com.txtollsigns;

import net.minecraft.client.renderer.Tessellator;

import org.lwjgl.opengl.GL11;

/** Draws the face of a street name sign, 64 units to a block, y down, centered on 0, 0. */
public final class StreetDraw {

    public static final float HEIGHT = 36F;

    private static int font(String id) {
        for (int i = 0; i < Styles.FONTS.length; i++) {
            if (Styles.FONTS[i].equals(id)) return i;
        }
        return 0;
    }

    private static float wide(String t, int font, float cap) {
        return t.isEmpty() ? 0F : GuideDraw.textWidth(t, font) * cap / Styles.CAP_HEIGHT;
    }

    /** The panel grows with what is written on it. */
    public static float width(StreetSetup s, int design) {
        int c = font("c"), d = font("d");
        float w = 20F + wide(s.name, d, 18F) + (s.suffix.isEmpty() ? 0F : 4F + wide(s.suffix, c, 11F));
        if (s.arrow != 0) w += 20F;
        if (design == 0) w += 18F + Math.max(wide(s.left, c, 8F), wide(s.right, c, 8F) * 2F);
        else w += wide(s.left, c, 9F) + wide(s.right, c, 9F) + (s.left.isEmpty() ? 0F : 6F)
            + (s.right.isEmpty() ? 0F : design == 1 ? 14F : 6F);
        return Math.max(128F, w);
    }

    public static void face(StreetSetup s, int design) {
        int c = font("c"), d = font("d");
        float w = width(s, design), x0 = -w / 2F, y0 = -HEIGHT / 2F;
        int[] base = { 0x1F6FD6, 0x1F4FB4, 0x006B45, 0x14463F };
        GuideDraw.begin();
        GuideDraw.round(x0, y0, w, HEIGHT, 3F, design == 1 || design == 0 ? base[design] : 0xFFFFFF);
        if (design >= 2) GuideDraw.round(x0 + 1.5F, y0 + 1.5F, w - 3F, HEIGHT - 3F, 2F, base[design]);
        float a = x0 + 8F, b = x0 + w - 8F;
        if (design == 0) a += 18F;
        if (s.arrow == 1) {
            arrow(a + 7F, 0F, -1);
            a += 20F;
        } else if (s.arrow == 2) {
            arrow(b - 7F, 0F, 1);
            b -= 20F;
        }
        float nameY = 0F;
        if (design == 0) {
            // Block numbers sit under the name at the left and at the far right.
            if (!s.left.isEmpty() || !s.right.isEmpty()) nameY = -4F;
            if (!s.left.isEmpty()) text(s.left, c, a + wide(s.left, c, 8F) / 2F, 11F, 8F);
            if (!s.right.isEmpty()) text(s.right, c, b - wide(s.right, c, 8F) / 2F, 11F, 8F);
        } else {
            if (!s.left.isEmpty()) {
                text(s.left, c, a + wide(s.left, c, 9F) / 2F, 6F, 9F);
                a += wide(s.left, c, 9F) + 6F;
            }
            if (!s.right.isEmpty()) {
                float rw = wide(s.right, c, 9F);
                if (design == 1) slant(b - rw - 6F, x0 + w, y0, 0xD6262F);
                text(s.right, c, b - rw / 2F, 4F, 9F);
                b -= rw + (design == 1 ? 14F : 6F);
            }
        }
        float nw = wide(s.name, d, 18F), sw = s.suffix.isEmpty() ? 0F : 4F + wide(s.suffix, c, 11F);
        float start = (a + b) / 2F - (nw + sw) / 2F;
        if (nw > 0F) text(s.name, d, start + nw / 2F, nameY, 18F);
        if (sw > 0F) text(s.suffix, c, start + nw + 4F + (sw - 4F) / 2F, nameY + 3.5F, 11F);
        GL11.glColor4f(1F, 1F, 1F, 1F);
    }

    private static void text(String t, int font, float cx, float cy, float cap) {
        GuideDraw.lettering(t, font, 0xFFFFFF, cx, cy, 4096F, cap);
    }

    /** The red end of the highway sign, with a slanted left edge. */
    private static void slant(float x, float end, float y0, int rgb) {
        polygon(rgb, 0.25F, new float[][] { { x - 10F, y0 + HEIGHT }, { end - 1F, y0 + HEIGHT }, { end - 1F, y0 },
            { x + 6F, y0 } });
    }

    private static void arrow(float cx, float cy, int dir) {
        polygon(0xFFFFFF, 0.6F, new float[][] { { cx - 7F * dir, cy + 2F }, { cx + 1F * dir, cy + 2F },
            { cx + 1F * dir, cy - 2F }, { cx - 7F * dir, cy - 2F } });
        polygon(0xFFFFFF, 0.6F, new float[][] { { cx, cy + 6F }, { cx + 7F * dir, cy }, { cx, cy - 6F } });
    }

    private static void polygon(int rgb, float z, float[][] p) {
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glColor4f((rgb >> 16 & 255) / 255F, (rgb >> 8 & 255) / 255F, (rgb & 255) / 255F, 1F);
        Tessellator t = Tessellator.instance;
        t.startDrawing(GL11.GL_POLYGON);
        for (float[] v : p) {
            t.addVertex(v[0], v[1], z);
        }
        t.draw();
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glColor4f(1F, 1F, 1F, 1F);
    }
}
