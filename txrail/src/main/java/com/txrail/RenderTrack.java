package com.txrail;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;

import org.lwjgl.opengl.GL11;

/**
 * Draws a whole piece of track from its first block, plus the road around sunk track from each block, and keeps the
 * drawing until the track changes.
 */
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
            fill(tile);
            GL11.glEndList();
            tile.redraw = false;
        }
        GL11.glCallList(tile.displayList);
        GL11.glPopMatrix();
    }

    private void piece(TrackSpec s) {
        GL11.glPushMatrix();
        GL11.glTranslated(-s.master[0], -s.master[1], -s.master[2]);
        double gauge = TrackSpec.GAUGES[s.gauge], scale = gauge / 1.435D, base = s.y + s.lift();
        double half = s.crossing > 0 ? s.halfWidth() : s.bedWidth * scale / 2D;
        TrackPath[] paths = s.paths();
        bindTexture(TextureMap.locationBlocksTexture);
        boolean ground = s.bed.equals("ground");
        Block block = s.bed.equals("none") ? null : Block.getBlockFromName(ground ? s.groundBlock : s.bed);
        int meta = ground ? s.groundMeta : s.bedMeta;
        for (int i = 0; i < paths.length; i++) {
            // Overlapping beds sit a hair apart so they do not flicker.
            if (block != null) ribbon(paths[i], s.y, -half, half, s.lift() + 0.12D + i * 0.002D, block.getIcon(1, meta),
                block.getRenderColor(meta));
        }
        Models.bind();
        for (TrackPath path : paths) {
            for (double d = 0.3D; d < path.length; d += 0.6D) {
                place(path, d, base + 0.12D, 0D, "tie_" + new String[] { "wood", "concrete", "steel" }[s.tie],
                    (float) scale, 1F);
            }
            for (double d = 0; d < path.length - 0.01D; d += 0.5D) {
                double run = Math.min(0.5D, path.length - d);
                for (int side = -1; side <= 1; side += 2) {
                    place(path, d + run / 2, base + 0.215D, side * gauge / 2D, "rail", 1F, (float) run + 0.02F);
                }
            }
        }
        if (s.crossing > 0) {
            float[] uv = Atlas.SURFACES[s.crossing - 1];
            Models.bind();
            double g = gauge / 2D;
            for (int i = 0; i < paths.length; i++) {
                double top = base + 0.35D - i * 0.002D;
                // A gap beside each rail for the wheel flanges.
                deck(paths[i], top, -g + 0.1D, g - 0.1D, uv);
                deck(paths[i], top, -g - 0.62D, -g - 0.07D, uv);
                deck(paths[i], top, g + 0.07D, g + 0.62D, uv);
            }
        }
        if (s.type == 9) {
            Models.bind();
            place(paths[0], paths[0].length - 0.3D, base + 0.12D, 0D, "bumper", (float) scale, 1F);
        }
        GL11.glPopMatrix();
    }

    /** Road panels along a path, one texture per metre, with the panel edges dropped to the ties. */
    private static void deck(TrackPath path, double y, double from, double to, float[] uv) {
        Tessellator t = Tessellator.instance;
        for (double d = 0; d < path.length - 0.001D; d += 0.5D) {
            double e = Math.min(path.length, d + 0.5D);
            double[] a = path.at(d), b = path.at(e);
            double v0 = uv[1] + (uv[3] - uv[1]) * (d % 1D), v1 = v0 + (uv[3] - uv[1]) * (e - d);
            t.startDrawingQuads();
            t.setNormal(0F, 1F, 0F);
            vertex(t, a, from, y, uv[0], v0);
            vertex(t, b, from, y, uv[0], v1);
            vertex(t, b, to, y, uv[2], v1);
            vertex(t, a, to, y, uv[2], v0);
            t.draw();
            for (double edge : new double[] { from, to }) {
                t.startDrawingQuads();
                t.setNormal(0F, 1F, 0F);
                vertex(t, a, edge, y, uv[0], v0);
                vertex(t, b, edge, y, uv[0], v1);
                vertex(t, b, edge, y - 0.13D, uv[0] + 0.01F, v1);
                vertex(t, a, edge, y - 0.13D, uv[0] + 0.01F, v0);
                t.draw();
            }
        }
    }

    /** In sunk track, the parts of the replaced block outside the strip keep their full height and look. */
    private void fill(TileTrack tile) {
        if (!tile.flush() || tile.under.length() == 0) return;
        Block block = Block.getBlockFromName(tile.under);
        if (block == null) return;
        int n = 8;
        boolean[][] open = new boolean[n][n];
        for (TrackSpec s : tile.pieces) {
            TrackPath[] paths = s.paths();
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    if (s.covers(paths, tile.xCoord + (i + 0.5D) / n, tile.zCoord + (j + 0.5D) / n)) open[i][j] = true;
                }
            }
        }
        bindTexture(TextureMap.locationBlocksTexture);
        int tint = block.colorMultiplier(tile.getWorldObj(), tile.xCoord, tile.yCoord, tile.zCoord);
        IIcon top = block.getIcon(1, tile.underMeta);
        Tessellator t = Tessellator.instance;
        double low = 0.6D;
        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                if (open[i][j]) continue;
                double x0 = (double) i / n, x1 = (double) (i + 1) / n, z0 = (double) j / n, z1 = (double) (j + 1) / n;
                shade(tint, 1F);
                t.startDrawingQuads();
                t.setNormal(0F, 1F, 0F);
                t.addVertexWithUV(x0, 1D, z0, top.getInterpolatedU(x0 * 16), top.getInterpolatedV(z0 * 16));
                t.addVertexWithUV(x0, 1D, z1, top.getInterpolatedU(x0 * 16), top.getInterpolatedV(z1 * 16));
                t.addVertexWithUV(x1, 1D, z1, top.getInterpolatedU(x1 * 16), top.getInterpolatedV(z1 * 16));
                t.addVertexWithUV(x1, 1D, z0, top.getInterpolatedU(x1 * 16), top.getInterpolatedV(z0 * 16));
                t.draw();
                // Walls where the road meets the open strip.
                if (i > 0 && open[i - 1][j]) wall(block, tile.underMeta, x0, z0, x0, z1, low);
                if (i < n - 1 && open[i + 1][j]) wall(block, tile.underMeta, x1, z1, x1, z0, low);
                if (j > 0 && open[i][j - 1]) wall(block, tile.underMeta, x1, z0, x0, z0, low);
                if (j < n - 1 && open[i][j + 1]) wall(block, tile.underMeta, x0, z1, x1, z1, low);
            }
        }
        GL11.glColor4f(1F, 1F, 1F, 1F);
    }

    private static void shade(int color, float by) {
        GL11.glColor4f((color >> 16 & 255) / 255F * by, (color >> 8 & 255) / 255F * by, (color & 255) / 255F * by, 1F);
    }

    private static void wall(Block block, int meta, double x0, double z0, double x1, double z1, double low) {
        IIcon icon = block.getIcon(2, meta);
        Tessellator t = Tessellator.instance;
        GL11.glColor4f(0.65F, 0.65F, 0.65F, 1F);
        t.startDrawingQuads();
        t.setNormal(0F, 1F, 0F);
        t.addVertexWithUV(x0, 1D, z0, icon.getInterpolatedU(0), icon.getInterpolatedV(0));
        t.addVertexWithUV(x1, 1D, z1, icon.getInterpolatedU(2), icon.getInterpolatedV(0));
        t.addVertexWithUV(x1, low, z1, icon.getInterpolatedU(2), icon.getInterpolatedV(16 * (1 - low)));
        t.addVertexWithUV(x0, low, z0, icon.getInterpolatedU(0), icon.getInterpolatedV(16 * (1 - low)));
        t.draw();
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
