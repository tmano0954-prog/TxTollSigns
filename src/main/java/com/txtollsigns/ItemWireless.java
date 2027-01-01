package com.txtollsigns;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentText;
import net.minecraft.world.World;

import com.txdotapi.TrainDetector;
import com.txdotapi.Wired;

/**
 * The wireless connector: right-click a control box (traffic or railroad), then everything it should run. No cables
 * are drawn. Linking a traffic box to a railroad box interconnects them.
 */
public class ItemWireless extends Item {

    private static final int REACH = 128;

    public ItemWireless() {
        setMaxStackSize(1);
        setUnlocalizedName(TxTollSigns.ID + ".wireless_connector");
        setTextureName(TxTollSigns.ID + ":wireless");
    }

    @Override
    public boolean onItemUseFirst(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hx, float hy, float hz) {
        TileEntity te = world.getTileEntity(x, y, z);
        boolean box = te instanceof TileController || te instanceof TrainDetector;
        if (!box && !(te instanceof Wired)) return false;
        if (world.isRemote) return false;
        if (!stack.hasTagCompound()) stack.setTagCompound(new NBTTagCompound());
        int[] from = stack.getTagCompound()
            .getIntArray("from");
        TileEntity source = from.length == 3 ? Wire.target(world, from) : null;

        // A traffic box joins a railroad box, whichever was clicked first.
        if (source != te && source instanceof TrainDetector && te instanceof TileController) {
            interconnect(player, (TileController) te, source);
        } else if (source != te && source instanceof TileController && te instanceof TrainDetector) {
            interconnect(player, (TileController) source, te);
        } else if (box) {
            stack.getTagCompound()
                .setIntArray("from", new int[] { x, y, z });
            say(player, "Box picked. Now right-click what it should run (no wires needed).");
        } else if (!(source instanceof TileController || source instanceof TrainDetector)) {
            say(player, "Right-click a traffic or railroad control box first.");
        } else if (source instanceof TrainDetector && !(te instanceof TileBlankout)) {
            say(player, "A railroad box runs LED signs directly; link traffic lights through a traffic box.");
        } else if (te.getDistanceFrom(source.xCoord + 0.5D, source.yCoord + 0.5D, source.zCoord + 0.5D)
            > REACH * REACH) {
                say(player, "Out of wireless range (128 blocks).");
            } else {
                ((Wired) te).setLink(new int[] { source.xCoord, source.yCoord, source.zCoord, 1 });
                te.markDirty();
                world.markBlockForUpdate(x, y, z);
                say(player, "Connected wirelessly.");
            }
        return true;
    }

    private static void interconnect(EntityPlayer player, TileController traffic, TileEntity rail) {
        traffic.interconnect(new int[] { rail.xCoord, rail.yCoord, rail.zCoord });
        say(player, "Interconnected. On a train: " + TileController.TRAIN_MODES[traffic.railMode]
            + ". Link again to change.");
    }

    private static void say(EntityPlayer player, String text) {
        player.addChatMessage(new ChatComponentText(text));
    }
}
