package com.txrail;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** Working out where a piece of track goes, putting it into the world and taking it out again. */
public final class Laying {

    /** How close a click must be to the end of some track for the new piece to carry on from it. */
    private static final double JOIN = 2.5D;

    /**
     * Where the chosen piece would lie if the top or side of the block at (x, y, z) were clicked at (px, pz) by a
     * player facing `yaw`. Used both to lay it and to preview it. Null when that spot is no use.
     */
    public static TrackSpec plan(World world, TrackSpec chosen, int x, int y, int z, int side, double px, double pz,
        float yaw) {
        TrackSpec s = TrackSpec.read(chosen.write());
        s.diverge = false;
        Block ground = world.getBlock(x, y, z);
        TileEntity te = world.getTileEntity(x, y, z);
        s.groundBlock = Block.blockRegistry.getNameForObject(ground);
        s.groundMeta = world.getBlockMetadata(x, y, z);
        if (joinNearestEnd(world, s, px, y, pz)) return s;
        if (te instanceof TileTrack || side != 1) return null;
        double step = s.snap ? 45D : 5D;
        s.heading = Math.floor(-yaw / step + 0.5D) * step;
        double h = Math.toRadians(s.heading);
        s.x = x + 0.5D - 0.5D * Math.sin(h);
        s.z = z + 0.5D - 0.5D * Math.cos(h);
        // Grass and snow are built over rather than sunk into.
        boolean plant = ground.isReplaceable(world, x, y, z);
        s.y = plant ? s.flush ? y - 1 : y : s.flush ? y : y + 1;
        return s;
    }

    /** Starts the new piece where the closest end of nearby track leaves off, at the same height. */
    private static boolean joinNearestEnd(World world, TrackSpec s, double cx, int cy, double cz) {
        double best = JOIN;
        boolean found = false;
        for (Object o : world.loadedTileEntityList) {
            if (!(o instanceof TileTrack)) continue;
            TileTrack tile = (TileTrack) o;
            if (Math.abs(tile.yCoord - cy) > 1 || Math.abs(tile.xCoord - cx) > 70 || Math.abs(tile.zCoord - cz) > 70)
                continue;
            for (TrackSpec old : tile.pieces) {
                if (old.master[0] != tile.xCoord || old.master[2] != tile.zCoord) continue;
                for (TrackPath path : old.paths()) {
                    for (int end = 0; end < 2; end++) {
                        double[] p = path.at(end == 0 ? 0 : path.length);
                        double d = Math.hypot(p[0] - cx, p[1] - cz);
                        if (d >= best) continue;
                        best = d;
                        found = true;
                        s.x = p[0];
                        s.z = p[1];
                        s.y = old.y;
                        s.flush = old.flush;
                        s.gauge = old.gauge;
                        s.heading = Math.toDegrees(p[2]) + (end == 0 ? 180D : 0D);
                    }
                }
            }
        }
        return found;
    }

    /** The blocks a piece passes through: along the rails, or its whole width when it is sunk into them. */
    public static List<int[]> cells(TrackSpec s) {
        Map<Long, int[]> found = new LinkedHashMap<Long, int[]>();
        double half = s.flush ? s.halfWidth() - 0.02D : 0.12D;
        int y = (int) Math.floor(s.y + 0.01D);
        for (TrackPath path : s.paths()) {
            for (double d = 0.02D; d < path.length; d += 0.08D) {
                double[] p = path.at(d);
                for (int i = -8; i <= 8; i++) {
                    double o = half * i / 8D;
                    int x = (int) Math.floor(p[0] + o * Math.cos(p[2])),
                        z = (int) Math.floor(p[1] - o * Math.sin(p[2]));
                    Long key = Long.valueOf((long) x << 32 | z & 0xFFFFFFFFL);
                    if (!found.containsKey(key)) found.put(key, new int[] { x, y, z });
                }
            }
        }
        return new ArrayList<int[]>(found.values());
    }

