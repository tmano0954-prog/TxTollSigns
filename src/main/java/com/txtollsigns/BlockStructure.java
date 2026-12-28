package com.txtollsigns;

import java.util.List;

import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** Gantry and pole parts. Metadata is the direction the player faced when placing it (0 to 3). */
public class BlockStructure extends BlockContainer {

    public final int type;

    public BlockStructure(int type) {
        super(Material.iron);
        this.type = type;
        setHardness(2F);
        setStepSound(soundTypeMetal);
        setBlockName(TxTollSigns.ID + ".s_" + Structures.IDS[type]);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileStructure();
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase entity, ItemStack stack) {
        int look = MathHelper.floor_double(entity.rotationYaw * 4.0F / 360.0F + 0.5D) & 3;
        world.setBlockMetadataWithNotify(x, y, z, look, 2);
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        float[] b = Structures.BOUNDS[type];
        float x0 = b[0], z0 = b[2], x1 = b[3], z1 = b[5];
        switch (world.getBlockMetadata(x, y, z) & 3) {
            case 0: // model front turned to the north
                setBlockBounds(1F - x1, b[1], 1F - z1, 1F - x0, b[4], 1F - z0);
                break;
            case 1: // east
                setBlockBounds(z0, b[1], 1F - x1, z1, b[4], 1F - x0);
                break;
            case 2: // south
                setBlockBounds(x0, b[1], z0, x1, b[4], z1);
                break;
            default: // west
                setBlockBounds(1F - z1, b[1], x0, 1F - z0, b[4], x1);
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public void addCollisionBoxesToList(World world, int x, int y, int z, AxisAlignedBB mask, List list,
        Entity entity) {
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
        return TxTollSigns.ID + ":s_" + Structures.IDS[type];
    }
}
