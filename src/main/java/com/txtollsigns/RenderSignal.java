package com.txtollsigns;

import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.AdvancedModelLoader;
import net.minecraftforge.client.model.IModelCustom;

import org.lwjgl.opengl.GL11;

/** Builds a traffic light from a few small OBJ parts, then puts a bulb image in each section. */
public class RenderSignal extends TileEntitySpecialRenderer {

    private static final float SECTION = 0.38F;
    private static final ResourceLocation ATLAS = new ResourceLocation(
        TxTollSigns.ID,
        "textures/models/structure.png");

    private final IModelCustom black = load("sig_black");
    private final IModelCustom yellow = load("sig_yellow");
    private final IModelCustom visor = load("sig_visor");

    private static IModelCustom load(String name) {
        return AdvancedModelLoader.loadModel(new ResourceLocation(TxTollSigns.ID, "models/s_" + name + ".obj"));
    }

    @Override
    public void renderTileEntityAt(TileEntity te, double x, double y, double z, float partial) {
        SignalSetup s = ((TileSignal) te).setup;
        float[] yaw = { 180F, 90F, 0F, -90F };
        float w = s.across() * SECTION;
        float h = s.tall() * SECTION;
        float rim = s.backplate ? 0.08F : 0F;
        // Middle of the head, measured from the bottom center of its block; +z is the front.
        float cy = 0.5F, cz = 0F;
        if (s.mount == 0) cy = h / 2F + rim + 0.12F;
        else if (s.mount == 1) {
            cy = 1.5F;
            cz = 0.23F;
        } else cz = -0.6F;

        Wire.draw(te, ((TileSignal) te).getLink(), x, y, z);
        GL11.glPushMatrix();
        GL11.glTranslated(x + 0.5D, y, z + 0.5D);
        GL11.glRotatef(yaw[te.getBlockMetadata() & 3], 0F, 1F, 0F);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glColor4f(1F, 1F, 1F, 1F);
        bindTexture(ATLAS);

        if (s.mount == 0) box(black, 0F, (cy - h / 2F) / 2F, 0F, 0.09F, cy - h / 2F, 0.09F);
        else if (s.mount == 1) box(black, 0F, cy, 0.05F, 0.09F, 0.09F, 0.14F);
        else {
            // Two brackets back to a pole in the block behind.
            for (int side = -1; side <= 1; side += 2) {
                box(black, 0F, cy + side * Math.min(0.25F, h / 3F), -0.76F, 0.06F, 0.06F, 0.22F);
            }
        }

        IModelCustom body = s.yellowBody ? yellow : black;
        if (s.backplate) {
            box(black, 0F, cy, cz - 0.09F, w + 2F * rim, h + 2F * rim, 0.02F);
            if (s.yellowEdge) {
                float t = 0.04F, ex = w / 2F + rim - t / 2F, ey = h / 2F + rim - t / 2F;
                box(yellow, 0F, cy + ey, cz - 0.075F, w + 2F * rim, t, 0.012F);
                box(yellow, 0F, cy - ey, cz - 0.075F, w + 2F * rim, t, 0.012F);
                box(yellow, ex, cy, cz - 0.075F, t, h + 2F * rim, 0.012F);
                box(yellow, -ex, cy, cz - 0.075F, t, h + 2F * rim, 0.012F);
            }
        }

        // Dark unless wired to a control box.
        TileEntity wired = Wire.target(te.getWorldObj(), ((TileSignal) te).getLink());
        TileController control = wired instanceof TileController ? (TileController) wired : null;
        long now = te.getWorldObj()
            .getTotalWorldTime();
        boolean blink = (now / 10 & 1) == 0;
        int[] state = { Timing.RED, Timing.RED };
        if (control != null) {
            control.count();
            state = control.timing
                .state(s.phase, control.arrows[0], control.arrows[1], (now + partial) / 20D);
        }

        for (int i = 0; i < s.count(); i++) {
            float[] p = s.place(i);
            float lx = p[0] * SECTION, ly = cy + p[1] * SECTION;
            bindTexture(ATLAS);
            box(body, lx, ly, cz, SECTION, SECTION, 0.2F);
            GL11.glPushMatrix();
            GL11.glTranslatef(lx, ly, cz + 0.1F);
            visor.renderAll();
            boolean on = control != null && s.lit(s.bulbs[i], control.timing, state[0], state[1], blink);
            bindTexture(new ResourceLocation(TxTollSigns.ID, SignalSetup.texture(s.bulbs[i], on)));
            float u = OpenGlHelper.lastBrightnessX, v = OpenGlHelper.lastBrightnessY;
            if (on) OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240F, 240F);
            lens(0.155F, 0.006F);
            if (on) OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, u, v);
            GL11.glPopMatrix();
        }
        GL11.glColor4f(1F, 1F, 1F, 1F);
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glPopMatrix();
    }

    private static void box(IModelCustom cube, float x, float y, float z, float w, float h, float d) {
        GL11.glPushMatrix();
        GL11.glTranslatef(x, y, z);
        GL11.glScalef(w, h, d);
        cube.renderAll();
        GL11.glPopMatrix();
    }

    private static void lens(float r, float z) {
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        t.addVertexWithUV(-r, -r, z, 0, 1);
        t.addVertexWithUV(r, -r, z, 1, 1);
        t.addVertexWithUV(r, r, z, 1, 0);
        t.addVertexWithUV(-r, r, z, 0, 0);
        t.draw();
        GL11.glDisable(GL11.GL_BLEND);
    }
}
