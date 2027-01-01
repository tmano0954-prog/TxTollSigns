package com.txtollsigns;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import org.lwjgl.input.Keyboard;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.InputEvent;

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
     * Crouch + hit (or crouch + right-click) opens the editor of whatever is aimed at, or else of the sign or light
     * in hand. Many of these are far bigger than their block or out of normal reach, so look along the view.
     */
    @SubscribeEvent
    public void onMouse(MouseEvent event) {
        if (!event.buttonstate) return;
        Minecraft mc = Minecraft.getMinecraft();
        int code = event.button - 100;
        boolean attack = code == mc.gameSettings.keyBindAttack.getKeyCode();
        if (!attack && code != mc.gameSettings.keyBindUseItem.getKeyCode()) return;
        if (open(mc, attack)) event.setCanceled(true);
    }

    /** The same for attack or use bound to a keyboard key. */
    @SubscribeEvent
    public void onKey(InputEvent.KeyInputEvent event) {
        if (!Keyboard.getEventKeyState() || Keyboard.isRepeatEvent()) return;
        Minecraft mc = Minecraft.getMinecraft();
        int code = Keyboard.getEventKey();
        boolean attack = code == mc.gameSettings.keyBindAttack.getKeyCode();
        if (attack || code == mc.gameSettings.keyBindUseItem.getKeyCode()) open(mc, attack);
    }

    private boolean open(Minecraft mc, boolean attack) {
        EntityPlayer player = mc.thePlayer;
        if (player == null || mc.currentScreen != null || !player.isSneaking()) return false;
        ItemStack held = player.getHeldItem();
        // The connector clicks on the blocks themselves.
        if (held != null && (held.getItem() instanceof ItemConnector || held.getItem() instanceof ItemWireless))
            return false;

        TileEntity hit = null;
        MovingObjectPosition over = mc.objectMouseOver;
        Vec3 eye = player.getPosition(1F), look = player.getLook(1F);
        double best = REACH;
        if (over != null && over.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
            TileEntity te = mc.theWorld.getTileEntity(over.blockX, over.blockY, over.blockZ);
            // Single signs have their own right-click editor.
            if (te instanceof TileSign) return false;
            if (te instanceof TileGuide || te instanceof TileController
                || te instanceof TileSignal
                || te instanceof TileStreet
                || te instanceof TileBlankout) hit = te;
            // Something solid in front of a sign keeps its own click.
            else best = eye.distanceTo(over.hitVec);
        }
        if (hit == null) {
            Vec3 end = eye.addVector(look.xCoord * REACH, look.yCoord * REACH, look.zCoord * REACH);
            for (Object o : mc.theWorld.loadedTileEntityList) {
                double d = -1;
                if (o instanceof TileGuide) d = distance((TileGuide) o, eye, look);
                else if (o instanceof TileSignal || o instanceof TileStreet || o instanceof TileBlankout) {
                    AxisAlignedBB box = o instanceof TileSignal ? ((TileSignal) o).clickBox()
                        : o instanceof TileStreet ? ((TileStreet) o).clickBox() : ((TileBlankout) o).clickBox();
                    MovingObjectPosition ray = box.calculateIntercept(eye, end);
                    if (ray != null) d = eye.distanceTo(ray.hitVec);
                }
                if (d >= 0 && d < best) {
                    best = d;
                    hit = (TileEntity) o;
                }
            }
        }
        if (hit != null) {
            player.openGui(TxTollSigns.instance, 0, mc.theWorld, hit.xCoord, hit.yCoord, hit.zCoord);
            return true;
        }
        Block block = held == null ? null : Block.getBlockFromItem(held.getItem());
        if (block instanceof BlockSignal) player.openGui(TxTollSigns.instance, 1, mc.theWorld, 0, 0, 0);
        else if (block instanceof BlockStreet) player.openGui(TxTollSigns.instance, 2, mc.theWorld, 0, 0, 0);
        else if (block instanceof BlockBlankout) player.openGui(TxTollSigns.instance, 3, mc.theWorld, 0, 0, 0);
        else return false;
        return true;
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
