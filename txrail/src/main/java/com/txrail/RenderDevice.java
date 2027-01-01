package com.txrail;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;

import org.lwjgl.opengl.GL11;

import com.txdotapi.Lettering;

/** Draws the equipment from its OBJ models, with lettering and flat sign faces added; +z is the front. */
public class RenderDevice extends TileEntitySpecialRenderer implements IItemRenderer {

    /** For each kind, what the inventory picture centers on and how much it has to fit: { x, y, extent }. */
    private static final float[][] FIT = { { 0F, 0.3F, 1F }, { 0F, 0.55F, 1.2F }, { 0F, 0.5F, 2F },
        { 0F, 0.5F, 2F }, { 0F, 0.55F, 1.9F }, { -0.5F, 1.2F, 3.4F }, { 0F, 1.1F, 0.75F }, { -3.6F, 3.5F, 8.6F },
        { -3.6F, 3.5F, 8.6F }, { 0F, 1.3F, 2.8F }, { 0F, 1.4F, 3.1F }, { -3.6F, 3.4F, 8.6F }, { 0F, 2.3F, 4.8F },
        { -0.3F, 3.3F, 6.8F } };

    private final TileBase[] models = new TileBase[BlockPart.KINDS.length];

    private static int kind(ItemStack stack) {
        Block block = Block.getBlockFromItem(stack.getItem());
        return block instanceof BlockPart ? ((BlockPart) block).kind : 0;
    }

    @Override
    public boolean handleRenderType(ItemStack item, ItemRenderType type) {
        return true;
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
        return type != ItemRenderType.INVENTORY;
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
        int kind = kind(stack);
        if (models[kind] == null) {
            models[kind] = (TileBase) ((BlockPart) Block.getBlockFromItem(stack.getItem())).createNewTileEntity(null, 0);
            if (models[kind] instanceof TileGate) ((TileGate) models[kind]).width = 3;
            if (models[kind] instanceof TileAssembly) ((TileAssembly) models[kind]).width = 4;
        }
        float[] fit = FIT[kind];
        GL11.glPushMatrix();
        if (type == ItemRenderType.INVENTORY) {
            GL11.glTranslatef(8F, 8F, 0F);
            GL11.glScalef(16F, -16F, 16F);
            GL11.glRotatef(15F, 1F, 0F, 0F);
            GL11.glRotatef(20F, 0F, 1F, 0F);
        } else if (type != ItemRenderType.ENTITY) GL11.glTranslatef(0.5F, 0.5F, 0.5F);
        float scale = 1F / fit[2];
        GL11.glScalef(scale, scale, scale);
        GL11.glTranslatef(-fit[0], -fit[1], 0F);
        draw(models[kind], kind, 0F);
        GL11.glPopMatrix();
    }


    private static final int DARK = 0x17171A, WHITE = 0xF2F2F0, RED = 0xC8202A;

    @Override
    public void renderTileEntityAt(TileEntity te, double x, double y, double z, float partial) {
        TileBase tile = (TileBase) te;
        Block block = tile.getBlockType();
        if (!(block instanceof BlockPart)) return;
        GL11.glPushMatrix();
        GL11.glTranslated(x + 0.5D, y, z + 0.5D);
        GL11.glRotatef(tile.angle, 0F, 1F, 0F);
        GL11.glScalef(tile.size, tile.size, tile.size);
        draw(tile, ((BlockPart) block).kind, partial);
        GL11.glPopMatrix();
    }

    /** Draws one piece of equipment; a tile with no world is drawn at rest, for the inventory. */
    private void draw(TileBase tile, int kind, float partial) {
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glColor4f(1F, 1F, 1F, 1F);
        Lettering.begin();
        Models.bind();
        if (tile instanceof TileControl) bungalow((TileControl) tile);
        else if (tile instanceof TileMarker) sign((TileMarker) tile);
        else if (tile instanceof TileAssembly) assembly((TileAssembly) tile, partial);
        else column(tile, kind, partial);
        GL11.glColor4f(1F, 1F, 1F, 1F);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glEnable(GL11.GL_LIGHTING);
    }

