package com.txrail;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraftforge.client.event.RenderWorldLastEvent;

import org.lwjgl.opengl.GL11;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** While the track item is held, outlines in the world where the piece would go: green fits, red does not. */
public class TrackGhost {

    @SubscribeEvent
    public void draw(RenderWorldLastEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null) return;
        ItemStack held = mc.thePlayer.getHeldItem();
        MovingObjectPosition hit = mc.objectMouseOver;
        if (held == null || !(held.getItem() instanceof ItemTrack) || hit == null
            || hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK) return;
        Vec3 at = hit.hitVec;
        TrackSpec s = Laying.plan(mc.theWorld, ItemTrack.spec(held), hit.blockX, hit.blockY, hit.blockZ, hit.sideHit,
            at.xCoord, at.zCoord, mc.thePlayer.rotationYaw);
        if (s == null) return;
        boolean fits = Laying.fits(mc.theWorld, s);
        EntityLivingBase eye = mc.renderViewEntity;
        float f = event.partialTicks;
        GL11.glPushMatrix();
        GL11.glTranslated(
            -(eye.lastTickPosX + (eye.posX - eye.lastTickPosX) * f),
            -(eye.lastTickPosY + (eye.posY - eye.lastTickPosY) * f),
            -(eye.lastTickPosZ + (eye.posZ - eye.lastTickPosZ) * f));
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glLineWidth(3F);
        double gauge = TrackSpec.GAUGES[s.gauge], y = s.railTop() + 0.04D;
        for (TrackPath path : s.paths()) {
            for (double side : new double[] { -s.halfWidth(), -gauge / 2, gauge / 2, s.halfWidth() }) {
                boolean rail = Math.abs(side) < s.halfWidth();
                GL11.glColor4f(fits ? 0.2F : 1F, fits ? 1F : 0.2F, 0.25F, rail ? 0.95F : 0.55F);
                Tessellator t = Tessellator.instance;
                t.startDrawing(GL11.GL_LINE_STRIP);
                for (double d = 0; d < path.length + 0.5D; d += 0.5D) {
                    double[] p = path.at(Math.min(d, path.length));
                    t.addVertex(p[0] + side * Math.cos(p[2]), y, p[1] - side * Math.sin(p[2]));
                }
                t.draw();
            }
        }
        GL11.glLineWidth(1F);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glColor4f(1F, 1F, 1F, 1F);
        GL11.glPopMatrix();
    }
}
