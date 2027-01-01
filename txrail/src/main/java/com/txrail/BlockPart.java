package com.txrail;

import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** The crossing equipment; `kind` indexes KINDS. Crouch + right-click one to change it. */
public class BlockPart extends BlockContainer {

    public static final String[] KINDS = { "mast", "pole", "crossbuck", "crossbuck_black", "lights", "gate", "bell",
        "cantilever_signal", "cantilever_crossbuck", "control", "sign", "cantilever", "flasher_post", "gate_post" };
    public static final int MAST = 0, POLE = 1, CROSSBUCK = 2, CROSSBUCK_BLACK = 3, LIGHTS = 4, GATE = 5, BELL = 6,
        ARM_SIGNAL = 7, ARM_BUCK = 8, CONTROL = 9, SIGN = 10, ARM = 11, FLASHER = 12,
        GATE_POST = 13;

    public final int kind;

    public BlockPart(int kind) {
        super(Material.iron);
        this.kind = kind;
        setHardness(2F);
        setStepSound(soundTypeMetal);
        setBlockName(TxRail.ID + "." + KINDS[kind]);
        if (kind != CONTROL) setBlockBounds(0.3F, 0F, 0.3F, 0.7F, 1F, 0.7F);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        switch (kind) {
            case CROSSBUCK:
            case CROSSBUCK_BLACK:
                TileBuck buck = new TileBuck();
                buck.black = kind == CROSSBUCK_BLACK;
                return buck;
            case LIGHTS:
                return new TileLights();
            case GATE:
                return new TileGate();
            case BELL:
                return new TileBell();
            case ARM:
            case ARM_SIGNAL:
            case ARM_BUCK:
            case FLASHER:
            case GATE_POST:
                TileAssembly assembly = new TileAssembly();
                assembly.kind = kind;
                return assembly;
            case CONTROL:
                return new TileControl();
            case SIGN:
                return new TileMarker();
            default:
                return new TilePole();
        }
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase entity, ItemStack stack) {
        TileEntity te = world.getTileEntity(x, y, z);
        if (!(te instanceof TileBase)) return;
        TileBase tile = (TileBase) te;
        TileEntity below = world.getTileEntity(x, y - 1, z);
        // Stacked parts line up with what they stand on.
        tile.angle = below instanceof TileBase ? ((TileBase) below).angle
            : (MathHelper.floor_double((180F - entity.rotationYaw) / 15F + 0.5D) * 15 % 360 + 360) % 360;
        if (!world.isRemote) autoWire(world, tile);
        tile.sync();
    }

    /** New equipment plugs into the nearest control box; a new box picks up the loose equipment around it. */
    private static void autoWire(World world, TileBase placed) {
        TileControl nearest = null;
        double best = 48D * 48D;
        for (Object o : world.loadedTileEntityList) {
            TileEntity te = (TileEntity) o;
            double d = te.getDistanceFrom(placed.xCoord + 0.5D, placed.yCoord + 0.5D, placed.zCoord + 0.5D);
            if (d > 48D * 48D) continue;
            if (placed instanceof TileControl && te instanceof TileCrossing && ((TileCrossing) te).link == null) {
                ((TileCrossing) te).link = new int[] { placed.xCoord, placed.yCoord, placed.zCoord };
                ((TileCrossing) te).sync();
            } else if (placed instanceof TileCrossing && te instanceof TileControl && d < best) {
                best = d;
                nearest = (TileControl) te;
            }
        }
        if (nearest != null)
            ((TileCrossing) placed).link = new int[] { nearest.xCoord, nearest.yCoord, nearest.zCoord };
    }

    /** Right-click opens the menu, unless something is in hand that is meant for placing or wiring. */
    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx,
        float hy, float hz) {
        ItemStack held = player.getHeldItem();
        if (held != null && (held.getItem() instanceof ItemBlock || held.getItem() instanceof ItemLink
            || held.getItem() instanceof ItemTrack
            || held.getItem()
                .getClass()
                .getName()
                .endsWith("ItemWireless")))
            return false;
        if (world.isRemote) player.openGui(TxRail.instance, 0, world, x, y, z);
        return true;
    }

    @Override
    public boolean canProvidePower() {
        return kind == CONTROL;
    }

    @Override
    public int isProvidingWeakPower(IBlockAccess world, int x, int y, int z, int side) {
        TileEntity te = world.getTileEntity(x, y, z);
        return te instanceof TileControl && ((TileControl) te).output && ((TileControl) te).active ? 15 : 0;
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public int getRenderType() {
        return -1;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        blockIcon = register.registerIcon(TxRail.ID + ":metal");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public String getItemIconName() {
        return TxRail.ID + ":" + KINDS[kind];
    }
}
