package com.txtollsigns;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import cpw.mods.fml.common.network.ByteBufUtils;
import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;

/** Client to server: the words for a placed street sign, or for the one in hand. */
public class MessageSetStreet implements IMessage {

    private boolean placed;
    private int x, y, z;
    private NBTTagCompound setup = new NBTTagCompound();

    public MessageSetStreet() {}

    public MessageSetStreet(TileStreet tile, NBTTagCompound setup) {
        if (tile != null) {
            placed = true;
            x = tile.xCoord;
            y = tile.yCoord;
            z = tile.zCoord;
        }
        this.setup = setup;
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeBoolean(placed);
        buf.writeInt(x);
        buf.writeInt(y);
        buf.writeInt(z);
        ByteBufUtils.writeTag(buf, setup);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        placed = buf.readBoolean();
        x = buf.readInt();
        y = buf.readInt();
        z = buf.readInt();
        setup = ByteBufUtils.readTag(buf);
    }

    public static class Handler implements IMessageHandler<MessageSetStreet, IMessage> {

        @Override
        public IMessage onMessage(MessageSetStreet m, MessageContext context) {
            EntityPlayerMP player = context.getServerHandler().playerEntity;
            if (m.setup == null) return null;
            StreetSetup s = new StreetSetup();
            s.read(m.setup);
            if (!m.placed) {
                ItemStack held = player.getHeldItem();
                if (held != null && Block.getBlockFromItem(held.getItem()) instanceof BlockStreet) s.put(held);
                return null;
            }
            World world = player.worldObj;
            if (!world.blockExists(m.x, m.y, m.z) || player.getDistanceSq(m.x + 0.5D, m.y + 0.5D, m.z + 0.5D) > 48D * 48D
                || !player.canPlayerEdit(m.x, m.y, m.z, 1, player.getCurrentEquippedItem())) return null;
            TileEntity te = world.getTileEntity(m.x, m.y, m.z);
            if (te instanceof TileStreet) {
                ((TileStreet) te).setup.read(s.write());
                te.markDirty();
                world.markBlockForUpdate(m.x, m.y, m.z);
            }
            return null;
        }
    }
}
