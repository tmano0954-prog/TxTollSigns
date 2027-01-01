package com.txtollsigns;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.item.ItemStack;

import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

/** Editor for an LED blank-out sign: pick a symbol, type up to three lines, choose when it lights. */
public class GuiBlankout extends GuiScreen {

    private static final int PER_ROW = 8, CELL = 27, GRID_Y = 134;

    private final TileBlankout tile;
    private final BlankoutSetup setup = new BlankoutSetup();
    private final GuiTextField[] fields = new GuiTextField[BlankoutSetup.LINES];
    private boolean cancelled;

    public GuiBlankout(TileBlankout tile) {
        this.tile = tile;
        setup.read(tile.setup.write());
    }

    public GuiBlankout(ItemStack held) {
        tile = null;
        setup.read(BlankoutSetup.of(held).write());
    }

    @Override
    @SuppressWarnings("unchecked")
    public void initGui() {
        Keyboard.enableRepeatEvents(true);
        buttonList.clear();
        for (int i = 0; i < BlankoutSetup.LINES; i++) {
            fields[i] = new GuiTextField(fontRendererObj, width / 2 + 4, 34 + i * 22, 140, 16);
            fields[i].setMaxStringLength(BlankoutSetup.MAX_TEXT);
            fields[i].setText(setup.text[i]);
        }
        int third = (width - 8) / 3, y0 = height - 44, y1 = height - 22;
        add(0, 4, y0, third, "Text: " + BlankoutSetup.COLOR_NAMES[setup.color]);
        add(1, 4 + third, y0, third, setup.followsLight() ? "Follows light" : BlankoutSetup.WHEN[setup.when]);
        add(2, 4 + third * 2, y0, third, "Phase " + (setup.phase == 0 ? "A" : "B"));
        add(3, 4, y1, third, BlankoutSetup.MOUNTS[setup.mount]);
        add(4, 4 + third, y1, third, "Size: " + BlankoutSetup.SIZES[setup.size]);
        add(5, 4 + third * 2, y1, third, "Done");
    }

    @SuppressWarnings("unchecked")
    private void add(int id, int x, int y, int w, String label) {
        buttonList.add(new GuiButton(id, x, y, w - 2, 18, label));
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button.id == 0) setup.color = (setup.color + 1) % BlankoutSetup.COLORS.length;
        else if (button.id == 1) setup.when = (setup.when + 1) % BlankoutSetup.WHEN.length;
        else if (button.id == 2) setup.phase = 1 - setup.phase;
        else if (button.id == 3) setup.mount = (setup.mount + 1) % BlankoutSetup.MOUNTS.length;
        else if (button.id == 4) setup.size = (setup.size + 1) % BlankoutSetup.SIZES.length;
        else {
            mc.displayGuiScreen(null);
            return;
        }
        initGui();
    }

    private int gridLeft() {
        return width / 2 - PER_ROW * CELL / 2;
    }

    @Override
    protected void mouseClicked(int x, int y, int button) {
        super.mouseClicked(x, y, button);
        for (GuiTextField f : fields) {
            if (f != null) f.mouseClicked(x, y, button);
        }
        if (button != 0 || x < gridLeft() || y < GRID_Y) return;
        int col = (x - gridLeft()) / CELL, row = (y - GRID_Y) / CELL;
        int i = row * PER_ROW + col;
        if (col < PER_ROW && i < LedArt.IDS.length) {
            setup.symbol = i;
            initGui();
        }
    }

    @Override
    protected void keyTyped(char c, int key) {
        if (key == Keyboard.KEY_ESCAPE) {
            cancelled = true;
            mc.displayGuiScreen(null);
            return;
        }
        if (key == Keyboard.KEY_RETURN) {
            mc.displayGuiScreen(null);
            return;
        }
        for (int i = 0; i < BlankoutSetup.LINES; i++) {
            if (!fields[i].isFocused()) continue;
            if (key == Keyboard.KEY_TAB) {
                fields[i].setFocused(false);
                fields[(i + 1) % BlankoutSetup.LINES].setFocused(true);
                return;
            }
            fields[i].textboxKeyTyped(c, key);
            setup.text[i] = fields[i].getText();
        }
    }

    @Override
    public void updateScreen() {
        for (GuiTextField f : fields) {
            f.updateCursorCounter();
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partial) {
        drawDefaultBackground();
        drawCenteredString(fontRendererObj, "LED Blank-Out Sign", width / 2, 4, 0xFFFFFF);
        // The preview shows the sign lit.
        GL11.glPushMatrix();
        GL11.glTranslatef(width / 2F - 66F, 73F, 0F);
        drawRect(-60, -60, 60, 60, 0xFF26272A);
        GL11.glScalef(1.12F, 1.12F, 1F);
        LedDraw.face(setup, LedArt.IDS[setup.symbol]);
        GL11.glPopMatrix();
        drawString(fontRendererObj, "Your own text", width / 2 + 4, 22, 0xFFFFFF);
        for (GuiTextField f : fields) {
            f.drawTextBox();
        }
        drawString(fontRendererObj, LedArt.NAMES[setup.symbol], width / 2 + 4, 104, 0xFFFF55);
        for (int i = 0; i < LedArt.IDS.length; i++) {
            int x = gridLeft() + i % PER_ROW * CELL, y = GRID_Y + i / PER_ROW * CELL;
            drawRect(x, y, x + CELL - 1, y + CELL - 1, i == setup.symbol ? 0xFFFF00FF : 0xFF000000);
            if (i == 0) drawCenteredString(fontRendererObj, "Aa", x + CELL / 2, y + 9, 0xFFFFFF);
            else LedDraw.icon(LedArt.IDS[i], x + 1, y + 1, CELL - 3);
        }
        GL11.glColor4f(1F, 1F, 1F, 1F);
        super.drawScreen(mouseX, mouseY, partial);
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
        if (!cancelled) TxTollSigns.network.sendToServer(new MessageSetBlankout(tile, setup.write()));
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
