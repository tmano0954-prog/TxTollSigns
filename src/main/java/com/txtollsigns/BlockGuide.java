package com.txtollsigns;

import java.util.Random;

import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** One block that carries a whole guide sign panel. Metadata is the way the player faced when placing it. */
public class BlockGuide extends BlockContainer {

    private final boolean rigid;

    public BlockGuide(boolean rigid) {
        super(Material.iron);
        this.rigid = rigid;
        setHardness(2F);
        setStepSound(soundTypeMetal);
        setBlockName(TxTollSigns.ID + (rigid ? ".guide_rigid" : ".guide_flat"));
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        TileGuide tile = new TileGuide();
        tile.data.rigidBack = rigid;
        return tile;
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase entity, ItemStack stack) {
        int look = MathHelper.floor_double(entity.rotationYaw * 4.0F / 360.0F + 0.5D) & 3;
        world.setBlockMetadataWithNotify(x, y, z, look, 2);
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        float a = 0F, b = 0.25F;
        switch (world.getBlockMetadata(x, y, z) & 3) {
            case 0: // face turned to the north, panel at the south side
                setBlockBounds(0F, 0F, 1F - b, 1F, 1F, 1F - a);
                break;
            case 1:
                setBlockBounds(a, 0F, 0F, b, 1F, 1F);
                break;
            case 2:
                setBlockBounds(0F, 0F, a, 1F, 1F, b);
                break;
            default:
                setBlockBounds(1F - b, 0F, 0F, 1F - a, 1F, 1F);
        }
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
    public int quantityDropped(Random random) {
        return 1;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister register) {
        blockIcon = register.registerIcon(TxTollSigns.ID + ":metal");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public String getItemIconName() {
        return TxTollSigns.ID + (rigid ? ":guide_rigid" : ":guide_flat");
    }
}