    /** One block of a mast built from parts: its length of pole, and whatever is mounted there. */
    private void column(TileBase tile, int kind, float partial) {
        if (kind == BlockPart.MAST) {
            Models.draw("mast_base");
            Models.draw("pole", 0F, 0F, 0F);
            return;
        }
        Models.draw("pole");
        // Whatever is at the top of the stack gets a cap.
        World world = tile.getWorldObj();
        if (!(tile instanceof TileBell)
            && (world == null || !(world.getTileEntity(tile.xCoord, tile.yCoord + 1, tile.zCoord) instanceof TileBase)))
            Models.draw("cap", 0F, 1F, 0F);
        if (tile instanceof TileBuck) crossbuck(0F, 0.5F, 0.13F, ((TileBuck) tile).black, ((TileBuck) tile).tracks);
        else if (tile instanceof TileLights) {
            TileLights t = (TileLights) tile;
            lamps(t, 0F, 0.5F, 0.12F, t.front, t.back, partial);
        } else if (tile instanceof TileGate) {
            TileGate g = (TileGate) tile;
            Models.draw("gate_box", 0F, 0.55F, 0F);
            arm(g, 0.55F, g.width, g.right, partial);
        } else if (tile instanceof TileBell) Models.draw("bell", 0F, 0.9F, 0F);
    }

    private void assembly(TileAssembly t, float partial) {
        int kind = t.kind;
        if (kind == BlockPart.FLASHER || kind == BlockPart.GATE_POST) {
            Models.draw(kind == BlockPart.FLASHER ? "flasher_post" : "gate_post");
            lamps(t, 0F, 2.6F, 0.15F, t.front, t.back, partial);
            crossbuck(0F, 3.65F, 0.13F, t.black, 1);
            if (kind == BlockPart.GATE_POST) arm(t, 1.1F, t.width, t.right, partial);
        } else if (kind == BlockPart.ARM_SIGNAL) {
            Models.draw("cantilever_signal");
            lamps(t, 0F, 2.55F, 0.27F, t.front, t.back, partial);
            crossbuck(0F, 3.75F, 0.22F, t.black, 1);
            if (!t.overhead) return;
            for (float x : new float[] { -3.4F, -6.6F }) {
                lamps(t, x, 5.23F, 0.44F, t.front, false, partial);
                lamps(t, x, 5.23F, -0.44F, false, t.back, partial);
            }
        } else if (kind == BlockPart.ARM_BUCK) {
            Models.draw("cantilever_crossbuck");
            lamps(t, 0F, 2.55F, 0.27F, t.front, t.back, partial);
            crossbuck(-4.6F, 5.82F, 0.43F, t.black, 1);
            crossbuck(-4.6F, 5.82F, -0.49F, t.black, 1);
        } else Models.draw("cantilever");
    }

    private static long time(TileEntity t) {
        return t.getWorldObj() == null ? 0L
            : t.getWorldObj()
                .getTotalWorldTime();
    }

