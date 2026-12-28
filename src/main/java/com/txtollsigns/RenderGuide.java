package com.txtollsigns;

import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.AdvancedModelLoader;
import net.minecraftforge.client.model.IModelCustom;

import org.lwjgl.opengl.GL11;

public class RenderGuide extends TileEntitySpecialRenderer {

    private static final ResourceLocation ATLAS = new ResourceLocation(
        TxTollSigns.ID,
        "textures/models/structure.png");

    private final IModelCustom back = load("sign_back");
    private final IModelCustom beacon = load("flasher");
    private final IModelCustom lens = load("flasher_lens");
    private final IModelCustom lensOff = load("flasher_lens_off");
    private final IModelCustom solar = load("solar_panel");

    private static IModelCustom load(String name) {
        return AdvancedModelLoader.loadModel(new ResourceLocation(TxTollSigns.ID, "models/s_" + name + ".obj"));
    }

    @Override
    public void renderTileEntityAt(TileEntity te, double x, double y, double z, float partial) {
        TileGuide tile = (TileGuide) te;
        GuideData d = tile.data;
        long time = te.getWorldObj()
            .getTotalWorldTime();
        if (time - tile.powerChecked >= 20 || time < tile.powerChecked) {
            tile.powerChecked = time;
            tile.powered = tile.getLink() != null ? Wire.powered(te.getWorldObj(), tile.getLink())
                : !Power.switchedOff(te.getWorldObj(), te.xCoord, te.yCoord, te.zCoord);
            tile.toll = Power.toll(te.getWorldObj(), te.xCoord, te.yCoord, te.zCoord);
        }
        Wire.draw(te, tile.getLink(), x, y, z);
        float[] yaw = { 180F, 90F, 0F, -90F };
        float w = d.width, h = d.height, top = 0.5F + h / 2F;

        GL11.glPushMatrix();
        GL11.glTranslated(x + 0.5D, y, z + 0.5D);
        GL11.glRotatef(yaw[te.getBlockMetadata() & 3], 0F, 1F, 0F);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glColor4f(1F, 1F, 1F, 1F);

        // Face of the sign, in sign units.
        GL11.glPushMatrix();
        GL11.glTranslatef(-w / 2F, top, tile.face());
        GL11.glScalef(1F / GuideData.UNIT, -1F / GuideData.UNIT, 1F / GuideData.UNIT);
        GuideDraw.sign(d, tile.toll);
        GL11.glPopMatrix();

        // Back of the panel, and of any tab standing above it.
        GL11.glPushMatrix();
        GL11.glTranslatef(w / 2F, top, TileGuide.FACE - 0.01F);
        GL11.glRotatef(180F, 0F, 1F, 0F);
        GL11.glScalef(1F / GuideData.UNIT, -1F / GuideData.UNIT, 1F / GuideData.UNIT);
        float pw = w * GuideData.UNIT;
        if (!d.rigidBack) {
            GuideDraw.round(0, 0, pw, h * GuideData.UNIT, d.corners == 0 ? 8 : 0, 0x8C9094);
            for (int i = 0; i < d.width; i++) {
                GuideDraw.round(i * 64 + 28, 0, 8, h * GuideData.UNIT, 0, 0x6E7276);
            }
        }
        for (GuideData.Element e : d.elements) {
            if (e.type == GuideData.PLATE && e.y - e.h / 2F < 0) {
                GuideDraw.round(pw - e.x - e.w / 2F, e.y - e.h / 2F, e.w, e.h, d.corners == 2 ? 0 : 8, 0x8C9094);
            }
        }
        GL11.glPopMatrix();
        GL11.glColor4f(1F, 1F, 1F, 1F);

        if (d.length > 1) sides(w, h, tile.face() - 0.002F);

        bindTexture(ATLAS);
        if (d.rigidBack) {
            // The ribbed sheet, one block at a time, pulled in a little so it hides behind the rounded corners.
            GL11.glPushMatrix();
            GL11.glTranslatef(0F, 0.5F, TileGuide.FACE - 0.506F);
            GL11.glScalef((w - 0.08F) / w, (h - 0.08F) / h, 1F);
            for (int i = 0; i < d.width; i++) {
                for (int j = 0; j < d.height; j++) {
                    GL11.glPushMatrix();
                    GL11.glTranslatef(-w / 2F + 0.5F + i, -h / 2F + j, 0F);
                    back.renderAll();
                    GL11.glPopMatrix();
                }
            }
            GL11.glPopMatrix();
        }
        if (d.beacons > 0) {
            for (int i = 0; i < d.beacons; i++) {
                float bx = d.beacons == 1 ? w / 2F - 0.6F : (i == 0 ? -1F : 1F) * (w / 2F - 0.6F);
                beacon(bx, top, tile.face(), tile.powered && ((time / 10 + i) & 1) == 0);
            }
            GL11.glPushMatrix();
            GL11.glTranslatef(0F, top, tile.face() - 0.2F);
            solar.renderAll();
            GL11.glPopMatrix();
        }
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glPopMatrix();
    }

    private void beacon(float x, float y, float face, boolean lit) {
        GL11.glPushMatrix();
        GL11.glTranslatef(x, y, face - 0.15F);
        beacon.renderAll();
        lamp(lit, lens, lensOff);
        GL11.glPopMatrix();
    }

    /** Closes in the top, bottom and ends of a sign with some length to it. */
    private void sides(float w, float h, float front) {
        float x = w / 2F - 0.06F, y0 = 0.5F - h / 2F + 0.06F, y1 = 0.5F + h / 2F - 0.06F, back = TileGuide.FACE - 0.012F;
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_CULL_FACE);
        side(0.62F, -x, y1, back, x, y1, back, x, y1, front, -x, y1, front);
        side(0.34F, -x, y0, back, x, y0, back, x, y0, front, -x, y0, front);
        side(0.48F, -x, y0, back, -x, y1, back, -x, y1, front, -x, y0, front);
        side(0.48F, x, y0, back, x, y1, back, x, y1, front, x, y0, front);
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glColor4f(1F, 1F, 1F, 1F);
    }

    private void side(float shade, float... p) {
        GL11.glColor4f(shade, shade, shade + 0.02F, 1F);
        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        for (int i = 0; i < p.length; i += 3) {
            t.addVertex(p[i], p[i + 1], p[i + 2]);
        }
        t.draw();
    }

    /** A lit lens ignores the darkness around it. */
    static void lamp(boolean lit, IModelCustom on, IModelCustom off) {
        float u = OpenGlHelper.lastBrightnessX, v = OpenGlHelper.lastBrightnessY;
        if (lit) OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240F, 240F);
        (lit ? on : off).renderAll();
        if (lit) OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, u, v);
    }
}
