package com.txtollsigns;

import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.model.AdvancedModelLoader;
import net.minecraftforge.client.model.IModelCustom;

import org.lwjgl.opengl.GL11;

/** Shows the connector as its 3D model when held; the inventory keeps the flat icon. */
public class RenderConnector implements IItemRenderer {

    private final IModelCustom model = AdvancedModelLoader
        .loadModel(new ResourceLocation(TxTollSigns.ID, "models/s_connector.obj"));

    @Override
    public boolean handleRenderType(ItemStack item, ItemRenderType type) {
        return type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON;
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
        return false;
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(new ResourceLocation(TxTollSigns.ID, "textures/models/structure.png"));
        GL11.glPushMatrix();
        GL11.glTranslatef(0.6F, 0.5F, 0.5F);
        GL11.glScalef(2.2F, 2.2F, 2.2F);
        model.renderAll();
        GL11.glPopMatrix();
    }
}
