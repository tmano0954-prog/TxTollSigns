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

/** Client to server: the setup for the traffic light the player is holding. */
public class MessageSetSignal implements IMessage {

    private NBTTagCompound setup = new NBTTagCompound();

    public MessageSetSignal() {}

    public MessageSetSignal(NBTTagCompound setup) {
        this.setup = setup;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        setup = ByteBufUtils.readTag(buf);
    }

    @Override
    public void toBytes(ByteBuf buf) {
        ByteBufUtils.writeTag(buf, setup);
    }

    public static class Handler implements IMessageHandler<MessageSetSignal, IMessage> {

        @Override
        public IMessage onMessage(MessageSetSignal message, MessageContext context) {
            EntityPlayerMP player = context.getServerHandler().playerEntity;
            ItemStack held = player.getHeldItem();
            if (held != null && message.setup != null
                && Block.getBlockFromItem(held.getItem()) instanceof BlockSignal) {
                SignalSetup s = new SignalSetup();
                s.read(message.setup);
                s.put(held);
            }
            return null;
        }
    }
}
