package com.txrail;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.item.Item;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

public class ClientProxy extends CommonProxy {

    @Override
    public void registerRenderers() {
        RenderDevice parts = new RenderDevice();
        Class<?>[] tiles = { TilePole.class, TileBuck.class, TileLights.class, TileGate.class, TileBell.class,
            TileAssembly.class, TileControl.class, TileMarker.class };
        for (Class<?> c : tiles) {
            ClientRegistry.bindTileEntitySpecialRenderer(c.asSubclass(TileEntity.class), parts);
        }
        for (int i = 0; i < BlockPart.KINDS.length; i++) {
            Block block = Block.getBlockFromName(TxRail.ID + ":" + BlockPart.KINDS[i]);
            MinecraftForgeClient.registerItemRenderer(Item.getItemFromBlock(block), parts);
        }
        MinecraftForgeClient.registerItemRenderer(TxRail.trackItem, new RenderTrackItem());
        ClientRegistry.bindTileEntitySpecialRenderer(TileTrack.class, new RenderTrack());
        MinecraftForge.EVENT_BUS.register(new TrackGhost());
        MinecraftForge.EVENT_BUS.register(this);
    }

    /** Crouch + right-click opens menus even with something in hand. */
    @SubscribeEvent
    public void onInteract(PlayerInteractEvent event) {
        if (event.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK || !event.world.isRemote
            || !event.entityPlayer.isSneaking()) return;
        ItemStack held = event.entityPlayer.getHeldItem();
        if (held != null && held.getItem() instanceof ItemTrack) {
            event.entityPlayer.openGui(TxRail.instance, 1, event.world, 0, 0, 0);
        } else if (event.world.getTileEntity(event.x, event.y, event.z) instanceof TileBase) {
            event.entityPlayer.openGui(TxRail.instance, 0, event.world, event.x, event.y, event.z);
        } else return;
        event.setCanceled(true);
    }

    @Override
    public void deleteList(int list) {
        GLAllocation.deleteDisplayLists(list);
    }

    @Override
    public Object gui(int id, EntityPlayer player, World world, int x, int y, int z) {
        if (id == 1) return new GuiTrack(ItemTrack.spec(player.getHeldItem()));
        TileEntity te = world.getTileEntity(x, y, z);
        return te instanceof TileBase ? new GuiConfig((TileBase) te) : null;
    }
}
