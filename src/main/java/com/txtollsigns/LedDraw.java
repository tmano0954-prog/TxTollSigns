package com.txtollsigns;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

/** Draws the black pixel board on a square 100 units wide, centered on 0, 0, with y pointing down. */
public final class LedDraw {

    public static void face(BlankoutSetup s, String picture) {
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glColor4f(0.035F, 0.035F, 0.04F, 1F);
        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        t.addVertex(-50, 50, 0);
        t.addVertex(50, 50, 0);
        t.addVertex(50, -50, 0);
        t.addVertex(-50, -50, 0);
        t.draw();
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        if (picture == null) {
            GL11.glColor4f(1F, 1F, 1F, 1F);
            return;
        }
        int lines = s.lines();
        float room = picture.equals("none") ? 0F : 100F - lines * 18F;
        if (room > 0) {
            GL11.glColor4f(1F, 1F, 1F, 1F);
            bind(picture);
            t.startDrawingQuads();
            quad(t, -room / 2F, -50F, room, 0.2F);
            t.draw();
        }
        if (lines > 0) {
            int rgb = BlankoutSetup.COLORS[s.color];
            GL11.glColor4f((rgb >> 16 & 255) / 255F, (rgb >> 8 & 255) / 255F, (rgb & 255) / 255F, 1F);
            bind("dot");
            t.startDrawingQuads();
            float each = room > 0 ? 18F : Math.min(30F, 96F / lines);
            float top = room > 0 ? -50F + room : -lines * each / 2F;
            for (int i = 0; i < lines; i++) {
                String line = s.text[i].toUpperCase();
                if (line.length() == 0) continue;
                float p = Math.min(each / 8.5F, 96F / (line.length() * 6 - 1));
                float x = -(line.length() * 6 - 1) * p / 2F, y = top + i * each + (each - 7 * p) / 2F;
                for (int c = 0; c < line.length(); c++) {
                    int g = LedArt.CHARS.indexOf(line.charAt(c));
                    if (g < 0) continue;
                    for (int row = 0; row < 7; row++) {
                        for (int col = 0; col < 5; col++) {
                            if ((LedArt.ROWS[g][row] >> (4 - col) & 1) == 1)
                                quad(t, x + (c * 6 + col) * p, y + row * p, p * 1.05F, 0.2F);
                        }
                    }
                }
            }
            t.draw();
        }
        GL11.glColor4f(1F, 1F, 1F, 1F);
    }

    /** One whole texture on a square. */
    public static void icon(String picture, float x, float y, float size) {
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glColor4f(1F, 1F, 1F, 1F);
        bind(picture);
        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        quad(t, x, y, size, 0F);
        t.draw();
    }

    private static void bind(String name) {
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(new ResourceLocation(TxTollSigns.ID, "textures/led/" + name + ".png"));
    }

    private static void quad(Tessellator t, float x, float y, float size, float z) {
        t.addVertexWithUV(x, y + size, z, 0, 1);
        t.addVertexWithUV(x + size, y + size, z, 1, 1);
        t.addVertexWithUV(x + size, y, z, 1, 0);
        t.addVertexWithUV(x, y, z, 0, 0);
    }
}
