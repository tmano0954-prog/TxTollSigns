package com.txtollsigns;

import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.AdvancedModelLoader;
import net.minecraftforge.client.model.IModelCustom;

import org.lwjgl.opengl.GL11;

public class RenderUPost extends TileEntitySpecialRenderer {

    private static final ResourceLocation ATLAS = new ResourceLocation(
        TxTollSigns.ID,
        "textures/models/structure.png");

    private final IModelCustom base = load("upost_base");
    private final IModelCustom footing = load("s_upost_footing");

    private static IModelCustom load(String name) {
        return AdvancedModelLoader.loadModel(new ResourceLocation(TxTollSigns.ID, "models/" + name + ".obj"));
    }

    @Override
    public void renderTileEntityAt(TileEntity te, double x, double y, double z, float partial) {
        int meta = te.getBlockMetadata();
        float[] yaw = { 180F, 90F, 0F, -90F };
        GL11.glPushMatrix();
        GL11.glTranslated(x + 0.5D, y, z + 0.5D);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glColor4f(1F, 1F, 1F, 1F);
        bindTexture(ATLAS);
        footing.renderAll();

        bindTexture(PoleModels.STEEL);
        GL11.glPushMatrix();
        GL11.glRotatef(yaw[meta & 3], 0F, 1F, 0F);
        base.renderAll();
        GL11.glPopMatrix();

        for (int side = -1; side <= 1; side += 2) {
            int[] s = BlockUPost.side(meta, side);
            for (int i = 0; i < BlockUPost.high(meta); i++) {
                // A hanging sign draws its own piece of pole.
                if (te.getWorldObj()
                    .getBlock(te.xCoord + s[0], te.yCoord + 2 + i, te.zCoord + s[1]) instanceof BlockSign) continue;
                GL11.glPushMatrix();
                GL11.glTranslatef(s[0], 2 + i, s[1]);
                PoleModels.ARM.renderAll();
                GL11.glTranslatef(0F, 0.5F, 0F);
                GL11.glRotatef(180F, 0F, 0F, 1F);
                GL11.glTranslatef(0F, -0.5F, 0F);
                PoleModels.ARM.renderAll();
                GL11.glPopMatrix();
            }
            // Round cap on top of each upright.
            GL11.glPushMatrix();
            GL11.glTranslatef(s[0], 2 + BlockUPost.high(meta) - 0.5F, s[1]);
            PoleModels.JOINT.renderAll();
            GL11.glPopMatrix();
        }
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glPopMatrix();
    }
}
