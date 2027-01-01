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

@Mod(modid = TxTollSigns.ID, name = "Texas toll route signs (NTTA, TXToll, HCTRA)", version = "1.0.0",
    dependencies = "required-after:txdotapi")
public class TxTollSigns {

    public static final String ID = "txtollsigns";

    @Mod.Instance(ID)
    public static TxTollSigns instance;

    @SidedProxy(clientSide = "com.txtollsigns.ClientProxy", serverSide = "com.txtollsigns.CommonProxy")
    public static CommonProxy proxy;

    public static SimpleNetworkWrapper network;
    public static Item connector;

    private static final java.util.List<String> SIGNAL_PARTS = java.util.Arrays.asList(
        "curved_arm", "deco_curved_arm", "signal_arm", "deco_arm", "signal_pole", "signal_pole_base",
        "deco_pole_base", "deco_pole", "deco_pole_band", "deco_lantern", "thin_pole_base", "thin_pole",
        "ped_signal", "ped_button", "pole_light", "controller");
    private static final java.util.List<String> RETIRED = java.util.Arrays
        .asList("signal_arm_joint", "signal_arm_rise", "deco_arm_joint", "deco_arm_rise");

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
        Block signal = new BlockSignal();
        GameRegistry.registerBlock(signal, "signal");
        CreativeTabs signalTab = tab("signals", Item.getItemFromBlock(signal));
        signal.setCreativeTab(signalTab);
        GameRegistry.registerTileEntity(TileSignal.class, ID + ":signal");

        Block blankout = new BlockBlankout();
        GameRegistry.registerBlock(blankout, "blankout");
        blankout.setCreativeTab(signalTab);
        GameRegistry.registerTileEntity(TileBlankout.class, ID + ":blankout");

        CreativeTabs structureTab = null, westparkTab = null, tomballTab = null;
        java.util.Map<String, Block> parts = new java.util.HashMap<String, Block>();
        for (int i = 0; i < Structures.IDS.length; i++) {
            String id = Structures.IDS[i];
            Block part = id.equals("controller") ? new BlockController(i)
                : id.endsWith("curved_arm") ? new BlockCurvedArm(i) : new BlockStructure(i);
            GameRegistry.registerBlock(part, "s_" + id);
            parts.put(id, part);
            if (id.startsWith("tomball_")) {
                if (tomballTab == null) tomballTab = tab("tomball", Item.getItemFromBlock(part));
                part.setCreativeTab(tomballTab);
            } else if (id.equals("star_pylon") || id.equals("fence_truss") || id.equals("toll_lane")) {
                if (westparkTab == null) westparkTab = tab("westpark", Item.getItemFromBlock(part));
                part.setCreativeTab(westparkTab);
            } else if (SIGNAL_PARTS.contains(id)) part.setCreativeTab(signalTab);
            // Replaced by the one-piece curved arm; still registered for worlds that have them.
            else if (RETIRED.contains(id)) part.setCreativeTab(null);
            else {
                if (structureTab == null) structureTab = tab("structures", Item.getItemFromBlock(part));
                part.setCreativeTab(structureTab);
            }
        }
        ((BlockCurvedArm) parts.get("curved_arm")).straight = parts.get("signal_arm");
        ((BlockCurvedArm) parts.get("deco_curved_arm")).straight = parts.get("deco_arm");
        connector = new ItemConnector();
        connector.setCreativeTab(signalTab);
        GameRegistry.registerItem(connector, "wire_connector");
        Item wireless = new ItemWireless();
        wireless.setCreativeTab(signalTab);
        GameRegistry.registerItem(wireless, "wireless_connector");

        CreativeTabs streetTab = null;
        for (int i = 0; i < StreetSetup.DESIGNS.length; i++) {
            Block street = new BlockStreet(i);
            GameRegistry.registerBlock(street, "street_" + StreetSetup.DESIGNS[i]);
            if (streetTab == null) streetTab = tab("streets", Item.getItemFromBlock(street));
            street.setCreativeTab(streetTab);
        }
        GameRegistry.registerTileEntity(TileStreet.class, ID + ":street");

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
        network.registerMessage(MessageSetStreet.Handler.class, MessageSetStreet.class, 3, Side.SERVER);
        network.registerMessage(MessageSetBlankout.Handler.class, MessageSetBlankout.class, 4, Side.SERVER);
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
