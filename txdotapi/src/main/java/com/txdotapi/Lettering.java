package com.txdotapi;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Flat drawing with y pointing down: highway lettering, rounded panels and images. Each call is nudged a little
 * toward the viewer to stop flickering; call begin() before each sign.
 */
public final class Lettering {

    private static float z;

    public static void begin() {
        z = 0F;
    }

    public static int textWidth(String t, int font) {
        int total = -Fonts.GLYPH_GAP;
        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);
            if (c >= 32 && c <= 126) total += Fonts.GLYPH_WIDTHS[font][c - 32] + Fonts.GLYPH_GAP;
        }
        return Math.max(0, total);
    }

    /**
     * Text centered on a point, with capitals `cap` tall unless that would be too big for the box. A | starts a new
     * line. `stretch` makes the letters wider or narrower.
     */
    @SideOnly(Side.CLIENT)
    public static void lettering(String t, int font, int rgb, float cx, float cy, float maxWidth, float maxHeight,
        float cap, float stretch) {
        String[] lines = t.split("\\|", -1);
        int widest = 0;
        for (String line : lines) {
            widest = Math.max(widest, textWidth(line, font));
        }
        if (widest == 0) return;
        float tall = 1F + (lines.length - 1) * 1.35F;
        float scale = Math.min(Math.min(cap, maxHeight / tall) / Fonts.CAP_HEIGHT, maxWidth / (widest * stretch));
        float step = Fonts.CAP_HEIGHT * scale * 1.35F;
        for (int i = 0; i < lines.length; i++) {
            line(lines[i], font, rgb, cx, cy + (i - (lines.length - 1) / 2F) * step, scale, stretch);
        }
    }

    @SideOnly(Side.CLIENT)
    private static void line(String t, int font, int rgb, float cx, float cy, float scale, float stretch) {
        float sx = scale * stretch;
        float x = cx - textWidth(t, font) * sx / 2F;
        float top = cy - Fonts.CAP_HEIGHT * scale / 2F - Fonts.CAP_TOP * scale;
        z += 0.3F;
        color(rgb);
        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);
            if (c < 32 || c > 126) continue;
            int gw = Fonts.GLYPH_WIDTHS[font][c - 32];
            if (c != ' ') {
                bind(Fonts.texture(font, c));
                quad(x, top, x + gw * sx, top + Fonts.GLYPH_SIZE * scale, gw / (float) Fonts.GLYPH_SIZE);
            }
            x += (gw + Fonts.GLYPH_GAP) * sx;
        }
        GL11.glColor4f(1F, 1F, 1F, 1F);
    }

    @SideOnly(Side.CLIENT)
    public static void image(ResourceLocation texture, float x, float y, float w, float h, int rgb) {
        z += 0.3F;
        color(rgb);
        bind(texture);
        quad(x, y, x + w, y + h, 1F);
        GL11.glColor4f(1F, 1F, 1F, 1F);
    }

    /** A filled rectangle with rounded corners. */
    @SideOnly(Side.CLIENT)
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

    @SideOnly(Side.CLIENT)
    private static void bind(ResourceLocation texture) {
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(texture);
    }

    @SideOnly(Side.CLIENT)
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
