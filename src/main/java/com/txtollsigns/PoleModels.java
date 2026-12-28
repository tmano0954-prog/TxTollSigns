package com.txtollsigns;

import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.AdvancedModelLoader;
import net.minecraftforge.client.model.IModelCustom;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public final class PoleModels {

    public static final ResourceLocation STEEL = new ResourceLocation(TxTollSigns.ID, "textures/models/pole.png");

    public static final IModelCustom ARM = load("pole_arm");
    public static final IModelCustom ELBOW = load("pole_elbow");
    public static final IModelCustom JOINT = load("pole_joint");
    public static final IModelCustom FLANGE = load("pole_flange");

    private static IModelCustom load(String name) {
        return AdvancedModelLoader.loadModel(new ResourceLocation(TxTollSigns.ID, "models/" + name + ".obj"));
    }

}
