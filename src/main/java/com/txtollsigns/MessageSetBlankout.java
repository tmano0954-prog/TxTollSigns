package com.txtollsigns;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** Client to server: the setup for the blank-out sign the player is holding. */
public class MessageSetBlankout implements IMessage {

    private NBTTagCompound setup = new NBTTagCompound();
    private boolean placed;
    private int x, y, z;

    public MessageSetBlankout() {}

    public MessageSetBlankout(TileBlankout tile, NBTTagCompound setup) {
        if (tile != null) {
            placed = true;
            x = tile.xCoord;
            y = tile.yCoord;
            z = tile.zCoord;
        }
        this.setup = setup;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        placed = buf.readBoolean();
        x = buf.readInt();
        y = buf.readInt();
        z = buf.readInt();
        setup = ByteBufUtils.readTag(buf);
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeBoolean(placed);
        buf.writeInt(x);
        buf.writeInt(y);
        buf.writeInt(z);
        ByteBufUtils.writeTag(buf, setup);
    }

    public static class Handler implements IMessageHandler<MessageSetBlankout, IMessage> {

        @Override
        public IMessage onMessage(MessageSetBlankout message, MessageContext context) {
            EntityPlayerMP player = context.getServerHandler().playerEntity;
            if (message.placed) {
                if (message.setup == null || !player.worldObj.blockExists(message.x, message.y, message.z)
                    || player.getDistanceSq(message.x + 0.5D, message.y + 0.5D, message.z + 0.5D) > 48D * 48D
                    || !player.canPlayerEdit(message.x, message.y, message.z, 1, player.getCurrentEquippedItem()))
                    return null;
                net.minecraft.tileentity.TileEntity te = player.worldObj
                    .getTileEntity(message.x, message.y, message.z);
                if (te instanceof TileBlankout) {
                    ((TileBlankout) te).setup.read(message.setup);
                    te.markDirty();
                    player.worldObj.markBlockForUpdate(message.x, message.y, message.z);
                }
                return null;
            }
            ItemStack held = player.getHeldItem();
            if (held != null && message.setup != null
                && Block.getBlockFromItem(held.getItem()) instanceof BlockBlankout) {
                BlankoutSetup s = new BlankoutSetup();
                s.read(message.setup);
                s.put(held);
            }
            return null;
        }
    }
}
