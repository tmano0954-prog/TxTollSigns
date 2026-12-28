package com.txtollsigns;

import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import org.lwjgl.opengl.GL11;

public class RenderPole extends TileEntitySpecialRenderer {

    private static final ForgeDirection[] SIDES = { ForgeDirection.EAST, ForgeDirection.NORTH, ForgeDirection.WEST,
        ForgeDirection.SOUTH };

    @Override
    public void renderTileEntityAt(TileEntity te, double x, double y, double z, float partial) {
        World world = te.getWorldObj();
        int bx = te.xCoord, by = te.yCoord, bz = te.zCoord;
        boolean down = BlockPost.connects(world, bx, by, bz, ForgeDirection.DOWN);
        boolean up = BlockPost.connects(world, bx, by, bz, ForgeDirection.UP);
        boolean[] side = new boolean[4];
        int count = 0, only = 0;
        for (int i = 0; i < 4; i++) {
            side[i] = BlockPost.connects(world, bx, by, bz, SIDES[i]);
            if (side[i]) {
                count++;
                only = i;
            }
        }

        bindTexture(PoleModels.STEEL);
        GL11.glPushMatrix();
        GL11.glTranslated(x + 0.5D, y, z + 0.5D);
        // Highlights are baked into the texture, so block lighting is turned off.
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glColor4f(1F, 1F, 1F, 1F);

        if (count == 0) {
            arm(0F, 0F, 0F);
            arm(180F, 0F, 1F);
            if (!down && world.getBlock(bx, by - 1, bz)
                .isOpaqueCube()) PoleModels.FLANGE.renderAll();
        } else if (count == 1 && !(up && down)) {
            // The end of a crossbar curves up, or down if it only has a pole below.
            GL11.glPushMatrix();
            GL11.glTranslatef(0F, 0.5F, 0F);
            int turn = only;
            if (down) {
                GL11.glRotatef(180F, 1F, 0F, 0F);
                if (turn == 1 || turn == 3) turn = 4 - turn;
            }
            GL11.glRotatef(turn * 90F, 0F, 1F, 0F);
            GL11.glTranslatef(0F, -0.5F, 0F);
            PoleModels.ELBOW.renderAll();
            GL11.glPopMatrix();
        } else {
            if (up) arm(0F, 0F, 0F);
            if (down) arm(180F, 0F, 1F);
            if (side[0]) arm(-90F, 0F, 1F);
            if (side[2]) arm(90F, 0F, 1F);
            if (side[1]) arm(-90F, 1F, 0F);
            if (side[3]) arm(90F, 1F, 0F);
            PoleModels.JOINT.renderAll();
        }

        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glPopMatrix();
    }

    /** The upward half pole, turned about the block's center toward another side. */
    private void arm(float angle, float ax, float az) {
        GL11.glPushMatrix();
        GL11.glTranslatef(0F, 0.5F, 0F);
        if (angle != 0F) GL11.glRotatef(angle, ax, 0F, az);
        GL11.glTranslatef(0F, -0.5F, 0F);
        PoleModels.ARM.renderAll();
        GL11.glPopMatrix();
    }
}
