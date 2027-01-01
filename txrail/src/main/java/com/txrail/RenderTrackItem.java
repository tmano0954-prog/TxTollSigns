package com.txrail;

import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;

import org.lwjgl.opengl.GL11;

/** Shows the track item as a short length of real track. */
public class RenderTrackItem implements IItemRenderer {

    @Override
    public boolean handleRenderType(ItemStack item, ItemRenderType type) {
        return true;
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
        return type != ItemRenderType.INVENTORY;
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
        TrackSpec s = ItemTrack.spec(item);
        GL11.glPushMatrix();
        if (type == ItemRenderType.INVENTORY) {
            GL11.glTranslatef(8F, 8F, 0F);
            GL11.glScalef(16F, -16F, 16F);
            GL11.glRotatef(40F, 1F, 0F, 0F);
            GL11.glRotatef(35F, 0F, 1F, 0F);
        } else if (type != ItemRenderType.ENTITY) GL11.glTranslatef(0.5F, 0.5F, 0.5F);
        GL11.glScalef(0.36F, 0.36F, 0.36F);
        GL11.glColor4f(1F, 1F, 1F, 1F);
        Models.bind();
        String tie = "tie_" + new String[] { "wood", "concrete", "steel" }[s.tie];
        for (int i = -1; i <= 1; i++) {
            Models.draw(tie, 0F, -0.1F, i * 0.8F);
        }
        for (int i = -1; i <= 1; i++) {
            Models.draw("rail", -0.7175F, 0.006F, i);
            Models.draw("rail", 0.7175F, 0.006F, i);
        }
        GL11.glPopMatrix();
    }
}
