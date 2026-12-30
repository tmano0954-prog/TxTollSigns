package com.txtollsigns;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

/**
 * The one-piece mast arm: the clamp and curve are this block, and placing it also lays the straight arm that lights
 * and street names hang from.
 */
public class BlockCurvedArm extends BlockStructure {

    private static final int STRAIGHT = 5;
    /** Where the model's +x points for each facing. */
    private static final int[][] ALONG = { { -1, 0 }, { 0, -1 }, { 1, 0 }, { 0, 1 } };

    /** The straight arm laid behind the curve; set once it is registered. */
    public Block straight;

    public BlockCurvedArm(int type) {
        super(type);
    }

    public static boolean isArm(Block block) {
        if (!(block instanceof BlockStructure)) return false;
        String id = Structures.IDS[((BlockStructure) block).type];
        return id.contains("_arm");
    }

    private static boolean isPole(Block block) {
        if (!(block instanceof BlockStructure)) return false;
        String id = Structures.IDS[((BlockStructure) block).type];
        return id.contains("pole") && !id.equals("pole_light");
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase entity, ItemStack stack) {
        int facing = MathHelper.floor_double(entity.rotationYaw * 4.0F / 360.0F + 0.5D) & 3;
        // Point away from a pole beside it, whichever way the player happens to face.
        for (int i = 0; i < 4; i++) {
            int f = (facing + i) & 3;
            if (isPole(world.getBlock(x - ALONG[f][0], y, z - ALONG[f][1]))) {
                facing = f;
                break;
            }
        }
        world.setBlockMetadataWithNotify(x, y, z, facing, 2);
        if (world.isRemote || straight == null) return;
        for (int k = 2; k < 2 + STRAIGHT; k++) {
            int ax = x + ALONG[facing][0] * k, az = z + ALONG[facing][1] * k;
            if (!world.isAirBlock(ax, y + 1, az)) break;
            world.setBlock(ax, y + 1, az, straight, facing, 3);
        }
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        int facing = meta & 3;
        for (int k = 2; k < 2 + STRAIGHT; k++) {
            int ax = x + ALONG[facing][0] * k, az = z + ALONG[facing][1] * k;
            if (world.getBlock(ax, y + 1, az) != straight || world.getBlockMetadata(ax, y + 1, az) != facing) break;
            world.setBlockToAir(ax, y + 1, az);
        }
        super.breakBlock(world, x, y, z, block, meta);
    }
}
