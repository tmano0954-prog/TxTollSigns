package com.txtollsigns;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.client.MinecraftForgeClient;
import net.minecraftforge.common.MinecraftForge;

import cpw.mods.fml.client.registry.ClientRegistry;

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
        MinecraftForgeClient.registerItemRenderer(TxTollSigns.connector, new RenderConnector());
        MinecraftForge.EVENT_BUS.register(new SignClickHandler());
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        if (id == 1) return new GuiSignal(player.getHeldItem());
        TileEntity te = world.getTileEntity(x, y, z);
        if (te instanceof TileGuide) return new GuiGuide((TileGuide) te);
        if (te instanceof TileController) return new GuiController((TileController) te);
        return te instanceof TileSign ? new GuiSign((TileSign) te) : null;
    }
}
