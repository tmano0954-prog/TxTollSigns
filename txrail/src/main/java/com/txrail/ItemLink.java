package com.txrail;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentText;
import net.minecraft.world.World;

/** Right-click a control box, then each mast it should run. */
public class ItemLink extends Item {

    public ItemLink() {
        setMaxStackSize(1);
        setUnlocalizedName(TxRail.ID + ".connector");
        setTextureName(TxRail.ID + ":connector");
    }

    @Override
    public boolean onItemUseFirst(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hx, float hy, float hz) {
        TileEntity te = world.getTileEntity(x, y, z);
        if (!(te instanceof TileControl || te instanceof TileCrossing) || world.isRemote) return false;
        if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
        if (te instanceof TileControl) {
            stack.getTagCompound()
                .setIntArray("box", new int[] { x, y, z });
            say(player, "Control box picked. Now right-click its signals.");
            return true;
        }
        int[] box = stack.getTagCompound()
            .getIntArray("box");
        if (box.length != 3) say(player, "Right-click the control box first.");
        else {
            ((TileCrossing) te).link = box.clone();
            ((TileCrossing) te).sync();
            say(player, "Signal connected.");
        }
        return true;
    }

    private static void say(EntityPlayer player, String text) {
        player.addChatMessage(new ChatComponentText(text));
    }
}
