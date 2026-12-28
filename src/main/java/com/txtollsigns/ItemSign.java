package com.txtollsigns;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.util.MathHelper;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class ItemSign extends ItemBlock {

    private final String group;
    @SideOnly(Side.CLIENT)
    private IIcon[] icons;

    public ItemSign(Block block) {
        super(block);
        group = ((BlockSign) block).group;
        setHasSubtypes(true);
        setMaxDamage(0);
    }

    private Styles.Style style(int damage) {
        List<Styles.Style> styles = Styles.group(group);
        return styles.get(damage >= 0 && damage < styles.size() ? damage : 0);
    }

    @Override
    public int getMetadata(int damage) {
        return 0;
    }

    @Override
    public String getItemStackDisplayName(ItemStack stack) {
        return StatCollector.translateToLocal("sign." + TxTollSigns.ID + "." + style(stack.getItemDamage()).id);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void getSubItems(Item item, CreativeTabs tab, List list) {
        for (int i = 0; i < Styles.group(group).size(); i++) {
            list.add(new ItemStack(item, 1, i));
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public int getSpriteNumber() {
        return 1;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        List<Styles.Style> styles = Styles.group(group);
        icons = new IIcon[styles.size()];
        for (int i = 0; i < icons.length; i++) {
            icons[i] = register.registerIcon(TxTollSigns.ID + ":" + styles.get(i).id);
        }
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconFromDamage(int damage) {
        return icons[damage >= 0 && damage < icons.length ? damage : 0];
    }

    @Override
    public boolean placeBlockAt(ItemStack stack, EntityPlayer player, World world, int x, int y, int z, int side,
        float hitX, float hitY, float hitZ, int metadata) {
        int meta;
        if (side >= 2) {
            // Clicked a wall: sit flat against it.
            meta = (side - 2) | 4;
        } else {
            // Clicked floor or ceiling: stand on a post, facing the player.
            int look = MathHelper.floor_double(player.rotationYaw * 4.0F / 360.0F + 0.5D) & 3;
            int[] facing = { 2, 5, 3, 4 };
            meta = facing[look] - 2;
        }
        if (!super.placeBlockAt(stack, player, world, x, y, z, side, hitX, hitY, hitZ, meta)) return false;
        TileEntity te = world.getTileEntity(x, y, z);
        if (te instanceof TileSign) ((TileSign) te).setStyle(style(stack.getItemDamage()));
        return true;
    }
}
