package com.txrail;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** Putting whole pieces of track into the world and taking them out again. */
public final class Laying {

    /** The blocks a piece passes through. */
    public static List<int[]> cells(TrackSpec s) {
        Map<String, int[]> found = new LinkedHashMap<String, int[]>();
        for (TrackPath path : s.paths()) {
            for (double d = 0.05D; d < path.length; d += 0.2D) {
                double[] p = path.at(d);
                int x = (int) Math.floor(p[0]), z = (int) Math.floor(p[1]);
                found.put(x + " " + z, new int[] { x, (int) Math.floor(s.y + 0.01D), z });
            }
        }
        return new ArrayList<int[]>(found.values());
    }

    /** False when something is in the way. */
    public static boolean lay(World world, TrackSpec s) {
        List<int[]> cells = cells(s);
        int[] master = null;
        for (int[] c : cells) {
            if (!world.blockExists(c[0], c[1], c[2])) return false;
            if (world.getBlock(c[0], c[1], c[2]) == TxRail.track) continue;
            if (!world.getBlock(c[0], c[1], c[2])
                .isReplaceable(world, c[0], c[1], c[2])) return false;
            if (master == null) master = c;
        }
        if (master == null) return false;
        s.master = master.clone();
        for (int[] c : cells) {
            if (world.getBlock(c[0], c[1], c[2]) != TxRail.track) world.setBlock(c[0], c[1], c[2], TxRail.track, 0, 3);
            TileEntity te = world.getTileEntity(c[0], c[1], c[2]);
            if (te instanceof TileTrack) {
                ((TileTrack) te).pieces.add(TrackSpec.read(s.write()));
                ((TileTrack) te).sync();
            }
        }
        return true;
    }

    private static boolean same(TrackSpec a, TrackSpec b) {
        return a.type == b.type && a.heading == b.heading && a.master[0] == b.master[0] && a.master[1] == b.master[1]
            && a.master[2] == b.master[2];
    }

    /** Takes a piece out of every block it is in, clearing the blocks left with no track. */
    public static void remove(World world, TrackSpec s) {
        List<int[]> empty = new ArrayList<int[]>();
        for (int[] c : cells(s)) {
            TileEntity te = world.getTileEntity(c[0], c[1], c[2]);
            if (!(te instanceof TileTrack)) continue;
            TileTrack tile = (TileTrack) te;
            for (int i = tile.pieces.size() - 1; i >= 0; i--) {
                if (same(tile.pieces.get(i), s)) tile.pieces.remove(i);
            }
            if (tile.pieces.isEmpty()) empty.add(c);
            else {
                tile.redraw = true;
                tile.sync();
            }
        }
        for (int[] c : empty) {
            if (world.getBlock(c[0], c[1], c[2]) == TxRail.track) world.setBlockToAir(c[0], c[1], c[2]);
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
