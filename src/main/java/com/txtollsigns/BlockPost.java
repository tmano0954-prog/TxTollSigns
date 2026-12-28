package com.txtollsigns;

import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Round sign pole that joins to neighboring poles and free-standing signs. */
public class BlockPost extends BlockContainer {

    public BlockPost() {
        super(Material.iron);
        setHardness(1.5F);
        setStepSound(soundTypeMetal);
        setBlockName(TxTollSigns.ID + ".post");
        setBlockBounds(0.4375F, 0F, 0.4375F, 0.5625F, 1F, 0.5625F);
    }

    /** Poles join on every side; free-standing signs only above and below. */
    public static boolean connects(IBlockAccess world, int x, int y, int z, ForgeDirection side) {
        int nx = x + side.offsetX, ny = y + side.offsetY, nz = z + side.offsetZ;
        if (world.getBlock(nx, ny, nz) instanceof BlockPost) return true;
        return side.offsetY != 0 && world.getBlock(nx, ny, nz) instanceof BlockSign
            && (world.getBlockMetadata(nx, ny, nz) & 4) == 0;
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TilePole();
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        float lo = 0.4375F, hi = 0.5625F;
        setBlockBounds(
            connects(world, x, y, z, ForgeDirection.WEST) ? 0F : lo,
            0F,
            connects(world, x, y, z, ForgeDirection.NORTH) ? 0F : lo,
            connects(world, x, y, z, ForgeDirection.EAST) ? 1F : hi,
            1F,
            connects(world, x, y, z, ForgeDirection.SOUTH) ? 1F : hi);
    }

    @Override
    public void addCollisionBoxesToList(World world, int x, int y, int z, net.minecraft.util.AxisAlignedBB mask,
        java.util.List list, net.minecraft.entity.Entity entity) {
        setBlockBoundsBasedOnState(world, x, y, z);
        super.addCollisionBoxesToList(world, x, y, z, mask, list, entity);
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
        return TxTollSigns.ID + ":pole";
    }
}
