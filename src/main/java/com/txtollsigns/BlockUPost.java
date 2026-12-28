package com.txtollsigns;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.block.BlockContainer;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * A post on a round footing that splits into two uprights. Right-click it with a route sign to hang the sign in the
 * next free place; right-click with an empty hand to change how many signs tall it is.
 *
 * Metadata: bits 0-1 the way the player faced when placing it, bits 2-3 the height in signs, minus one.
 */
public class BlockUPost extends BlockContainer {

    public static final int MAX_HIGH = 4;

    public BlockUPost() {
        super(Material.iron);
        setHardness(1.5F);
        setStepSound(soundTypeMetal);
        setBlockName(TxTollSigns.ID + ".upost");
        setBlockBounds(0.3F, 0F, 0.3F, 0.7F, 1F, 0.7F);
    }

    public static int high(int meta) {
        return (meta >> 2 & 3) + 1;
    }

    /** Where the upright on one side (-1 left, 1 right) stands, as x and z steps from the post. */
    public static int[] side(int meta, int side) {
        int[][] step = { { -1, 0 }, { 0, -1 }, { 1, 0 }, { 0, 1 } };
        int[] s = step[meta & 3];
        return new int[] { s[0] * side, s[1] * side };
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileUPost();
    }

    @Override
    public void onBlockPlacedBy(World world, int x, int y, int z, EntityLivingBase entity, ItemStack stack) {
        int look = MathHelper.floor_double(entity.rotationYaw * 4.0F / 360.0F + 0.5D) & 3;
        world.setBlockMetadataWithNotify(x, y, z, look | 4, 3);
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int face, float hx,
        float hy, float hz) {
        ItemStack held = player.getCurrentEquippedItem();
        Block holding = held == null ? null : Block.getBlockFromItem(held.getItem());
        if (held != null && !(holding instanceof BlockSign)) return false;
        if (world.isRemote) return true;
        int meta = world.getBlockMetadata(x, y, z);
        if (held == null) resize(world, x, y, z, meta, player);
        else hang(world, x, y, z, meta, player, held, (BlockSign) holding);
        return true;
    }

    private void resize(World world, int x, int y, int z, int meta, EntityPlayer player) {
        // Never shrink below a sign that is already hanging.
        int tallest = 0, used = 0;
        for (int i = 0; i < MAX_HIGH; i++) {
            for (int side = -1; side <= 1; side += 2) {
                int[] s = side(meta, side);
                if (world.getBlock(x + s[0], y + 2 + i, z + s[1]) instanceof BlockSign) {
                    tallest = i + 1;
                    used++;
                }
            }
        }
        int next = high(meta) % MAX_HIGH + 1;
        if (next < tallest) next = tallest;
        world.setBlockMetadataWithNotify(x, y, z, meta & 3 | (next - 1) << 2, 3);
        say(player, "Room for " + next * 2 + " signs, " + used + " used");
    }

    private void hang(World world, int x, int y, int z, int meta, EntityPlayer player, ItemStack held,
        BlockSign sign) {
        // Bottom to top, left then right, growing the post when it runs out.
        for (int i = 0; i < MAX_HIGH; i++) {
            for (int side = -1; side <= 1; side += 2) {
                int[] s = side(meta, side);
                int px = x + s[0], py = y + 2 + i, pz = z + s[1];
                if (!world.isAirBlock(px, py, pz) || !player.canPlayerEdit(px, py, pz, 1, held)) continue;
                int[] facing = { 0, 3, 1, 2 };
                world.setBlock(px, py, pz, sign, facing[meta & 3], 3);
                TileEntity te = world.getTileEntity(px, py, pz);
                List<Styles.Style> styles = Styles.group(sign.group);
                int damage = held.getItemDamage();
                if (te instanceof TileSign) {
                    ((TileSign) te).setStyle(styles.get(damage >= 0 && damage < styles.size() ? damage : 0));
                }
                if (i >= high(meta)) world.setBlockMetadataWithNotify(x, y, z, meta & 3 | i << 2, 3);
                if (!player.capabilities.isCreativeMode && --held.stackSize <= 0) {
                    player.inventory.setInventorySlotContents(player.inventory.currentItem, null);
                }
                return;
            }
        }
        say(player, "This pole is full: " + MAX_HIGH * 2 + " signs");
    }

    private static void say(EntityPlayer player, String text) {
        player.addChatMessage(new ChatComponentText(text));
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
        return TxTollSigns.ID + ":upost";
    }
}
