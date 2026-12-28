package com.txtollsigns;

import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.AdvancedModelLoader;
import net.minecraftforge.client.model.IModelCustom;

import org.lwjgl.opengl.GL11;

public class RenderStructure extends TileEntitySpecialRenderer {

    private static final ResourceLocation ATLAS = new ResourceLocation(
        TxTollSigns.ID,
        "textures/models/structure.png");

    private final IModelCustom[] models = new IModelCustom[Structures.IDS.length];
    private final IModelCustom[] alternates = new IModelCustom[Structures.IDS.length];

    private final IModelCustom lens = load("flasher_lens");
    private final IModelCustom lensOff = load("flasher_lens_off");

    public RenderStructure() {
        for (int i = 0; i < models.length; i++) {
            models[i] = load(Structures.IDS[i]);
            alternates[i] = Structures.ALTERNATES[i] ? load(Structures.IDS[i] + "_alt") : models[i];
        }
    }

    private final IModelCustom[] wall = { load("wall_panel"), load("wall_panel_b"), load("wall_panel_c"),
        load("wall_panel_d") };

    /** Panels are two blocks wide, and every other column of them sits half a block higher. */
    private IModelCustom wallPiece(TileEntity te) {
        int facing = te.getBlockMetadata() & 3;
        // Position along the wall, counted from the viewer's left to right.
        int along = facing == 0 ? -te.xCoord : facing == 1 ? -te.zCoord : facing == 2 ? te.xCoord : te.zCoord;
        return wall[(along & 1) + 2 * ((along >> 1) & 1)];
    }

    private static IModelCustom load(String name) {
        return AdvancedModelLoader.loadModel(new ResourceLocation(TxTollSigns.ID, "models/s_" + name + ".obj"));
    }

    @Override
    public void renderTileEntityAt(TileEntity te, double x, double y, double z, float partial) {
        if (!(te.getBlockType() instanceof BlockStructure)) return;
        int type = ((BlockStructure) te.getBlockType()).type;
        // Braces zigzag: every other block up or along uses the mirrored model.
        boolean alternate = ((te.xCoord + te.yCoord + te.zCoord) & 1) != 0;
        float[] yaw = { 180F, 90F, 0F, -90F };

        Wire.draw(te, ((TileStructure) te).getLink(), x, y, z);
        bindTexture(ATLAS);
        GL11.glPushMatrix();
        GL11.glTranslated(x + 0.5D, y, z + 0.5D);
        GL11.glRotatef(yaw[te.getBlockMetadata() & 3], 0F, 1F, 0F);
        // Shading is baked into the texture.
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glColor4f(1F, 1F, 1F, 1F);
        IModelCustom model = alternate ? alternates[type] : models[type];
        if (Structures.IDS[type].equals("wall_panel")) model = wallPiece(te);
        model.renderAll();
        if (Structures.IDS[type].equals("flasher")) {
            TileStructure tile = (TileStructure) te;
            long time = te.getWorldObj()
                .getTotalWorldTime();
            if (time - tile.powerChecked >= 20 || time < tile.powerChecked) {
                tile.powerChecked = time;
                // A wire decides; without one a panel or electric box nearby is enough.
                tile.powered = tile.getLink() != null ? Wire.powered(te.getWorldObj(), tile.getLink())
                    : Power.hasSource(te.getWorldObj(), te.xCoord, te.yCoord, te.zCoord)
                        && !Power.switchedOff(te.getWorldObj(), te.xCoord, te.yCoord, te.zCoord);
            }
            RenderGuide.lamp(tile.powered && ((time / 10) & 1) == 0, lens, lensOff);
        }
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glPopMatrix();
    }
}
