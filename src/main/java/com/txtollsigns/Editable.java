package com.txtollsigns;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;

/** Click boxes for things drawn outside their block. */
public final class Editable {

    /** A thin box in the block's own space (x across, z toward the front), turned the way the block faces. */
    public static AxisAlignedBB box(TileEntity te, double half, double y0, double y1, double z) {
        int facing = te.getBlockMetadata() & 3;
        double cx = te.xCoord + 0.5D, cz = te.zCoord + 0.5D, t = 0.15D;
        // Front of the model: north, east, south, west.
        if (facing == 0 || facing == 2) {
            double pz = cz + (facing == 2 ? z : -z);
            return AxisAlignedBB.getBoundingBox(cx - half, te.yCoord + y0, pz - t, cx + half, te.yCoord + y1, pz + t);
        }
        double px = cx + (facing == 1 ? z : -z);
        return AxisAlignedBB.getBoundingBox(px - t, te.yCoord + y0, cz - half, px + t, te.yCoord + y1, cz + half);
    }
}
