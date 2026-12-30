package com.txtollsigns;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** A street name sign. One block per city design; metadata is the way the player faced when placing it. */
public class BlockStreet extends BlockContainer {

    public final int design;

    public BlockStreet(int design) {
        super(Material.iron);
        this.design = design;
        setHardness(1.5F);
        setStepSound(soundTypeMetal);
        setBlockName(TxTollSigns.ID + ".street_" + StreetSetup.DESIGNS[design]);
        setBlockBounds(0.2F, 0.2F, 0.2F, 0.8F, 0.8F, 0.8F);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileStreet();
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase entity, ItemStack stack) {
        int look = MathHelper.floor_double(entity.rotationYaw * 4.0F / 360.0F + 0.5D) & 3;
        world.setBlockMetadataWithNotify(x, y, z, look, 2);
        TileEntity te = world.getTileEntity(x, y, z);
        if (te instanceof TileStreet) {
            TileStreet tile = (TileStreet) te;
            tile.setup.read(StreetSetup.of(stack).write());
            // Placed against the underside of an arm: hang it on that arm.
            if (BlockCurvedArm.isArm(world.getBlock(x, y + 1, z))) tile.setup.mount = StreetSetup.ARM;
            te.markDirty();
            world.markBlockForUpdate(x, y, z);
        }
    }

    @Override
    public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z) {
        ItemStack stack = new ItemStack(Item.getItemFromBlock(this));
        TileEntity te = world.getTileEntity(x, y, z);
        if (te instanceof TileStreet) ((TileStreet) te).setup.put(stack);
        return stack;
    }

    @Override
    public net.minecraft.util.AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        return null;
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
        blockIcon = register.registerIcon(TxTollSigns.ID + ":metal");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public String getItemIconName() {
        return TxTollSigns.ID + ":street_" + StreetSetup.DESIGNS[design];
    }

    static boolean is(Block block) {
        return block instanceof BlockStreet;
    }
}
