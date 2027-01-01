package com.txtollsigns;

import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.AdvancedModelLoader;
import net.minecraftforge.client.model.IModelCustom;

import org.lwjgl.opengl.GL11;

import com.txdotapi.TrainDetector;

/** A black case with the pixel board on its front. Dark unless wired to a control box that calls for it. */
public class RenderBlankout extends TileEntitySpecialRenderer {

    private static final ResourceLocation ATLAS = new ResourceLocation(
        TxTollSigns.ID,
        "textures/models/structure.png");

    private final IModelCustom cube = AdvancedModelLoader
        .loadModel(new ResourceLocation(TxTollSigns.ID, "models/s_sig_black.obj"));

    @Override
    public void renderTileEntityAt(TileEntity te, double x, double y, double z, float partial) {
        TileBlankout tile = (TileBlankout) te;
        BlankoutSetup s = tile.setup;
        float[] yaw = { 180F, 90F, 0F, -90F };
        float size = BlankoutSetup.BLOCKS[s.size], cy = tile.centerY(), cz = tile.centerZ();

        String picture = null;
        TileEntity wired = Wire.target(te.getWorldObj(), tile.getLink());
        long now = te.getWorldObj()
            .getTotalWorldTime();
        boolean blink = (now / 10 & 1) == 0, swap = (now / 20 & 1) == 1;
        if (wired instanceof TileController) {
            TileController control = (TileController) wired;
            control.count();
            int[] state = control.state(s.phase, (now + partial) / 20D);
            picture = s.picture(control.timing, state[0], blink, swap, control.train);
        } else if (wired instanceof TrainDetector) {
            picture = s.picture(null, Timing.RED, blink, swap, ((TrainDetector) wired).trainApproaching());
        }

        Wire.draw(te, tile.getLink(), x, y, z);
        GL11.glPushMatrix();
        GL11.glTranslated(x + 0.5D, y, z + 0.5D);
        GL11.glRotatef(yaw[te.getBlockMetadata() & 3], 0F, 1F, 0F);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glColor4f(1F, 1F, 1F, 1F);
        bindTexture(ATLAS);
        if (s.mount == BlankoutSetup.POST) box(0F, (cy - size / 2F) / 2F, 0F, 0.09F, cy - size / 2F, 0.09F);
        box(0F, cy, cz, size, size, 0.2F);

        GL11.glTranslatef(0F, cy, cz + 0.102F);
        float scale = size * 0.88F / 100F;
        GL11.glScalef(scale, -scale, scale * 0.02F);
        float u = OpenGlHelper.lastBrightnessX, v = OpenGlHelper.lastBrightnessY;
        if (picture != null) OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240F, 240F);
        LedDraw.face(s, picture);
        if (picture != null) OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, u, v);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glPopMatrix();
    }

    private void box(float x, float y, float z, float w, float h, float d) {
        GL11.glPushMatrix();
        GL11.glTranslatef(x, y, z);
        GL11.glScalef(w, h, d);
        cube.renderAll();
        GL11.glPopMatrix();
    }
}
