package com.txtollsigns;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChatComponentText;
import net.minecraft.world.World;

/** Traffic control cabinet. Right-click switches the beacons on and off; crouch + hit (or right-click) opens signal timing and toll price. */
public class BlockController extends BlockStructure {

    /** Metadata bit; the low two bits are the facing. */
    public static final int OFF = 4;

    public BlockController(int type) {
        super(type);
    }

    @Override
    public TileEntity createNewTileEntity(World world, int meta) {
        return new TileController();
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player, int side, float hx,
        float hy, float hz) {
        if (player.isSneaking()) return false;
        if (!world.isRemote) {
            int meta = world.getBlockMetadata(x, y, z) ^ OFF;
            world.setBlockMetadataWithNotify(x, y, z, meta, 3);
            player.addChatMessage(
                new ChatComponentText((meta & OFF) == 0 ? "Flashing beacons: ON" : "Flashing beacons: OFF"));
        }
        return true;
    }
}
