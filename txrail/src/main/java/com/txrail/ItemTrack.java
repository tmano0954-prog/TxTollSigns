package com.txrail;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentText;
import net.minecraft.world.World;

/** Holds the chosen piece of track: right-click the ground to lay it, crouch + right-click to change it. */
public class ItemTrack extends Item {

    public ItemTrack() {
        setMaxStackSize(1);
        setUnlocalizedName(TxRail.ID + ".track");
        setTextureName(TxRail.ID + ":track");
    }

    public static TrackSpec spec(ItemStack stack) {
        return TrackSpec.read(
            stack.hasTagCompound() ? stack.getTagCompound()
                .getCompoundTag("track") : null);
    }

    public static void put(ItemStack stack, TrackSpec spec) {
        if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
        stack.getTagCompound()
            .setTag("track", spec.write());
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (world.isRemote) player.openGui(TxRail.instance, 1, world, 0, 0, 0);
        return stack;
    }

    @Override
    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hx, float hy, float hz) {
        if (world.isRemote) return true;
        TrackSpec s = spec(stack);
        TileEntity te = world.getTileEntity(x, y, z);
        if (te instanceof TileTrack) {
            if (!joinNearestEnd((TileTrack) te, s, x + hx, z + hz)) return true;
        } else {
            if (side != 1) return true;
            double step = s.snap ? 45D : 5D;
            s.heading = Math.floor(-player.rotationYaw / step + 0.5D) * step;
            double h = Math.toRadians(s.heading);
            s.x = x + 0.5D - 0.5D * Math.sin(h);
            s.z = z + 0.5D - 0.5D * Math.cos(h);
            s.y = y + 1;
            Block ground = world.getBlock(x, y, z);
            s.groundBlock = Block.blockRegistry.getNameForObject(ground);
            s.groundMeta = world.getBlockMetadata(x, y, z);
        }
        if (!player.canPlayerEdit(x, y + 1, z, side, stack) || !Laying.lay(world, s))
            player.addChatMessage(new ChatComponentText("No room for that piece of track here."));
        return true;
    }

    /** Starts the new piece where the closest end of the clicked track leaves off. */
    private static boolean joinNearestEnd(TileTrack tile, TrackSpec s, double cx, double cz) {
        double best = Double.MAX_VALUE;
        for (TrackSpec old : tile.pieces) {
            for (TrackPath path : old.paths()) {
                for (int end = 0; end < 2; end++) {
                    double[] p = path.at(end == 0 ? 0 : path.length);
                    double d = Math.hypot(p[0] - cx, p[1] - cz);
                    if (d >= best) continue;
                    best = d;
                    s.x = p[0];
                    s.z = p[1];
                    s.y = old.y;
                    s.heading = Math.toDegrees(p[2]) + (end == 0 ? 180D : 0D);
                    s.gauge = old.gauge;
                    s.groundBlock = old.groundBlock;
                    s.groundMeta = old.groundMeta;
                }
            }
        }
        return best < Double.MAX_VALUE;
    }
}
