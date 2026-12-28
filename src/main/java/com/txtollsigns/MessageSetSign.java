package com.txtollsigns;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

public class MessageSetSign implements IMessage {

    private int x, y, z, align, size, font, color;
    private String style, text;
    private float tx, ty, textSize, stretch;

    public MessageSetSign() {}

    public MessageSetSign(int x, int y, int z, String style, String text, int align, int size, int font, int color,
        float tx, float ty, float textSize, float stretch) {
        this.tx = tx;
        this.ty = ty;
        this.textSize = textSize;
        this.stretch = stretch;
        this.x = x;
        this.y = y;
        this.z = z;
        this.style = style;
        this.text = text;
        this.align = align;
        this.size = size;
        this.font = font;
        this.color = color;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(x);
        buf.writeInt(y);
        buf.writeInt(z);
        buf.writeByte(align);
        buf.writeByte(size);
        buf.writeByte(font);
        buf.writeByte(color);
        ByteBufUtils.writeUTF8String(buf, style);
        ByteBufUtils.writeUTF8String(buf, text);
        buf.writeFloat(tx);
        buf.writeFloat(ty);
        buf.writeFloat(textSize);
        buf.writeFloat(stretch);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        x = buf.readInt();
        y = buf.readInt();
        z = buf.readInt();
        align = buf.readByte();
        size = buf.readByte();
        font = buf.readByte();
        color = buf.readByte();
        style = ByteBufUtils.readUTF8String(buf);
        text = ByteBufUtils.readUTF8String(buf);
        tx = buf.readFloat();
        ty = buf.readFloat();
        textSize = buf.readFloat();
        stretch = buf.readFloat();
    }

    public static class Handler implements IMessageHandler<MessageSetSign, IMessage> {

        @Override
        public IMessage onMessage(MessageSetSign m, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().playerEntity;
            World world = player.worldObj;
            if (!world.blockExists(m.x, m.y, m.z)) return null;
            if (player.getDistanceSq(m.x + 0.5D, m.y + 0.5D, m.z + 0.5D) > 64D) return null;
            if (!player.canPlayerEdit(m.x, m.y, m.z, 1, player.getCurrentEquippedItem())) return null;
            TileEntity te = world.getTileEntity(m.x, m.y, m.z);
            if (te instanceof TileSign) {
                ((TileSign) te).edit(m.style, m.text, m.align, m.size, m.font, m.color);
                ((TileSign) te).adjust(m.tx, m.ty, m.textSize, m.stretch);
            }
            return null;
        }
    }
}
