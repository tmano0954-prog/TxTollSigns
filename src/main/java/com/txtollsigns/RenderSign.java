package com.txtollsigns;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

public class RenderSign extends TileEntitySpecialRenderer {


    private static ResourceLocation tex(String name) {
        return new ResourceLocation(TxTollSigns.ID, "textures/signs/" + name + ".png");
    }

    @Override
    public void renderTileEntityAt(TileEntity te, double x, double y, double z, float partial) {
        TileSign sign = (TileSign) te;
        Styles.Style s = sign.getStyle();
        int meta = sign.getBlockMetadata();
        int facing = (meta & 3) + 2;
        boolean wall = (meta & 4) != 0;
        float yaw = facing == 2 ? 180F : facing == 3 ? 0F : facing == 4 ? -90F : 90F;

        float w = s.width * sign.size;
        float h = s.height * sign.size;
        float y0 = sign.align == 0 ? 0F : sign.align == 1 ? (1F - h) / 2F : 1F - h;
        float front = wall ? -0.5F + 0.07F : 0.08F;

        GL11.glPushMatrix();
        GL11.glTranslated(x + 0.5D, y, z + 0.5D);
        GL11.glRotatef(yaw, 0F, 1F, 0F);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glColor4f(1F, 1F, 1F, 1F);

        if (!wall) post();

        bindTexture(tex(s.id));
        quad(-w / 2F, y0, w / 2F, y0 + h, front, 0, 0, 1, 1);

        // Grey back with the same outline, seen from behind.
        bindTexture(tex(s.id + "_back"));
        GL11.glPushMatrix();
        GL11.glRotatef(180F, 0F, 1F, 0F);
        quad(-w / 2F, y0, w / 2F, y0 + h, -(front - 0.01F), 1, 0, 0, 1);
        GL11.glPopMatrix();

        if (s.hasText() && !sign.getText()
            .isEmpty()) {
            int rgb = sign.getColor() == 0 ? s.color : TileSign.COLORS[sign.getColor()];
            GL11.glPushMatrix();
            GL11.glTranslatef(-w / 2F, y0 + h, front + 0.004F);
            GL11.glScalef(1F / 64F, -1F / 64F, 1F / 64F);
            GuideDraw.begin();
            GuideDraw.signText(s, sign.getText(), sign.getFont(), rgb, 0, 0, w * 64F, h * 64F, sign.tx, sign.ty,
                sign.textSize, sign.stretch);
            GL11.glPopMatrix();
        }

        GL11.glDisable(GL11.GL_BLEND);
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glPopMatrix();
    }

    /** A flat quad facing local +Z. */
    private void quad(float x0, float y0, float x1, float y1, float z, float u0, float v0, float u1, float v1) {
        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        t.addVertexWithUV(x0, y0, z, u0, v1);
        t.addVertexWithUV(x1, y0, z, u1, v1);
        t.addVertexWithUV(x1, y1, z, u1, v0);
        t.addVertexWithUV(x0, y1, z, u0, v0);
        t.draw();
    }

    /** The piece of round pole behind a free-standing sign. */
    private void post() {
        bindTexture(PoleModels.STEEL);
        GL11.glColor4f(1F, 1F, 1F, 1F);
        PoleModels.ARM.renderAll();
        GL11.glPushMatrix();
        GL11.glTranslatef(0F, 0.5F, 0F);
        GL11.glRotatef(180F, 0F, 0F, 1F);
        GL11.glTranslatef(0F, -0.5F, 0F);
        PoleModels.ARM.renderAll();
        GL11.glPopMatrix();
    }
}
