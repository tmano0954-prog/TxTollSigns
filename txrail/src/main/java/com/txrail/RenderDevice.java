package com.txrail;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;

import org.lwjgl.opengl.GL11;

import com.txdotapi.Lettering;

/** Draws the equipment from its OBJ models, with lettering and flat sign faces added; +z is the front. */
public class RenderDevice extends TileEntitySpecialRenderer {

    private static final int DARK = 0x17171A, WHITE = 0xF2F2F0, RED = 0xC8202A;

    @Override
    public void renderTileEntityAt(TileEntity te, double x, double y, double z, float partial) {
        TileBase tile = (TileBase) te;
        GL11.glPushMatrix();
        GL11.glTranslated(x + 0.5D, y, z + 0.5D);
        GL11.glRotatef(tile.angle, 0F, 1F, 0F);
        GL11.glScalef(tile.size, tile.size, tile.size);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glColor4f(1F, 1F, 1F, 1F);
        Lettering.begin();
        Models.bind();
        if (tile instanceof TileControl) bungalow((TileControl) tile);
        else if (tile instanceof TileMarker) sign((TileMarker) tile);
        else column(tile, partial);
        GL11.glColor4f(1F, 1F, 1F, 1F);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glPopMatrix();
    }

    /** One block of a mast: its length of pole, and whatever is mounted there. */
    private void column(TileBase tile, float partial) {
        Block block = tile.getBlockType();
        boolean base = block instanceof BlockPart && ((BlockPart) block).kind == BlockPart.MAST;
        if (base) {
            Models.draw("mast_base");
            Models.draw("pole", 0F, 0F, 0F);
            return;
        }
        Models.draw("pole");
        // Whatever is at the top of the stack gets a cap.
        if (!(tile.getWorldObj()
            .getTileEntity(tile.xCoord, tile.yCoord + 1, tile.zCoord) instanceof TileBase)
            && !(tile instanceof TileBell)) Models.draw("cap", 0F, 1F, 0F);
        if (tile instanceof TileBuck) crossbuck(0F, 0.5F, ((TileBuck) tile).black, ((TileBuck) tile).tracks);
        else if (tile instanceof TileLights) {
            TileLights t = (TileLights) tile;
            lamps(t, 0F, 0.5F, t.front, t.back, partial);
        } else if (tile instanceof TileGate) gate((TileGate) tile, partial);
        else if (tile instanceof TileBell) Models.draw("bell", 0F, 0.9F, 0F);
        else if (tile instanceof TileArm) arm((TileArm) tile, partial);
    }

    /** The truss reaches toward -x, which is the road for a mast on the driver's right. */
    private void arm(TileArm t, float partial) {
        for (int i = 1; i <= t.arm; i++) {
            Models.bind();
            Models.draw("truss", -i, 0.05F, 0F);
        }
        for (int i = 0; i < t.pairs; i++) {
            float at = -t.arm + 0.8F + i * (t.arm - 1.6F) / Math.max(1, t.pairs);
            lamps(t, at, 0.5F, true, true, partial);
        }
        if (t.crossbuck) {
            GL11.glPushMatrix();
            GL11.glTranslatef(-t.arm / 2F, 0.5F, 0.26F);
            crossbuck(0F, 0F, t.black, 1);
            GL11.glPopMatrix();
        }
    }

