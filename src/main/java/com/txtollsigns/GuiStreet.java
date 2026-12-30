package com.txtollsigns;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.item.ItemStack;

import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

/** Street name editor, for a placed sign or the one in hand. */
public class GuiStreet extends GuiScreen {

    private static final String[] LABELS = { "Street name", "Abbreviation (Rd, Blvd)", "Left number",
        "Right number" };

    private final TileStreet tile;
    private final StreetSetup setup = new StreetSetup();
    private final int design;
    private final GuiTextField[] fields = new GuiTextField[4];
    private boolean cancelled;

    public GuiStreet(TileStreet tile) {
        this.tile = tile;
        setup.read(tile.setup.write());
        design = ((BlockStreet) tile.getBlockType()).design;
    }

    public GuiStreet(ItemStack held, int design) {
        tile = null;
        setup.read(StreetSetup.of(held).write());
        this.design = design;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void initGui() {
        Keyboard.enableRepeatEvents(true);
        buttonList.clear();
        String[] values = { setup.name, setup.suffix, setup.left, setup.right };
        for (int i = 0; i < 4; i++) {
            fields[i] = new GuiTextField(fontRendererObj, width / 2 - 20, 62 + i * 21, 140, 16);
            fields[i].setMaxStringLength(i == 0 ? StreetSetup.MAX_NAME : StreetSetup.MAX_SHORT);
            fields[i].setText(values[i]);
        }
        fields[0].setFocused(true);
        buttonList.add(new GuiButton(0, width / 2 - 122, height - 46, 120, 18, "Arrow: " + StreetSetup.ARROWS[setup.arrow]));
        buttonList.add(new GuiButton(1, width / 2 + 2, height - 46, 120, 18, StreetSetup.MOUNTS[setup.mount]));
        buttonList.add(new GuiButton(2, width / 2 - 60, height - 24, 120, 18, "Done"));
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button.id == 2) {
            mc.displayGuiScreen(null);
            return;
        }
        if (button.id == 0) setup.arrow = (setup.arrow + 1) % StreetSetup.ARROWS.length;
        else setup.mount = (setup.mount + 1) % StreetSetup.MOUNTS.length;
        initGui();
    }

    @Override
    protected void mouseClicked(int x, int y, int button) {
        super.mouseClicked(x, y, button);
        for (GuiTextField f : fields) {
            if (f != null) f.mouseClicked(x, y, button);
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
        for (int i = 0; i < 4; i++) {
            if (!fields[i].isFocused()) continue;
            if (key == Keyboard.KEY_TAB) {
                fields[i].setFocused(false);
                fields[(i + 1) % 4].setFocused(true);
                return;
            }
            fields[i].textboxKeyTyped(c, key);
        }
        setup.name = fields[0].getText();
        setup.suffix = fields[1].getText();
        setup.left = fields[2].getText();
        setup.right = fields[3].getText();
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
        drawCenteredString(fontRendererObj, "Street Name Sign", width / 2, 6, 0xFFFFFF);
        float w = StreetDraw.width(setup, design);
        float scale = Math.min(1.2F, (width - 16) / w);
        GL11.glPushMatrix();
        GL11.glTranslatef(width / 2F, 38F, 0F);
        GL11.glScalef(scale, scale, 1F);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        StreetDraw.face(setup, design);
        GL11.glPopMatrix();
        for (int i = 0; i < 4; i++) {
            drawString(fontRendererObj, LABELS[i], width / 2 - 150, 66 + i * 21, 0xFFFFFF);
            fields[i].drawTextBox();
        }
        super.drawScreen(mouseX, mouseY, partial);
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
        if (!cancelled) TxTollSigns.network.sendToServer(new MessageSetStreet(tile, setup.write()));
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
