package com.txtollsigns;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

/** Customizes the traffic light in the player's hand: click a light, pick a color, then a shape. */
public class GuiSignal extends GuiScreen {

    private final SignalSetup setup;
    private int selected, color;
    /** The placed light being edited, or null for the one in hand. */
    private final TileSignal tile;

    public GuiSignal(TileSignal tile) {
        this.tile = tile;
        setup = new SignalSetup();
        setup.read(tile.setup.write());
        color = setup.bulbs[0] / 8;
    }

    public GuiSignal(ItemStack held) {
        tile = null;
        setup = SignalSetup.of(held);
        color = setup.bulbs[0] / 8;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void initGui() {
        buttonList.clear();
        int third = (width - 8) / 3, y = height - 64;
        String[] labels = { "Lights: " + setup.count(), SignalSetup.LAYOUTS[setup.layout],
            "Mount: " + SignalSetup.MOUNTS[setup.mount], "Backplate: " + (setup.backplate ? "on" : "off"),
            "Yellow edge: " + (setup.yellowEdge ? "on" : "off"), "Body: " + (setup.yellowBody ? "yellow" : "black") };
        for (int i = 0; i < 6; i++) {
            buttonList.add(new GuiButton(i, 4 + i % 3 * third, y + i / 3 * 20, third - 2, 18, labels[i]));
        }
        buttonList.add(
            new GuiButton(6, width / 2 - 122, height - 22, 140, 18, "Phase: " + (setup.phase == 0 ? "A (main)" : "B (cross)")));
        buttonList.add(new GuiButton(9, width / 2 + 22, height - 22, 100, 18, "Done"));
        int quarter = (width - 8) / 4;
        for (int i = 0; i < 4; i++) {
            buttonList.add(new GuiButton(10 + i, 4 + i * quarter, height - 108, quarter - 2, 18,
                (color == i ? "> " : "") + (i == 3 ? "Flash yel." : SignalSetup.COLOR_NAMES[i])));
        }
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        int id = button.id;
        if (id == 0) setup.sections = setup.sections % SignalSetup.MAX + 1;
        else if (id == 1) setup.layout = (setup.layout + 1) % SignalSetup.LAYOUTS.length;
        else if (id == 2) setup.mount = (setup.mount + 1) % SignalSetup.MOUNTS.length;
        else if (id == 3) setup.backplate = !setup.backplate;
        else if (id == 4) setup.yellowEdge = !setup.yellowEdge;
        else if (id == 5) setup.yellowBody = !setup.yellowBody;
        else if (id == 6) setup.phase = 1 - setup.phase;
        else if (id >= 10) color = id - 10;
        else {
            mc.displayGuiScreen(null);
            return;
        }
        selected = Math.min(selected, setup.count() - 1);
        initGui();
    }

    private int cell() {
        return Math.min(34, Math.min((height - 148) / setup.tall(), (width - 40) / setup.across()));
    }

    /** Left and top of a section in the preview. */
    private int[] corner(int i) {
        int c = cell();
        float[] p = setup.place(i);
        int midY = 16 + (height - 148) / 2;
        return new int[] { Math.round(width / 2 + p[0] * c - c / 2F), Math.round(midY - p[1] * c - c / 2F) };
    }

    private int swatch() {
        return Math.min(24, (width - 8) / SignalSetup.SHAPES.length);
    }

    @Override
    protected void mouseClicked(int x, int y, int button) {
        super.mouseClicked(x, y, button);
        if (button != 0) return;
        int c = cell();
        for (int i = 0; i < setup.count(); i++) {
            int[] p = corner(i);
            if (x >= p[0] && x < p[0] + c && y >= p[1] && y < p[1] + c) {
                selected = i;
                color = setup.bulbs[i] / 8;
                initGui();
                return;
            }
        }
        int s = swatch(), left = (width - s * SignalSetup.SHAPES.length) / 2, top = height - 88;
        if (y >= top && y < top + s && x >= left && x < left + s * SignalSetup.SHAPES.length) {
            setup.bulbs[selected] = color * 8 + (x - left) / s;
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partial) {
        drawDefaultBackground();
        drawCenteredString(fontRendererObj, "Traffic Light", width / 2, 4, 0xFFFFFF);
        boolean blink = (System.currentTimeMillis() / 500 & 1) == 0;
        int c = cell();
        int x0 = Math.round(width / 2 - setup.across() * c / 2F), x1 = x0 + setup.across() * c;
        int y0 = Math.round(16 + (height - 148) / 2 - setup.tall() * c / 2F), y1 = y0 + setup.tall() * c;
        if (setup.backplate) {
            if (setup.yellowEdge) drawRect(x0 - 8, y0 - 8, x1 + 8, y1 + 8, 0xFFF5BC14);
            drawRect(x0 - 5, y0 - 5, x1 + 5, y1 + 5, 0xFF151517);
        }
        for (int i = 0; i < setup.count(); i++) {
            int[] p = corner(i);
            drawRect(p[0], p[1], p[0] + c, p[1] + c, setup.yellowBody ? 0xFFF5BC14 : 0xFF2D2F32);
            if (i == selected) drawRect(p[0], p[1], p[0] + c, p[1] + c, 0xFFFF00FF);
            int bulb = setup.bulbs[i];
            // Bulbs show lit here so they are easy to tell apart.
            icon(bulb, bulb / 8 != 3 || blink, p[0] + 2, p[1] + 2, c - 4);
        }
        int s = swatch(), left = (width - s * SignalSetup.SHAPES.length) / 2, top = height - 88;
        for (int i = 0; i < SignalSetup.SHAPES.length; i++) {
            if (setup.bulbs[selected] == color * 8 + i) drawRect(left + i * s, top, left + (i + 1) * s, top + s, 0xFFFF00FF);
            icon(color * 8 + i, color != 3 || blink, left + i * s + 1, top + 1, s - 2);
        }
        GL11.glColor4f(1F, 1F, 1F, 1F);
        super.drawScreen(mouseX, mouseY, partial);
    }

    private void icon(int bulb, boolean on, int x, int y, int size) {
        GL11.glColor4f(1F, 1F, 1F, 1F);
        GL11.glEnable(GL11.GL_BLEND);
        mc.getTextureManager()
            .bindTexture(new ResourceLocation(TxTollSigns.ID, SignalSetup.texture(bulb, on)));
        // Whole image scaled into a square of the given size.
        func_146110_a(x, y, 0F, 0F, size, size, size, size);
    }

    /** Closing by any route keeps the choices on the held item. */
    @Override
    public void onGuiClosed() {
        TxTollSigns.network.sendToServer(new MessageSetSignal(tile, setup.write()));
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
