package com.txtollsigns;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.client.model.AdvancedModelLoader;
import net.minecraftforge.client.model.IModelCustom;

import org.lwjgl.opengl.GL11;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Saving, powering and drawing the wires made with the connector. */
public final class Wire {

    public static void write(NBTTagCompound tag, int[] link) {
        if (link != null) tag.setIntArray("wire", link.clone());
    }

    public static int[] read(NBTTagCompound tag) {
        int[] l = tag.getIntArray("wire");
        // A fourth number marks a wireless link, which has no cable to draw.
        return l.length == 3 || l.length == 4 ? l : null;
    }

    public static TileEntity target(World world, int[] link) {
        return link == null || !world.blockExists(link[0], link[1], link[2]) ? null
            : world.getTileEntity(link[0], link[1], link[2]);
    }

    /** Whether a wired beacon has power: from a box that has beacons on, or from a solar panel. */
    public static boolean powered(World world, int[] link) {
        TileEntity te = target(world, link);
        if (te instanceof TileController) return (te.getBlockMetadata() & BlockController.OFF) == 0;
        return te instanceof TileStructure;
    }

    /** Grows a render box to take in the far end of a wire, so it is not culled with its block. */
    public static AxisAlignedBB reach(AxisAlignedBB box, int[] link) {
        if (link == null || link.length == 4) return box;
        return box.func_111270_a(
            AxisAlignedBB.getBoundingBox(link[0], link[1], link[2], link[0] + 1, link[1] + 1, link[2] + 1));
    }

    @SideOnly(Side.CLIENT)
    private static IModelCustom plug;

    /** A sagging cable with a connector at each end. x, y, z are the renderer's position of the wired block. */
    @SideOnly(Side.CLIENT)
    public static void draw(TileEntity te, int[] link, double x, double y, double z) {
        if (target(te.getWorldObj(), link) == null || link.length == 4) return;
        if (plug == null) plug = AdvancedModelLoader
            .loadModel(new ResourceLocation(TxTollSigns.ID, "models/s_connector.obj"));
        double x0 = x + 0.5D, y0 = y + 0.4D, z0 = z + 0.5D;
        double x1 = x + link[0] - te.xCoord + 0.5D, y1 = y + link[1] - te.yCoord + 0.4D,
            z1 = z + link[2] - te.zCoord + 0.5D;
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glColor4f(0.06F, 0.06F, 0.07F, 1F);
        GL11.glLineWidth(3F);
        Tessellator t = Tessellator.instance;
        t.startDrawing(GL11.GL_LINE_STRIP);
        for (int i = 0; i <= 16; i++) {
            double f = i / 16D;
            t.addVertex(x0 + (x1 - x0) * f, y0 + (y1 - y0) * f - 1.2D * f * (1D - f), z0 + (z1 - z0) * f);
        }
        t.draw();
        GL11.glLineWidth(1F);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glColor4f(1F, 1F, 1F, 1F);
        Minecraft.getMinecraft()
            .getTextureManager()
            .bindTexture(new ResourceLocation(TxTollSigns.ID, "textures/models/structure.png"));
        for (int i = 0; i < 2; i++) {
            GL11.glPushMatrix();
            GL11.glTranslated(i == 0 ? x0 : x1, i == 0 ? y0 : y1, i == 0 ? z0 : z1);
            plug.renderAll();
            GL11.glPopMatrix();
        }
        GL11.glEnable(GL11.GL_LIGHTING);
    }
}
