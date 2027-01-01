package com.txrail;

import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.network.IGuiHandler;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;

/**
 * Railroad crossing equipment. Immersive Railroading is not required to build or load this: its trains are noticed
 * by their entity class name, and ordinary minecarts work too.
 */
@Mod(modid = TxRail.ID, name = "TxDOT Railroad Crossings", version = "1.0.0",
    dependencies = "required-after:txdotapi;after:trackapi;after:immersiverailroading")
public class TxRail implements IGuiHandler {

    public static final String ID = "txrail";

    @Mod.Instance(ID)
    public static TxRail instance;

    @SidedProxy(clientSide = "com.txrail.ClientProxy", serverSide = "com.txrail.CommonProxy")
    public static CommonProxy proxy;

    public static SimpleNetworkWrapper network;
    public static Item connector, trackItem;
    public static Block track;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        CreativeTabs tab = new CreativeTabs(ID) {

            @Override
            public Item getTabIconItem() {
                return connector;
            }
        };
        for (int i = 0; i < BlockPart.KINDS.length; i++) {
            Block block = new BlockPart(i);
            GameRegistry.registerBlock(block, BlockPart.KINDS[i]);
            block.setCreativeTab(tab);
        }
        connector = new ItemLink();
        connector.setCreativeTab(tab);
        GameRegistry.registerItem(connector, "connector");
        track = new BlockTrack();
        GameRegistry.registerBlock(track, "track_block");
        trackItem = new ItemTrack();
        trackItem.setCreativeTab(tab);
        GameRegistry.registerItem(trackItem, "track");
        GameRegistry.registerTileEntity(TileTrack.class, ID + ":track");
        Class<?>[] tiles = { TilePole.class, TileBuck.class, TileLights.class, TileGate.class, TileBell.class,
            TileAssembly.class, TileControl.class, TileMarker.class };
        for (Class<?> c : tiles) {
            GameRegistry.registerTileEntity(c.asSubclass(TileEntity.class), ID + ":" + c.getSimpleName());
        }
        network = NetworkRegistry.INSTANCE.newSimpleChannel(ID);
        network.registerMessage(MessageConfig.Handler.class, MessageConfig.class, 0, Side.SERVER);
        network.registerMessage(MessageTrack.Handler.class, MessageTrack.class, 1, Side.SERVER);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        NetworkRegistry.INSTANCE.registerGuiHandler(this, this);
        proxy.registerRenderers();
    }

    @Override
    public Object getServerGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        return null;
    }

    @Override
    public Object getClientGuiElement(int id, EntityPlayer player, World world, int x, int y, int z) {
        return proxy.gui(id, player, world, x, y, z);
    }
}
