package com.txtollsigns;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class TileSign extends TileEntity {

    public static final int MAX_TEXT = 40;

    private String styleId = "";
    private String text = "";
    private String font = Styles.FONTS[0];
    /** Lettering colors, approximating the FHWA highway colors. Auto keeps the sign's usual color. */
    public static final String[] COLOR_NAMES = { "Auto", "Interstate White", "Black", "County Route Yellow", "Red",
        "Blue", "Green", "Recreational Brown", "Orange" };
    public static final int[] COLORS = { -1, 0xFFFFFF, 0x000000, 0xFFCD00, 0xAF1E2D, 0x003F87, 0x006B54, 0x693F23,
        0xE37222 };
    private int color;
    /** 0 = bottom, 1 = middle, 2 = top of the block. */
    public int align;
    /** 1 to 3 blocks. */
    public int size = 1;
    /** Lettering adjustments: offset as fractions of the sign's height, size and width. */
    public float tx, ty, textSize = 1F, stretch = 1F;

    public Styles.Style getStyle() {
        return Styles.byId(styleId);
    }

    public String getText() {
        return text;
    }

    public int getFont() {
        for (int i = 0; i < Styles.FONTS.length; i++) {
            if (Styles.FONTS[i].equals(font)) return i;
        }
        return 0;
    }

    public int getColor() {
        return color >= 0 && color < COLORS.length ? color : 0;
    }

    /** Called once when the sign is placed. */
    public void setStyle(Styles.Style style) {
        styleId = style.id;
        text = style.hasText() ? style.defaultText : "";
        // Short plates start at the top of the block, everything else at the bottom.
        align = style.height < 0.6F ? 2 : 0;
        sync();
    }

    public void edit(String newStyle, String newText, int newAlign, int newSize, int newFont, int newColor) {
        Styles.Style style = Styles.byId(newStyle);
        // A sign can only switch between styles of its own block.
        if (!style.group.equals(getStyle().group)) return;
        styleId = style.id;
        text = clean(newText);
        align = Math.max(0, Math.min(2, newAlign));
        size = Math.max(1, Math.min(3, newSize));
        font = Styles.FONTS[Math.max(0, Math.min(Styles.FONTS.length - 1, newFont))];
        color = Math.max(0, Math.min(COLORS.length - 1, newColor));
        sync();
    }

    public void adjust(float x, float y, float letters, float wide) {
        tx = GuideData.clamp(x, -1F, 1F);
        ty = GuideData.clamp(y, -1F, 1F);
        textSize = GuideData.clamp(letters, 0.3F, 2.5F);
        stretch = GuideData.clamp(wide, 0.5F, 1.8F);
        sync();
    }

    public static String clean(String in) {
        StringBuilder out = new StringBuilder();
        for (char c : in.toCharArray()) {
            if (c >= 32 && c <= 126 && out.length() < MAX_TEXT) out.append(c);
        }
        return out.toString();
    }

    private void sync() {
        markDirty();
        if (worldObj != null) worldObj.markBlockForUpdate(xCoord, yCoord, zCoord);
    }

    @Override
    public void writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setString("style", styleId);
        tag.setString("text", text);
        tag.setInteger("align", align);
        tag.setInteger("size", size);
        tag.setString("font", font);
        tag.setInteger("color", color);
        tag.setFloat("tx", tx);
        tag.setFloat("ty", ty);
        tag.setFloat("textSize", textSize);
        tag.setFloat("stretch", stretch);
    }

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        styleId = tag.getString("style");
        text = tag.getString("text");
        align = tag.getInteger("align");
        size = Math.max(1, tag.getInteger("size"));
        font = tag.getString("font");
        color = tag.getInteger("color");
        tx = tag.getFloat("tx");
        ty = tag.getFloat("ty");
        textSize = tag.hasKey("textSize") ? tag.getFloat("textSize") : 1F;
        stretch = tag.hasKey("stretch") ? tag.getFloat("stretch") : 1F;
    }

    @Override
    public Packet getDescriptionPacket() {
        NBTTagCompound tag = new NBTTagCompound();
        writeToNBT(tag);
        return new S35PacketUpdateTileEntity(xCoord, yCoord, zCoord, 0, tag);
    }

    @Override
    public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity packet) {
        readFromNBT(packet.func_148857_g());
    }

    @Override
    @SideOnly(Side.CLIENT)
    public AxisAlignedBB getRenderBoundingBox() {
        return AxisAlignedBB
            .getBoundingBox(xCoord - 2, yCoord - 2, zCoord - 2, xCoord + 3, yCoord + 4, zCoord + 3);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public double getMaxRenderDistanceSquared() {
        return 128D * 128D;
    }
}