    private static void fullBright() {
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240F, 240F);
        GL11.glDisable(GL11.GL_LIGHTING);
    }

    /** A pair of red lamps that take turns, on the front, the back or both. */
    private void lamps(TileCrossing t, float x, float y, float z, boolean front, boolean back, float partial) {
        if (!front && !back) return;
        long now = time(t);
        boolean on = t.getWorldObj() != null && t.flashing(now), first = (now / 10 & 1) == 0;
        GL11.glPushMatrix();
        GL11.glTranslatef(x, y, z);
        Models.bind();
        Models.draw("lamp_bar");
        for (int side = 0; side < 2; side++) {
            if (side == 0 ? !front : !back) continue;
            GL11.glPushMatrix();
            if (side == 1) GL11.glRotatef(180F, 0F, 1F, 0F);
            for (int i = 0; i < 2; i++) {
                float cx = i == 0 ? -0.48F : 0.48F;
                boolean lit = on && first == (i == 0);
                Models.draw("lamp", cx, 0F, 0F);
                float u = OpenGlHelper.lastBrightnessX, v = OpenGlHelper.lastBrightnessY;
                if (lit) fullBright();
                Models.draw(lit ? "lens_on" : "lens_off", cx, 0F, 0F);
                if (lit) {
                    OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, u, v);
                    GL11.glEnable(GL11.GL_LIGHTING);
                }
            }
            GL11.glPopMatrix();
        }
        GL11.glPopMatrix();
    }

    /** The counterweights and striped arm of a gate, turning about the shaft at the given height. */
    private void arm(TileCrossing t, float y, int width, boolean right, float partial) {
        long now = time(t);
        boolean working = t.getWorldObj() != null;
        float down = working ? t.down(now + partial) : 0F;
        GL11.glPushMatrix();
        GL11.glTranslatef(right ? 0.2F : -0.2F, y, 0.42F);
        // Everything is built pointing +x; turning it about y sends it left.
        if (!right) GL11.glRotatef(180F, 0F, 1F, 0F);
        GL11.glRotatef(85F * (1F - down), 0F, 0F, 1F);
        Models.bind();
        Models.draw("counterweight");
        for (int i = 0; i < width * 2; i++) {
            Models.draw(i % 2 == 0 ? "arm_white" : "arm_red", i * 0.5F, 0F, 0F);
        }
        // Three lamps along the arm: the tip one steady, the other two taking turns.
        boolean flashing = working && t.flashing(now);
        float u = OpenGlHelper.lastBrightnessX, v = OpenGlHelper.lastBrightnessY;
        for (int i = 1; i <= 3; i++) {
            boolean lit = flashing && (i == 3 || (now / 10 & 1) == (i & 1));
            if (lit) fullBright();
            Models.draw(lit ? "arm_light" : "arm_light_off", i * width / 3F - 0.2F, 0F, 0F);
            if (lit) {
                OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, u, v);
                GL11.glEnable(GL11.GL_LIGHTING);
            }
        }
        GL11.glPopMatrix();
    }

    private void crossbuck(float x, float y, float z, boolean black, int tracks) {
        Models.bind();
        Models.draw(black ? "crossbuck_black" : "crossbuck_white", x, y, z);
        if (tracks > 1) {
            box(x - 0.35F, y - 1.05F, z - 0.04F, x + 0.35F, y - 0.55F, z, WHITE);
            word(tracks + "|TRACKS", 0x111111, x, y - 0.8F, z + 0.005F, 0.62F, 0.42F);
            Models.bind();
        }
    }

    private void bungalow(TileControl t) {
        Models.draw("cabinet");
        String[] s = t.texts();
        word(s[4] + "|" + s[0], 0x111111, -0.1F, 2.03F, 0.51F, 0.62F, 0.26F);
        word("M.P. " + s[1] + "|DOT " + s[2], 0x111111, -0.1F, 1.74F, 0.51F, 0.62F, 0.26F);
        word("GRADE CROSSING HOTLINE|" + s[3], 0x111111, -0.1F, 1.49F, 0.51F, 0.62F, 0.18F);
        if (s[5].length() > 0) {
            box(-0.44F, 1.25F, 0.48F, 0.12F, 1.35F, 0.5F, 0x1D5FA8);
            word(s[5], WHITE, -0.16F, 1.3F, 0.505F, 0.52F, 0.08F);
        }
        Models.bind();
    }

    private void sign(TileMarker t) {
        Models.draw("sign_post");
        String own = t.texts()[0] + "|" + t.texts()[1] + "|" + t.texts()[2];
        switch (t.type) {
            case 0:
                crossbuck(0F, 2.4F, 0.02F, false, 1);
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
