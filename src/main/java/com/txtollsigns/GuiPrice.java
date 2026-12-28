package com.txtollsigns;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.resources.I18n;
import net.minecraft.nbt.NBTTagCompound;

import org.lwjgl.input.Keyboard;

/** Sets the toll price a cabinet sends to the guide signs near it. */
public class GuiPrice extends GuiScreen {

    private final TileController tile;
    private GuiTextField field;
    private String text;

    public GuiPrice(TileController tile) {
        this.tile = tile;
        text = tile.price;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void initGui() {
        Keyboard.enableRepeatEvents(true);
        buttonList.clear();
        field = new GuiTextField(fontRendererObj, width / 2 - 60, height / 2 - 10, 120, 20);
        field.setMaxStringLength(GuideData.MAX_TEXT);
        field.setText(text);
        field.setFocused(true);
        buttonList.add(new GuiButton(0, width / 2 - 50, height / 2 + 20, 100, 20, I18n.format("gui.done")));
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        mc.displayGuiScreen(null);
    }

    @Override
    protected void keyTyped(char c, int key) {
        if (key == Keyboard.KEY_ESCAPE || key == Keyboard.KEY_RETURN) {
            mc.displayGuiScreen(null);
        } else {
            field.textboxKeyTyped(c, key);
            text = field.getText();
        }
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
        NBTTagCompound tag = new NBTTagCompound();
        tag.setString("price", text);
        TxTollSigns.network.sendToServer(new MessageSetGuide(tile.xCoord, tile.yCoord, tile.zCoord, tag));
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partial) {
        drawDefaultBackground();
        drawCenteredString(fontRendererObj, "Toll price", width / 2, height / 2 - 26, 0xFFFFFF);
        field.drawTextBox();
        super.drawScreen(mouseX, mouseY, partial);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
