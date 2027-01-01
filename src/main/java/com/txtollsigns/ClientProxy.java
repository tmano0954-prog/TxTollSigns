package com.txtollsigns;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.common.MinecraftForge;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.FMLCommonHandler;

public class ClientProxy extends CommonProxy {

    @Override
    public void registerRenderers() {
        ClientRegistry.bindTileEntitySpecialRenderer(TileSign.class, new RenderSign());
        ClientRegistry.bindTileEntitySpecialRenderer(TilePole.class, new RenderPole());
        ClientRegistry.bindTileEntitySpecialRenderer(TileStructure.class, new RenderStructure());
        ClientRegistry.bindTileEntitySpecialRenderer(TileGuide.class, new RenderGuide());
        ClientRegistry.bindTileEntitySpecialRenderer(TileController.class, new RenderStructure());
        ClientRegistry.bindTileEntitySpecialRenderer(TileUPost.class, new RenderUPost());
        ClientRegistry.bindTileEntitySpecialRenderer(TileSignal.class, new RenderSignal());
        ClientRegistry.bindTileEntitySpecialRenderer(TileStreet.class, new RenderStreet());
        ClientRegistry.bindTileEntitySpecialRenderer(TileBlankout.class, new RenderBlankout());
        MinecraftForgeClient.registerItemRenderer(TxTollSigns.connector, new RenderConnector());
        SignClickHandler clicks = new SignClickHandler();
        MinecraftForge.EVENT_BUS.register(clicks);
        // Key presses come on the FML bus, for players who put attack or use on a key.
        FMLCommonHandler.instance()
            .bus()
            .register(clicks);
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        if (id == 1) return new GuiSignal(player.getHeldItem());
        if (id == 2) return new GuiStreet(
            player.getHeldItem(),
            ((BlockStreet) Block.getBlockFromItem(
                player.getHeldItem()
                    .getItem())).design);
        if (id == 3) return new GuiBlankout(player.getHeldItem());
        TileEntity te = world.getTileEntity(x, y, z);
        if (te instanceof TileBlankout) return new GuiBlankout((TileBlankout) te);
        if (te instanceof TileSignal) return new GuiSignal((TileSignal) te);
        if (te instanceof TileStreet) return new GuiStreet((TileStreet) te);
        if (te instanceof TileGuide) return new GuiGuide((TileGuide) te);
        if (te instanceof TileController) return new GuiController((TileController) te);
        return te instanceof TileSign ? new GuiSign((TileSign) te) : null;
    }
}
