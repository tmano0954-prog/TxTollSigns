package com.txrail;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentText;
import net.minecraft.world.World;

/** Holds the chosen piece of track: right-click the ground to lay it, the air or crouching to change it. */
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
        TrackSpec s = Laying.plan(world, spec(stack), x, y, z, side, x + hx, z + hz, player.rotationYaw);
        if (s == null) return true;
        for (int[] c : Laying.cells(s)) {
            if (!player.canPlayerEdit(c[0], c[1], c[2], side, stack) || !world.canMineBlock(player, c[0], c[1], c[2])) {
                player.addChatMessage(new ChatComponentText("You cannot build there."));
                return true;
            }
        }
        if (!Laying.lay(world, s)) player.addChatMessage(new ChatComponentText("No room for that piece of track here."));
        return true;
    }
}
