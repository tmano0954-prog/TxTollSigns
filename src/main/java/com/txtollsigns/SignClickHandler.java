package com.txtollsigns;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** Client side: shift + right-click opens the editors instead of using the held item. */
public class SignClickHandler {

    private static final double REACH = 32D;

    @SubscribeEvent
    public void onInteract(PlayerInteractEvent event) {
        if (event.action != PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK) return;
        if (!event.world.isRemote || !event.entityPlayer.isSneaking()) return;
        if (!(event.world.getBlock(event.x, event.y, event.z) instanceof BlockSign)) return;
        event.entityPlayer.openGui(TxTollSigns.instance, 0, event.world, event.x, event.y, event.z);
        event.setCanceled(true);
    }

    /**
     * A guide sign is far bigger than its one block and often out of normal reach, so look along the player's view
     * for a sign face instead of waiting for a block click.
     */
    @SubscribeEvent
    public void onMouse(MouseEvent event) {
        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer holder = mc.thePlayer;
        // The connector clicks on the blocks themselves.
        if (holder != null && holder.getHeldItem() != null && holder.getHeldItem()
            .getItem() instanceof ItemConnector) return;
        // Crouch + hit on a control box opens it.
        if (event.buttonstate && event.button - 100 == mc.gameSettings.keyBindAttack.getKeyCode()
            && holder != null && mc.currentScreen == null && holder.isSneaking()) {
            MovingObjectPosition aim = mc.objectMouseOver;
            if (aim != null && aim.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK
                && mc.theWorld.getTileEntity(aim.blockX, aim.blockY, aim.blockZ) instanceof TileController) {
                holder.openGui(TxTollSigns.instance, 0, mc.theWorld, aim.blockX, aim.blockY, aim.blockZ);
                event.setCanceled(true);
                return;
            }
        }
        // Crouch + hit with a traffic light in hand opens its editor, wherever the player is looking.
        if (event.buttonstate && event.button - 100 == mc.gameSettings.keyBindAttack.getKeyCode()
            && mc.thePlayer != null && mc.currentScreen == null && mc.thePlayer.isSneaking()) {
            ItemStack held = mc.thePlayer.getHeldItem();
            if (held != null && Block.getBlockFromItem(held.getItem()) instanceof BlockSignal) {
                mc.thePlayer.openGui(TxTollSigns.instance, 1, mc.theWorld, 0, 0, 0);
                event.setCanceled(true);
                return;
            }
        }
        if (!event.buttonstate || event.button - 100 != mc.gameSettings.keyBindUseItem.getKeyCode()) return;
        EntityPlayer player = mc.thePlayer;
        if (player == null || mc.currentScreen != null || !player.isSneaking()) return;

        TileEntity hit = null;
        MovingObjectPosition over = mc.objectMouseOver;
        Vec3 eye = player.getPosition(1F);
        double best = REACH;
        if (over != null && over.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
            TileEntity te = mc.theWorld.getTileEntity(over.blockX, over.blockY, over.blockZ);
            if (te instanceof TileGuide || te instanceof TileController) hit = te;
            // Something solid in front of a sign keeps its own click.
            else best = eye.distanceTo(over.hitVec);
        }
        if (hit == null) {
            Vec3 look = player.getLook(1F);
            for (Object o : mc.theWorld.loadedTileEntityList) {
                if (!(o instanceof TileGuide)) continue;
                double d = distance((TileGuide) o, eye, look);
                if (d >= 0 && d < best) {
                    best = d;
                    hit = (TileEntity) o;
                }
            }
        }
        if (hit == null) return;
        player.openGui(TxTollSigns.instance, 0, mc.theWorld, hit.xCoord, hit.yCoord, hit.zCoord);
        event.setCanceled(true);
    }

    /** How far along the view the sign's face is, or -1 if the view misses it. */
    private static double distance(TileGuide tile, Vec3 eye, Vec3 look) {
        float[] yaws = { 180F, 90F, 0F, -90F };
        double a = Math.toRadians(yaws[tile.getBlockMetadata() & 3]);
        double cos = Math.cos(a), sin = Math.sin(a);
        double wx = eye.xCoord - tile.xCoord - 0.5D, wz = eye.zCoord - tile.zCoord - 0.5D;
        // Turn the eye and view into the sign's own space, where the face looks toward +z.
        double ex = wx * cos - wz * sin, ez = wx * sin + wz * cos, ey = eye.yCoord - tile.yCoord;
        double dx = look.xCoord * cos - look.zCoord * sin, dz = look.xCoord * sin + look.zCoord * cos;
        if (dz >= -1.0E-4D) return -1;
        double t = (tile.face() - ez) / dz;
        if (t < 0) return -1;
        double x = ex + dx * t, y = ey + look.yCoord * t;
        boolean inside = Math.abs(x) <= tile.data.width / 2D && Math.abs(y - 0.5D) <= tile.data.height / 2D;
        return inside ? t : -1;
    }
}
