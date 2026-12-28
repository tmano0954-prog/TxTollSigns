package com.txtollsigns;


import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;

import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;

@Mod(modid = TxTollSigns.ID, name = "Texas toll route signs (NTTA, TXToll, HCTRA)", version = "1.0.0")
public class TxTollSigns {

    public static final String ID = "txtollsigns";

    @Mod.Instance(ID)
    public static TxTollSigns instance;

    @SidedProxy(clientSide = "com.txtollsigns.ClientProxy", serverSide = "com.txtollsigns.CommonProxy")
    public static CommonProxy proxy;

    public static SimpleNetworkWrapper network;
    public static Item connector;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        CreativeTabs firstTab = null;
        for (String group : Styles.GROUPS) {
            BlockSign block = new BlockSign(group);
            GameRegistry.registerBlock(block, ItemSign.class, "sign_" + group);
            CreativeTabs tab = tab(group, Item.getItemFromBlock(block));
            block.setCreativeTab(tab);
            if (firstTab == null) firstTab = tab;
        }
        Block post = new BlockPost();
        post.setCreativeTab(firstTab);
        GameRegistry.registerBlock(post, "post");
        Block upost = new BlockUPost();
        upost.setCreativeTab(firstTab);
        GameRegistry.registerBlock(upost, "upost");
        GameRegistry.registerTileEntity(TileUPost.class, ID + ":upost");
        GameRegistry.registerTileEntity(TileSign.class, ID + ":sign");
        GameRegistry.registerTileEntity(TilePole.class, ID + ":pole");

        GameRegistry.registerTileEntity(TileStructure.class, ID + ":structure");
        CreativeTabs structureTab = null, westparkTab = null;
        for (int i = 0; i < Structures.IDS.length; i++) {
            Block part = Structures.IDS[i].equals("controller") ? new BlockController(i) : new BlockStructure(i);
            GameRegistry.registerBlock(part, "s_" + Structures.IDS[i]);
            if (structureTab == null) structureTab = tab("structures", Item.getItemFromBlock(part));
            if (Structures.IDS[i].equals("star_pylon") || Structures.IDS[i].equals("fence_truss")
                || Structures.IDS[i].equals("toll_lane")) {
                if (westparkTab == null) westparkTab = tab("westpark", Item.getItemFromBlock(part));
                part.setCreativeTab(westparkTab);
            } else part.setCreativeTab(structureTab);
        }
        Block signal = new BlockSignal();
        GameRegistry.registerBlock(signal, "signal");
        signal.setCreativeTab(structureTab);
        GameRegistry.registerTileEntity(TileSignal.class, ID + ":signal");
        connector = new ItemConnector();
        connector.setCreativeTab(structureTab);
        GameRegistry.registerItem(connector, "wire_connector");

        for (boolean rigid : new boolean[] { true, false }) {
            Block guide = new BlockGuide(rigid);
            GameRegistry.registerBlock(guide, rigid ? "guide_rigid" : "guide_flat");
            guide.setCreativeTab(structureTab);
        }
        GameRegistry.registerTileEntity(TileGuide.class, ID + ":guide");
        GameRegistry.registerTileEntity(TileController.class, ID + ":controller");

        network = NetworkRegistry.INSTANCE.newSimpleChannel(ID);
        network.registerMessage(MessageSetSign.Handler.class, MessageSetSign.class, 0, Side.SERVER);
        network.registerMessage(MessageSetGuide.Handler.class, MessageSetGuide.class, 1, Side.SERVER);
        network.registerMessage(MessageSetSignal.Handler.class, MessageSetSignal.class, 2, Side.SERVER);
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        NetworkRegistry.INSTANCE.registerGuiHandler(this, proxy);
        proxy.registerRenderers();
    }

    private static CreativeTabs tab(String group, final Item icon) {
        return new CreativeTabs(ID + "." + group) {

            @Override
            public Item getTabIconItem() {
                return icon;
            }
        };
    }
}
