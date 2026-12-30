package com.txtollsigns;

import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;

import org.lwjgl.opengl.GL11;

public class RenderStreet extends TileEntitySpecialRenderer {

    @Override
    public void renderTileEntityAt(TileEntity te, double x, double y, double z, float partial) {
        if (!(te.getBlockType() instanceof BlockStreet)) return;
        TileStreet tile = (TileStreet) te;
        StreetSetup s = tile.setup;
        int design = ((BlockStreet) te.getBlockType()).design;
        float[] yaw = { 180F, 90F, 0F, -90F };
        float cy = s.mount == StreetSetup.ARM ? 1.5F : s.mount == StreetSetup.POST ? 0.8F : 0.5F;
        float cz = s.mount == StreetSetup.ARM ? 0.13F : s.mount == StreetSetup.SIDE ? -0.8F : 0F;

        GL11.glPushMatrix();
        GL11.glTranslated(x + 0.5D, y, z + 0.5D);
        GL11.glRotatef(yaw[te.getBlockMetadata() & 3], 0F, 1F, 0F);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);

        if (s.mount == StreetSetup.POST) {
            bindTexture(PoleModels.STEEL);
            GL11.glColor4f(1F, 1F, 1F, 1F);
            PoleModels.ARM.renderAll();
        }
        GL11.glTranslatef(0F, cy, cz);
        float half = StreetDraw.width(s, design) / 128F, tall = StreetDraw.HEIGHT / 128F;

        GL11.glPushMatrix();
        GL11.glTranslatef(0F, 0F, 0.012F);
        GL11.glScalef(1F / 64F, -1F / 64F, 1F / 64F);
        StreetDraw.face(s, design);
        GL11.glPopMatrix();

        // Plain gray back.
        GL11.glPushMatrix();
        GL11.glRotatef(180F, 0F, 1F, 0F);
        GL11.glScalef(1F / 64F, -1F / 64F, 1F / 64F);
        GuideDraw.begin();
        GuideDraw.round(-half * 64F, -tall * 64F, half * 128F, tall * 128F, 3F, 0x6E7073);
        GL11.glPopMatrix();

        GL11.glDisable(GL11.GL_BLEND);
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glPopMatrix();
    }
}