    /** A pair of red lamps that take turns, on the front, the back or both. */
    private void lamps(TileCrossing t, float x, float y, boolean front, boolean back, float partial) {
        long now = t.getWorldObj()
            .getTotalWorldTime();
        boolean on = t.flashing(now), first = (now / 10 & 1) == 0;
        for (int side = 0; side < 2; side++) {
            if (side == 0 ? !front : !back) continue;
            GL11.glPushMatrix();
            GL11.glTranslatef(x, y, 0F);
            if (side == 1) GL11.glRotatef(180F, 0F, 1F, 0F);
            Models.bind();
            Models.draw("lamp_bar");
            for (int i = 0; i < 2; i++) {
                float cx = i == 0 ? -0.48F : 0.48F;
                boolean lit = on && first == (i == 0);
                Models.draw("lamp", cx, 0F, 0F);
                float u = OpenGlHelper.lastBrightnessX, v = OpenGlHelper.lastBrightnessY;
                if (lit) {
                    OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240F, 240F);
                    GL11.glDisable(GL11.GL_LIGHTING);
                }
                Models.draw(lit ? "lens_on" : "lens_off", cx, 0F, 0F);
                if (lit) {
                    OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, u, v);
                    GL11.glEnable(GL11.GL_LIGHTING);
                }
            }
            GL11.glPopMatrix();
        }
    }

    private void gate(TileGate t, float partial) {
        long now = t.getWorldObj()
            .getTotalWorldTime();
        float down = t.down(now + partial);
        float dir = t.right ? 1F : -1F;
        Models.draw("gate_box");
        GL11.glPushMatrix();
        GL11.glTranslatef(dir * 0.2F, 0.55F, 0.36F);
        // Everything is built pointing +x; turning it about y sends it left.
        if (!t.right) GL11.glRotatef(180F, 0F, 1F, 0F);
        GL11.glRotatef(88F * (1F - down), 0F, 0F, 1F);
        Models.draw("counterweight");
        for (int i = 0; i < t.width * 2; i++) {
            Models.draw(i % 2 == 0 ? "arm_white" : "arm_red", i * 0.5F, 0F, 0F);
        }
        // Three little lamps along the arm, the tip one steady.
        boolean lit = t.flashing(now);
        for (int i = 1; i <= 3; i++) {
            if (!lit || i < 3 && (now / 10 & 1) == (i & 1)) continue;
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240F, 240F);
            Models.draw("arm_light", i * t.width / 3F - 0.4F, 0.1F, 0F);
        }
        GL11.glPopMatrix();
    }

    private void crossbuck(float x, float y, boolean black, int tracks) {
        int ink = black ? WHITE : 0x111111;
        for (int i = 0; i < 2; i++) {
            GL11.glPushMatrix();
            GL11.glTranslatef(x, y, 0.12F + i * 0.028F);
            GL11.glRotatef(i == 0 ? -45F : 45F, 0F, 0F, 1F);
            Models.bind();
            Models.draw(black ? "board_black" : "board_white");
            word(i == 0 ? "RAIL    ROAD" : "CROSSING", ink, 0F, 0F, 0.014F, 1.95F, 0.24F);
            GL11.glPopMatrix();
        }
        if (tracks > 1) {
            box(x - 0.35F, y - 1.05F, 0.09F, x + 0.35F, y - 0.55F, 0.13F, WHITE);
            word(tracks + "|TRACKS", 0x111111, x, y - 0.8F, 0.135F, 0.62F, 0.42F);
        }
        Models.bind();
    }

    private void bungalow(TileControl t) {
        Models.draw("cabinet");
        String[] s = t.texts();
        word("U.P.R.R.|" + s[0] + "|M.P. " + s[1] + "|DOT " + s[2] + "|" + s[3], 0x111111, 0F, 1.73F, 0.475F, 0.66F,
            0.78F);
    }

    private void sign(TileMarker t) {
        Models.draw("sign_post");
        String own = t.texts()[0] + "|" + t.texts()[1] + "|" + t.texts()[2];
        switch (t.type) {
            case 0:
                crossbuck(0F, 2.4F, false, 1);
                break;
            case 1:
                octagon(0F, 2.5F, 0.02F, 0.58F, WHITE);
                octagon(0F, 2.5F, 0.025F, 0.52F, RED);
                word("STOP", WHITE, 0F, 2.5F, 0.03F, 0.85F, 0.36F);
                break;
            case 2:
                plate("DO NOT|STOP|ON|TRACKS", WHITE, 0x111111, 1F, 1.3F);
                break;
            case 3:
                plate("NO|TURN|ON RED", WHITE, 0x111111, 1F, 1.3F);
                break;
            case 4:
                plate("STOP|HERE|ON RED", WHITE, 0x111111, 1F, 1.3F);
                break;
            case 5:
                plate("NO TRAIN|HORN", WHITE, 0x111111, 1.2F, 0.8F);
                break;
            case 6:
                plate("REPORT EMERGENCY|OR PROBLEM|" + (own.length() > 2 ? own : "1-800-848-8715"), 0x14539A, WHITE,
                    1.5F, 1F);
                break;
            case 7:
                disc(0F, 2.5F, 0.02F, 0.66F, DARK);
                disc(0F, 2.5F, 0.025F, 0.62F, 0xF5C518);
                bar(-0.43F, 2.07F, 0.43F, 2.93F, 0.03F, 0.09F, DARK);
                bar(-0.43F, 2.93F, 0.43F, 2.07F, 0.03F, 0.09F, DARK);
                word("R", DARK, -0.36F, 2.5F, 0.04F, 0.3F, 0.34F);
                word("R", DARK, 0.36F, 2.5F, 0.04F, 0.3F, 0.34F);
                break;
            default:
                plate(own, WHITE, 0x111111, 1.3F, 1F);
        }
    }

    private void plate(String text, int back, int ink, float w, float h) {
        float cy = 1.9F + h / 2F;
        box(-w / 2F, cy - h / 2F, -0.01F, w / 2F, cy + h / 2F, 0.02F, back);
        word(text, ink, 0F, cy, 0.026F, w * 0.88F, h * 0.86F);
    }

    /** Highway lettering centered on a point, fitted into the given size. */
    private void word(String text, int rgb, float x, float y, float z, float w, float h) {
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glPushMatrix();
        GL11.glTranslatef(x, y, z);
        GL11.glScalef(1F / 64F, -1F / 64F, 1F / 1024F);
        Lettering.lettering(text, 2, rgb, 0F, 0F, w * 64F, h * 64F, h * 64F, 1F);
        GL11.glPopMatrix();
        GL11.glEnable(GL11.GL_LIGHTING);
    }

    private static void color(int rgb, float shade) {
        GL11.glColor4f((rgb >> 16 & 255) / 255F * shade, (rgb >> 8 & 255) / 255F * shade, (rgb & 255) / 255F * shade,
            1F);
    }

    private static void box(float x0, float y0, float z0, float x1, float y1, float z1, int rgb) {
        GL11.glDisable(GL11.GL_LIGHTING);
        float[][][] faces = { { { x0, y0, z1 }, { x1, y0, z1 }, { x1, y1, z1 }, { x0, y1, z1 } },
            { { x1, y0, z0 }, { x0, y0, z0 }, { x0, y1, z0 }, { x1, y1, z0 } },
            { { x0, y1, z1 }, { x1, y1, z1 }, { x1, y1, z0 }, { x0, y1, z0 } },
            { { x0, y0, z0 }, { x1, y0, z0 }, { x1, y0, z1 }, { x0, y0, z1 } },
            { { x1, y0, z1 }, { x1, y0, z0 }, { x1, y1, z0 }, { x1, y1, z1 } },
            { { x0, y0, z0 }, { x0, y0, z1 }, { x0, y1, z1 }, { x0, y1, z0 } } };
        float[] shade = { 1F, 0.8F, 1.05F, 0.55F, 0.7F, 0.7F };
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        Tessellator t = Tessellator.instance;
        for (int i = 0; i < faces.length; i++) {
            color(rgb, Math.min(1F, shade[i]));
            t.startDrawingQuads();
            for (float[] p : faces[i]) {
                t.addVertex(p[0], p[1], p[2]);
            }
            t.draw();
        }
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glColor4f(1F, 1F, 1F, 1F);
        GL11.glEnable(GL11.GL_LIGHTING);
    }

    /** A straight strut between two points of an x, y plane. */
    private static void bar(float x0, float y0, float x1, float y1, float z, float w, int rgb) {
        float length = (float) Math.hypot(x1 - x0, y1 - y0);
        GL11.glPushMatrix();
        GL11.glTranslatef(x0, y0, z);
        GL11.glRotatef((float) Math.toDegrees(Math.atan2(y1 - y0, x1 - x0)), 0F, 0F, 1F);
        box(0F, -w / 2F, -w / 2F, length, w / 2F, w / 2F, rgb);
        GL11.glPopMatrix();
    }

    private static void polygon(float x, float y, float z, float r, int sides, double start, int rgb) {
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        color(rgb, 1F);
        Tessellator t = Tessellator.instance;
        t.startDrawing(GL11.GL_POLYGON);
        for (int i = 0; i < sides; i++) {
            double a = start + i * Math.PI * 2 / sides;
            t.addVertex(x + r * Math.cos(a), y + r * Math.sin(a), z);
        }
        t.draw();
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glColor4f(1F, 1F, 1F, 1F);
        GL11.glEnable(GL11.GL_LIGHTING);
    }

    private static void disc(float x, float y, float z, float r, int rgb) {
        polygon(x, y, z, r, 20, 0D, rgb);
    }

    private static void octagon(float x, float y, float z, float r, int rgb) {
        polygon(x, y, z, r, 8, Math.PI / 8, rgb);
    }
}
