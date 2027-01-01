package com.txrail;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.AdvancedModelLoader;
import net.minecraftforge.client.model.IModelCustom;

import org.lwjgl.opengl.GL11;

/** The OBJ models; all of them are colored from one palette texture. */
public final class Models {

    public static final ResourceLocation PARTS = new ResourceLocation(TxRail.ID, "textures/parts.png");
    private static final Map<String, IModelCustom> LOADED = new HashMap<String, IModelCustom>();

    public static void bind() {
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(PARTS);
    }

    /** Draws a model where the origin is now. The palette must be bound. */
    public static void draw(String name) {
        IModelCustom model = LOADED.get(name);
        if (model == null) {
            model = AdvancedModelLoader.loadModel(new ResourceLocation(TxRail.ID, "models/" + name + ".obj"));
            LOADED.put(name, model);
        }
        model.renderAll();
    }

    public static void draw(String name, float x, float y, float z) {
        GL11.glPushMatrix();
        GL11.glTranslatef(x, y, z);
        draw(name);
        GL11.glPopMatrix();
    }
}
