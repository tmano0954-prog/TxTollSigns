package com.txrail;

import java.util.ArrayList;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** The invisible blocks a piece of track occupies. Breaking one lifts the whole piece. */
public class BlockTrack extends BlockContainer {

    public BlockTrack() {
        super(Material.iron);
        setHardness(1F);
        setStepSound(soundTypeMetal);
        setBlockName(TxRail.ID + ".track_block");
        setBlockBounds(0F, 0F, 0F, 1F, 0.25F, 1F);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileTrack();
    }

    @Override
    public void breakBlock(World world, int x, int y, int z, Block block, int meta) {
        TileEntity te = world.getTileEntity(x, y, z);
        if (!world.isRemote && te instanceof TileTrack) {
            for (TrackSpec s : new ArrayList<TrackSpec>(((TileTrack) te).pieces)) {
                Laying.remove(world, s);
            }
        }
        super.breakBlock(world, x, y, z, block, meta);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx,
        float hy, float hz) {
        ItemStack held = player.getHeldItem();
        TileEntity te = world.getTileEntity(x, y, z);
        if (held != null && held.getItem() instanceof ItemTrack || !(te instanceof TileTrack)) return false;
        return world.isRemote || Laying.toggle(world, (TileTrack) te);
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBoxFromPool(World world, int x, int y, int z) {
        return null;
    }

    @Override
    public Item getItemDropped(int meta, java.util.Random random, int fortune) {
        return null;
    }

    @Override
    public ItemStack getPickBlock(MovingObjectPosition target, World world, int x, int y, int z) {
        return new ItemStack(TxRail.trackItem);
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
}