    private static boolean free(World world, TrackSpec s, int[] c) {
        if (!world.blockExists(c[0], c[1], c[2])) return false;
        Block block = world.getBlock(c[0], c[1], c[2]);
        if (block == TxRail.track) {
            TileEntity te = world.getTileEntity(c[0], c[1], c[2]);
            // Sunk and raised track cannot share a block.
            return te instanceof TileTrack && ((TileTrack) te).flush() == s.flush;
        }
        if (block.isReplaceable(world, c[0], c[1], c[2])) return true;
        return s.flush && block.renderAsNormalBlock()
            && !block.hasTileEntity(world.getBlockMetadata(c[0], c[1], c[2]))
            && block.getBlockHardness(world, c[0], c[1], c[2]) >= 0F;
    }

    /** Whether there is room for the piece. */
    public static boolean fits(World world, TrackSpec s) {
        boolean fresh = false;
        for (int[] c : cells(s)) {
            if (!free(world, s, c)) return false;
            if (world.getBlock(c[0], c[1], c[2]) != TxRail.track) fresh = true;
        }
        return fresh;
    }

    /** False when something is in the way. */
    public static boolean lay(World world, TrackSpec s) {
        if (!fits(world, s)) return false;
        List<int[]> cells = cells(s);
        for (int[] c : cells) {
            if (world.getBlock(c[0], c[1], c[2]) != TxRail.track) {
                s.master = c.clone();
                break;
            }
        }
        for (int[] c : cells) {
            Block old = world.getBlock(c[0], c[1], c[2]);
            String under = "";
            int meta = 0;
            if (old != TxRail.track) {
                // Only whole blocks come back; plants and snow are cleared away.
                if (s.flush && old != Blocks.air && old.renderAsNormalBlock()) {
                    under = Block.blockRegistry.getNameForObject(old);
                    meta = world.getBlockMetadata(c[0], c[1], c[2]);
                }
                world.setBlock(c[0], c[1], c[2], TxRail.track, 0, 3);
            }
            TileEntity te = world.getTileEntity(c[0], c[1], c[2]);
            if (te instanceof TileTrack) {
                TileTrack tile = (TileTrack) te;
                if (old != TxRail.track) {
                    tile.under = under;
                    tile.underMeta = meta;
                }
                tile.pieces.add(TrackSpec.read(s.write()));
                tile.redraw = true;
                tile.sync();
            }
        }
        return true;
    }

    private static boolean same(TrackSpec a, TrackSpec b) {
        return a.type == b.type && a.heading == b.heading && a.x == b.x && a.z == b.z && a.master[0] == b.master[0]
            && a.master[1] == b.master[1] && a.master[2] == b.master[2];
    }

    /** Takes a piece out of every block it is in, clearing the blocks left with no track. */
    public static void remove(World world, TrackSpec s) {
        List<TileTrack> empty = new ArrayList<TileTrack>();
        for (int[] c : cells(s)) {
            TileEntity te = world.getTileEntity(c[0], c[1], c[2]);
            if (!(te instanceof TileTrack)) continue;
            TileTrack tile = (TileTrack) te;
            for (int i = tile.pieces.size() - 1; i >= 0; i--) {
                if (same(tile.pieces.get(i), s)) tile.pieces.remove(i);
            }
            if (tile.pieces.isEmpty()) empty.add(tile);
            else {
                tile.redraw = true;
                tile.sync();
            }
        }
        for (TileTrack tile : empty) {
            if (world.getBlock(tile.xCoord, tile.yCoord, tile.zCoord) != TxRail.track) continue;
            Block under = tile.under.length() == 0 ? null : Block.getBlockFromName(tile.under);
            if (under == null) world.setBlockToAir(tile.xCoord, tile.yCoord, tile.zCoord);
            else world.setBlock(tile.xCoord, tile.yCoord, tile.zCoord, under, tile.underMeta, 3);
        }
    }

    /** Moves every switch piece in this block to its other route. */
    public static boolean toggle(World world, TileTrack tile) {
        boolean any = false;
        for (TrackSpec s : new ArrayList<TrackSpec>(tile.pieces)) {
            if (s.type < 5 || s.type > 7) continue;
            boolean to = !s.diverge;
            for (int[] c : cells(s)) {
                TileEntity te = world.getTileEntity(c[0], c[1], c[2]);
                if (!(te instanceof TileTrack)) continue;
                for (TrackSpec other : ((TileTrack) te).pieces) {
                    if (same(other, s)) other.diverge = to;
                }
                ((TileTrack) te).sync();
            }
            any = true;
        }
        return any;
    }
}
