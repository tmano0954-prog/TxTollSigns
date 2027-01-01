package com.txrail;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** Client to server: new settings for one block. Only settings are read, never wiring or state. */
public class MessageConfig implements IMessage {

    private int x, y, z;
    private NBTTagCompound settings = new NBTTagCompound();

    public MessageConfig() {}

    public MessageConfig(TileBase tile, NBTTagCompound settings) {
        x = tile.xCoord;
        y = tile.yCoord;
        z = tile.zCoord;
        this.settings = settings;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(x);
        buf.writeInt(y);
        buf.writeInt(z);
        ByteBufUtils.writeTag(buf, settings);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        x = buf.readInt();
        y = buf.readInt();
        z = buf.readInt();
        settings = ByteBufUtils.readTag(buf);
    }

    public static class Handler implements IMessageHandler<MessageConfig, IMessage> {

        @Override
        public IMessage onMessage(MessageConfig m, MessageContext context) {
            EntityPlayerMP player = context.getServerHandler().playerEntity;
            if (m.settings == null || !player.worldObj.blockExists(m.x, m.y, m.z)
                || player.getDistanceSq(m.x + 0.5D, m.y + 0.5D, m.z + 0.5D) > 64D
                || !player.canPlayerEdit(m.x, m.y, m.z, 1, player.getCurrentEquippedItem())) return null;
            TileEntity te = player.worldObj.getTileEntity(m.x, m.y, m.z);
            if (te instanceof TileBase) {
                ((TileBase) te).readSettings(m.settings);
                ((TileBase) te).sync();
            }
            return null;
        }
    }
}
