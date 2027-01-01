package com.txtollsigns;

import com.txdotapi.Wired;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentText;
import net.minecraft.world.World;

/** The TL wire connector: right-click one thing, then the other, to run a wire between them. */
public class ItemConnector extends Item {

    private static final int REACH = 96;

    public ItemConnector() {
        setMaxStackSize(1);
        setUnlocalizedName(TxTollSigns.ID + ".wire_connector");
        setTextureName(TxTollSigns.ID + ":connector");
    }

    /** 0 for things that get wired, 1 for a solar panel, 2 for a control box, -1 for anything else. */
    private static int rank(TileEntity te) {
        if (te instanceof TileController) return 2;
        if (te instanceof TileSignal || te instanceof TileBlankout || te instanceof TileGuide) return 0;
        if (te instanceof TileStructure && te.getBlockType() instanceof BlockStructure) {
            String id = Structures.IDS[((BlockStructure) te.getBlockType()).type];
            if (id.equals("solar_panel")) return 1;
            if (id.equals("flasher")) return 0;
        }
        return -1;
    }

    @Override
    public boolean onItemUseFirst(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hx, float hy, float hz) {
        TileEntity te = world.getTileEntity(x, y, z);
        if (rank(te) < 0) return false;
        if (world.isRemote) return false;
        if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
        NBTTagCompound tag = stack.getTagCompound();
        int[] from = tag.getIntArray("from");
        TileEntity other = from.length == 3 ? Wire.target(world, from) : null;
        if (other == null || other == te) {
            tag.setIntArray("from", new int[] { x, y, z });
            say(player, "Wire started. Now right-click what it plugs into.");
            return true;
        }
        tag.removeTag("from");
        boolean first = rank(other) < rank(te);
        TileEntity wired = first ? other : te, source = first ? te : other;
        if (rank(wired) == rank(source)) say(player, "Wire one of those to a control box or solar panel.");
        else if ((wired instanceof TileSignal || wired instanceof TileBlankout) && !(source instanceof TileController))
            say(player, "Traffic lights and blank-out signs plug into a control box.");
        else if (wired.getDistanceFrom(source.xCoord + 0.5D, source.yCoord + 0.5D, source.zCoord + 0.5D)
            > REACH * REACH) say(player, "Too far apart for one wire.");
        else {
            ((Wired) wired).setLink(new int[] { source.xCoord, source.yCoord, source.zCoord });
            wired.markDirty();
            world.markBlockForUpdate(wired.xCoord, wired.yCoord, wired.zCoord);
            say(player, "Connected.");
        }
        return true;
    }

    /** Crouch + right-click the air forgets a half-made wire. */
    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (player.isSneaking() && stack.hasTagCompound()) stack.getTagCompound()
            .removeTag("from");
        return stack;
    }

    private static void say(EntityPlayer player, String text) {
        player.addChatMessage(new ChatComponentText(text));
    }
}
