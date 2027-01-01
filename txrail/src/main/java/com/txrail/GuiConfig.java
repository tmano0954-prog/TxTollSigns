package com.txrail;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;

import org.lwjgl.input.Keyboard;

/** The settings menu of any block: a button for each option and a box for each line of text. */
public class GuiConfig extends GuiScreen {

    private final Menu real;
    /** Edited here and sent on Done. */
    private final Menu copy;
    private final List<Option> options = new ArrayList<Option>();
    private GuiTextField[] fields;
    private boolean cancelled;

    public GuiConfig(Menu menu) {
        real = menu;
        copy = menu.editCopy();
        copy.options(options);
    }

    @Override
    @SuppressWarnings("unchecked")
    public void initGui() {
        Keyboard.enableRepeatEvents(true);
        buttonList.clear();
        for (int i = 0; i < options.size(); i++) {
            buttonList.add(new GuiButton(i, width / 2 - 154 + i % 2 * 155, 18 + i / 2 * 20, 153, 18,
                options.get(i)
                    .label()));
        }
        String[] texts = copy.texts();
        fields = new GuiTextField[texts.length];
        for (int i = 0; i < texts.length; i++) {
            fields[i] = new GuiTextField(fontRendererObj, width / 2 - 60, top() + i * 18, 190, 14);
            fields[i].setMaxStringLength(24);
            fields[i].setText(texts[i]);
        }
        buttonList.add(new GuiButton(100, width / 2 - 60, height - 22, 120, 18, "Done"));
    }

    /** Where the first text box goes, under the buttons. */
    private int top() {
        return 20 + (options.size() + 1) / 2 * 20;
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button.id == 100) {
            mc.displayGuiScreen(null);
            return;
        }
        options.get(button.id)
            .next();
        button.displayString = options.get(button.id)
            .label();
    }

    @Override
    protected void mouseClicked(int x, int y, int button) {
        super.mouseClicked(x, y, button);
        for (GuiTextField f : fields) {
            f.mouseClicked(x, y, button);
        }
    }

    @Override
    protected void keyTyped(char c, int key) {
        if (key == Keyboard.KEY_ESCAPE || key == Keyboard.KEY_RETURN) {
            cancelled = key == Keyboard.KEY_ESCAPE;
            mc.displayGuiScreen(null);
            return;
        }
        for (int i = 0; i < fields.length; i++) {
            if (!fields[i].isFocused()) continue;
            fields[i].textboxKeyTyped(c, key);
            copy.texts()[i] = fields[i].getText();
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partial) {
        drawDefaultBackground();
        drawCenteredString(fontRendererObj, copy.title(), width / 2, 5, 0xFFFFFF);
        for (int i = 0; i < fields.length; i++) {
            drawString(fontRendererObj, copy.textLabels()[i], width / 2 - 130, top() + i * 18 + 3, 0xFFFFFF);
            fields[i].drawTextBox();
        }
        super.drawScreen(mouseX, mouseY, partial);
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
        if (cancelled) return;
        real.done(copy);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
