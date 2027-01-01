package com.txrail;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** Client to server: the choices for the track item in hand. */
public class MessageTrack implements IMessage {

    private NBTTagCompound spec = new NBTTagCompound();

    public MessageTrack() {}

    public MessageTrack(TrackSpec s) {
        spec = s.write();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        ByteBufUtils.writeTag(buf, spec);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        spec = ByteBufUtils.readTag(buf);
    }

    public static class Handler implements IMessageHandler<MessageTrack, IMessage> {

        @Override
        public IMessage onMessage(MessageTrack m, MessageContext context) {
            EntityPlayerMP player = context.getServerHandler().playerEntity;
            ItemStack held = player.getHeldItem();
            if (held != null && held.getItem() instanceof ItemTrack) ItemTrack.put(held, TrackSpec.read(m.spec));
            return null;
        }
    }
}
