package com.txtollsigns;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** Saves a guide sign ("guide") or a cabinet's toll price ("price"). */
public class MessageSetGuide implements IMessage {

    private int x, y, z;
    private NBTTagCompound tag;

    public MessageSetGuide() {}

    public MessageSetGuide(int x, int y, int z, NBTTagCompound tag) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.tag = tag;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(x);
        buf.writeInt(y);
        buf.writeInt(z);
        ByteBufUtils.writeTag(buf, tag);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        x = buf.readInt();
        y = buf.readInt();
        z = buf.readInt();
        tag = ByteBufUtils.readTag(buf);
    }

    public static class Handler implements IMessageHandler<MessageSetGuide, IMessage> {

        @Override
        public IMessage onMessage(MessageSetGuide m, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().playerEntity;
            World world = player.worldObj;
            if (m.tag == null || !world.blockExists(m.x, m.y, m.z)) return null;
            // Gantry signs are clicked from the road below, so the reach is long.
            if (player.getDistanceSq(m.x + 0.5D, m.y + 0.5D, m.z + 0.5D) > 48D * 48D) return null;
            if (!player.canPlayerEdit(m.x, m.y, m.z, 1, player.getCurrentEquippedItem())) return null;
            TileEntity te = world.getTileEntity(m.x, m.y, m.z);
            if (te instanceof TileGuide) ((TileGuide) te).apply(m.tag);
            else if (te instanceof TileController) {
                TileController box = (TileController) te;
                if (m.tag.hasKey("price")) box.setPrice(m.tag.getString("price"));
                if (m.tag.hasKey("timing")) box.setTiming(m.tag.getCompoundTag("timing"));
            }
            return null;
        }
    }
}
