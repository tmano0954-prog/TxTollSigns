package com.txtollsigns;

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

/** A traffic light, unlit. Metadata is the direction the player faced when placing it (0 to 3). */
public class BlockSignal extends BlockContainer {

    public BlockSignal() {
        super(Material.iron);
        setHardness(2F);
        setStepSound(soundTypeMetal);
        setBlockName(TxTollSigns.ID + ".signal");
        setBlockBounds(0.2F, 0F, 0.2F, 0.8F, 1F, 0.8F);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileSignal();
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase entity, ItemStack stack) {
        int look = MathHelper.floor_double(entity.rotationYaw * 4.0F / 360.0F + 0.5D) & 3;
        world.setBlockMetadataWithNotify(x, y, z, look, 2);
        TileEntity te = world.getTileEntity(x, y, z);
        if (te instanceof TileSignal && stack.hasTagCompound()) {
            ((TileSignal) te).setup.read(
                stack.getTagCompound()
                    .getCompoundTag("signal"));
        }
        // Placed against the underside of an arm: hang it from that arm.
        if (te instanceof TileSignal && BlockCurvedArm.isArm(world.getBlock(x, y + 1, z))) {
            ((TileSignal) te).setup.mount = 1;
        }
        if (te != null) {
            te.markDirty();
            world.markBlockForUpdate(x, y, z);
        }
    }

    /** Middle click copies the light with its setup. */
    @Override
    public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z) {
        ItemStack stack = new ItemStack(Item.getItemFromBlock(this));
        TileEntity te = world.getTileEntity(x, y, z);
        if (te instanceof TileSignal) ((TileSignal) te).setup.put(stack);
        return stack;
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
        return TxTollSigns.ID + ":signal";
    }
}
