package com.txtollsigns;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** One block per creative tab. Metadata: bits 0-1 = facing - 2, bit 2 = wall mounted. */
public class BlockSign extends BlockContainer {

    public final String group;

    public BlockSign(String group) {
        super(Material.iron);
        this.group = group;
        setHardness(1.5F);
        setStepSound(soundTypeMetal);
        setBlockName(TxTollSigns.ID + ".sign_" + group);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileSign();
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
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        return null;
    }

    @Override
    public void setBlockBoundsBasedOnState(IBlockAccess world, int x, int y, int z) {
        int meta = world.getBlockMetadata(x, y, z);
        if ((meta & 4) == 0) {
            setBlockBounds(0.1F, 0F, 0.1F, 0.9F, 1F, 0.9F);
            return;
        }
        switch ((meta & 3) + 2) {
            case 2:
                setBlockBounds(0F, 0F, 0.875F, 1F, 1F, 1F);
                break;
            case 3:
                setBlockBounds(0F, 0F, 0F, 1F, 1F, 0.125F);
                break;
            case 4:
                setBlockBounds(0.875F, 0F, 0F, 1F, 1F, 1F);
                break;
            default:
                setBlockBounds(0F, 0F, 0F, 0.125F, 1F, 1F);
        }
    }

    private ItemStack stackFor(World world, int x, int y, int z) {
        int damage = 0;
        TileEntity te = world.getTileEntity(x, y, z);
        if (te instanceof TileSign) {
            List<Styles.Style> styles = Styles.group(group);
            damage = Math.max(0, styles.indexOf(Styles.byId(Styles.baseId(((TileSign) te).getStyle().id))));
        }
        return new ItemStack(Item.getItemFromBlock(this), 1, damage);
    }

    @Override
    public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z, EntityPlayer player) {
        return stackFor(world, x, y, z);
    }

    @Override
    public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int meta, int fortune) {
        ArrayList<ItemStack> drops = new ArrayList<ItemStack>();
        drops.add(stackFor(world, x, y, z));
        return drops;
    }

    // Keep the tile entity alive until the drop has read its style.
    @Override
    public boolean removedByPlayer(World world, EntityPlayer player, int x, int y, int z, boolean willHarvest) {
        if (willHarvest) return true;
        return super.removedByPlayer(world, player, x, y, z, willHarvest);
    }

    @Override
    public void harvestBlock(World world, EntityPlayer player, int x, int y, int z, int meta) {
        super.harvestBlock(world, player, x, y, z, meta);
        world.setBlockToAir(x, y, z);
    }
}
