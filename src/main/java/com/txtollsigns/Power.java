package com.txtollsigns;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

/** How beacons and toll prices find the equipment near them. */
public final class Power {

    /** A cabinet switched off within 16 blocks turns beacons off. */
    public static boolean switchedOff(World world, int x, int y, int z) {
        for (Object o : world.loadedTileEntityList) {
            if (o instanceof TileController && near((TileEntity) o, x, y, z, 16)
                && (((TileEntity) o).getBlockMetadata() & BlockController.OFF) != 0) return true;
        }
        return false;
    }

    /** A free-standing beacon needs a solar panel or electric box within 8 blocks. */
    public static boolean hasSource(World world, int x, int y, int z) {
        for (Object o : world.loadedTileEntityList) {
            if (!(o instanceof TileStructure) || !near((TileEntity) o, x, y, z, 8)) continue;
            TileEntity te = (TileEntity) o;
            if (te.getBlockType() instanceof BlockStructure) {
                String id = Structures.IDS[((BlockStructure) te.getBlockType()).type];
                if (id.equals("solar_panel") || id.equals("electric_box")) return true;
            }
        }
        return false;
    }

    /** The toll price set on the nearest cabinet within 32 blocks. */
    public static String toll(World world, int x, int y, int z) {
        String price = "$0.00";
        double best = 32D * 32D;
        for (Object o : world.loadedTileEntityList) {
            if (!(o instanceof TileController)) continue;
            TileController c = (TileController) o;
            double d = c.getDistanceFrom(x + 0.5D, y + 0.5D, z + 0.5D);
            if (d <= best) {
                best = d;
                price = c.price;
            }
        }
        return price;
    }

    private static boolean near(TileEntity te, int x, int y, int z, int range) {
        return Math.abs(te.xCoord - x) <= range && Math.abs(te.yCoord - y) <= range
            && Math.abs(te.zCoord - z) <= range;
    }
}
