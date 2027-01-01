package com.txtollsigns;

import com.txdotapi.Wired;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.nbt.NBTTagCompound;

import org.lwjgl.input.Keyboard;

/** The control box screen: how the wired traffic lights run, in seconds. */
public class GuiController extends GuiScreen {

    private final TileController tile;
    private final Timing timing = new Timing();
    private final GuiTextField[] fields = new GuiTextField[Timing.NAMES.length];
    private GuiTextField repeats;

    public GuiController(TileController tile) {
        this.tile = tile;
        timing.read(tile.timing.write());
    }

    private int top() {
        return 40;
    }

    private int rowHeight() {
        return Math.min(22, (height - 110) / (Timing.NAMES.length + 1));
    }

    @Override
    @SuppressWarnings("unchecked")
    public void initGui() {
        Keyboard.enableRepeatEvents(true);
        buttonList.clear();
        buttonList.add(new GuiButton(0, width / 2 - 80, 16, 160, 18, "Mode: " + Timing.MODES[timing.mode]));
        for (int i = 0; i < fields.length; i++) {
            fields[i] = new GuiTextField(fontRendererObj, width / 2 + 20, top() + i * rowHeight(), 50, rowHeight() - 4);
            fields[i].setMaxStringLength(3);
            fields[i].setText(String.valueOf(timing.active()[i]));
            fields[i].setEnabled(timing.mode == Timing.MANUAL);
        }
        repeats = new GuiTextField(
            fontRendererObj,
            width / 2 + 20,
            top() + fields.length * rowHeight(),
            50,
            rowHeight() - 4);
        repeats.setMaxStringLength(3);
        repeats.setText(String.valueOf(timing.repeat));
        buttonList.add(new GuiButton(1, width / 2 - 102, height - 22, 100, 18, "Toll price..."));
        buttonList.add(new GuiButton(2, width / 2 + 2, height - 22, 100, 18, "Done"));
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button.id == 0) {
            timing.mode = (timing.mode + 1) % Timing.MODES.length;
            initGui();
        } else {
            mc.displayGuiScreen(button.id == 1 ? new GuiPrice(tile) : null);
        }
    }

    @Override
    protected void mouseClicked(int x, int y, int button) {
        super.mouseClicked(x, y, button);
        repeats.mouseClicked(x, y, button);
        if (timing.mode != Timing.MANUAL) return;
        for (GuiTextField f : fields) {
            f.mouseClicked(x, y, button);
        }
    }

    @Override
    protected void keyTyped(char c, int key) {
        if (key == Keyboard.KEY_ESCAPE || key == Keyboard.KEY_RETURN) {
            mc.displayGuiScreen(null);
            return;
        }
        if (c >= 32 && !Character.isDigit(c)) return;
        if (repeats.isFocused()) {
            repeats.textboxKeyTyped(c, key);
            timing.repeat = repeats.getText()
                .isEmpty() ? 0 : Integer.parseInt(repeats.getText());
            return;
        }
        if (timing.mode != Timing.MANUAL) return;
        for (int i = 0; i < fields.length; i++) {
            if (!fields[i].isFocused()) continue;
            fields[i].textboxKeyTyped(c, key);
            try {
                timing.seconds[i] = Integer.parseInt(fields[i].getText());
            } catch (NumberFormatException e) {
                timing.seconds[i] = 0;
            }
        }
    }

    @Override
    public void updateScreen() {
        repeats.updateCursorCounter();
        for (GuiTextField f : fields) {
            f.updateCursorCounter();
        }
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
        NBTTagCompound tag = new NBTTagCompound();
        tag.setTag("timing", timing.write());
        TxTollSigns.network.sendToServer(new MessageSetGuide(tile.xCoord, tile.yCoord, tile.zCoord, tag));
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partial) {
        drawDefaultBackground();
        drawCenteredString(fontRendererObj, "Traffic Control Box", width / 2, 4, 0xFFFFFF);
        for (int i = 0; i < fields.length; i++) {
            drawString(fontRendererObj, Timing.NAMES[i] + " (s)", width / 2 - 90, top() + i * rowHeight() + 3, 0xFFFFFF);
            fields[i].drawTextBox();
        }
        drawString(fontRendererObj, "Repeats (0 = always)", width / 2 - 100, top() + fields.length * rowHeight() + 3, 0xFFFFFF);
        repeats.drawTextBox();
        tile.count();
        // A phase is red for as long as the other one takes, plus its own delay.
        int redA = timing.length(tile.arrows[1]) + timing.active()[2];
        int y = top() + (fields.length + 1) * rowHeight() + 2;
        drawCenteredString(fontRendererObj,
            "Wired lights: " + tile.lights[0] + " on A, " + tile.lights[1] + " on B", width / 2, y, 0xAAAAAA);
        drawCenteredString(fontRendererObj, "A shows red for " + redA + " s each cycle", width / 2, y + 11, 0xAAAAAA);
        super.drawScreen(mouseX, mouseY, partial);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
