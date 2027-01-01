package com.txrail;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;

import org.lwjgl.opengl.GL11;

/** Draws a whole piece of track from its first block, and keeps the drawing until the track changes. */
public class RenderTrack extends TileEntitySpecialRenderer {

    @Override
    public void renderTileEntityAt(TileEntity te, double x, double y, double z, float partial) {
        TileTrack tile = (TileTrack) te;
        GL11.glPushMatrix();
        GL11.glTranslated(x, y, z);
        GL11.glColor4f(1F, 1F, 1F, 1F);
        if (tile.redraw || tile.displayList < 0) {
            if (tile.displayList < 0) tile.displayList = GL11.glGenLists(1);
            // Load both textures before recording.
            Models.bind();
            bindTexture(TextureMap.locationBlocksTexture);
            GL11.glNewList(tile.displayList, GL11.GL_COMPILE);
            for (TrackSpec s : tile.pieces) {
                if (s.master[0] == tile.xCoord && s.master[1] == tile.yCoord && s.master[2] == tile.zCoord) piece(s);
            }
            GL11.glEndList();
            tile.redraw = false;
        }
        GL11.glCallList(tile.displayList);
        GL11.glPopMatrix();
    }

    private void piece(TrackSpec s) {
        GL11.glPushMatrix();
        GL11.glTranslated(-s.master[0], -s.master[1], -s.master[2]);
        double gauge = TrackSpec.GAUGES[s.gauge], scale = gauge / 1.435D, half = s.bedWidth * scale / 2D;
        TrackPath[] paths = s.paths();
        bindTexture(TextureMap.locationBlocksTexture);
        String bed = TrackSpec.BEDS[s.bed];
        Block block = Block.getBlockFromName(bed.equals("ground below") ? s.groundBlock : bed);
        for (int i = 0; i < paths.length; i++) {
            // Overlapping beds sit a hair apart so they do not flicker.
            if (block != null && !bed.equals("none")) ribbon(paths[i], s.y, -half, half, 0.12D + i * 0.002D,
                block.getIcon(1, bed.equals("ground below") ? s.groundMeta : 0),
                block.getRenderColor(bed.equals("ground below") ? s.groundMeta : 0));
        }
        Models.bind();
        for (TrackPath path : paths) {
            for (double d = 0.3D; d < path.length; d += 0.6D) {
                place(path, d, s.y + 0.12D, 0D, "tie_" + new String[] { "wood", "concrete", "steel" }[s.tie],
                    (float) scale, 1F);
            }
            for (double d = 0; d < path.length - 0.01D; d += 0.5D) {
                double run = Math.min(0.5D, path.length - d);
                for (int side = -1; side <= 1; side += 2) {
                    place(path, d + run / 2, s.y + 0.235D, side * gauge / 2D, "rail", 1F, (float) run + 0.02F);
                }
            }
        }
        if (s.crossing > 0) {
            bindTexture(TextureMap.locationBlocksTexture);
            Block top = Block.getBlockFromName(new String[] { "wool", "double_stone_slab", "planks" }[s.crossing - 1]);
            int color = s.crossing == 1 ? 0x505050 : 0xFFFFFF;
            for (TrackPath path : paths) {
                double g = gauge / 2D;
                ribbon(path, s.y, -g + 0.08D, g - 0.08D, 0.35D, top.getIcon(1, 0), color);
                ribbon(path, s.y, -g - 0.6D, -g - 0.06D, 0.35D, top.getIcon(1, 0), color);
                ribbon(path, s.y, g + 0.06D, g + 0.6D, 0.35D, top.getIcon(1, 0), color);
            }
        }
        if (s.type == 9) {
            Models.bind();
            place(paths[0], paths[0].length - 0.3D, s.y + 0.12D, 0D, "bumper", (float) scale, 1F);
        }
        GL11.glPopMatrix();
    }

    private static void place(TrackPath path, double d, double y, double side, String model, float wide, float deep) {
        double[] p = path.at(d);
        GL11.glPushMatrix();
        GL11.glTranslated(p[0] + side * Math.cos(p[2]), y, p[1] - side * Math.sin(p[2]));
        GL11.glRotated(Math.toDegrees(p[2]), 0, 1, 0);
        GL11.glScalef(wide, 1F, deep);
        Models.draw(model);
        GL11.glPopMatrix();
    }

    /** A strip along a path between two sideways offsets, textured with a block, with its edges dropped. */
    private static void ribbon(TrackPath path, double base, double from, double to, double height, IIcon icon,
        int color) {
        Tessellator t = Tessellator.instance;
        GL11.glColor4f((color >> 16 & 255) / 255F, (color >> 8 & 255) / 255F, (color & 255) / 255F, 1F);
        double y = base + height;
        for (double d = 0; d < path.length - 0.001D; d += 0.5D) {
            double e = Math.min(path.length, d + 0.5D);
            double[] a = path.at(d), b = path.at(e);
            double v0 = (d % 1D) * 16D, v1 = v0 + (e - d) * 16D;
            for (double o = from; o < to - 0.001D; o += 1D) {
                double w = Math.min(1D, to - o);
                t.startDrawingQuads();
                t.setNormal(0F, 1F, 0F);
                vertex(t, a, o, y, icon.getInterpolatedU(0), icon.getInterpolatedV(v0));
                vertex(t, b, o, y, icon.getInterpolatedU(0), icon.getInterpolatedV(v1));
                vertex(t, b, o + w, y, icon.getInterpolatedU(w * 16D), icon.getInterpolatedV(v1));
                vertex(t, a, o + w, y, icon.getInterpolatedU(w * 16D), icon.getInterpolatedV(v0));
                t.draw();
            }
            for (double edge : new double[] { from, to }) {
                t.startDrawingQuads();
                t.setNormal(0F, 1F, 0F);
                vertex(t, a, edge, y, icon.getInterpolatedU(0), icon.getInterpolatedV(0));
                vertex(t, b, edge, y, icon.getInterpolatedU(8), icon.getInterpolatedV(0));
                vertex(t, b, edge, base, icon.getInterpolatedU(8), icon.getInterpolatedV(2));
                vertex(t, a, edge, base, icon.getInterpolatedU(0), icon.getInterpolatedV(2));
                t.draw();
            }
        }
        GL11.glColor4f(1F, 1F, 1F, 1F);
    }

    private static void vertex(Tessellator t, double[] p, double side, double y, double u, double v) {
        t.addVertexWithUV(p[0] + side * Math.cos(p[2]), y, p[1] - side * Math.sin(p[2]), u, v);
    }
}
