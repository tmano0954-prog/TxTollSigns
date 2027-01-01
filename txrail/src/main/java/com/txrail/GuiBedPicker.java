package com.txrail;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

/** Every full block in the game, all colors, to lay the track bed with. Type to search, scroll to page. */
public class GuiBedPicker extends GuiScreen {

    private static final int COLUMNS = 16, ROWS = 8, CELL = 19;
    private static final RenderItem ITEMS = new RenderItem();

    private final GuiScreen back;
    private final TrackSpec spec;
    private final List<ItemStack> all = new ArrayList<ItemStack>(), shown = new ArrayList<ItemStack>();
    private GuiTextField search;
    private int page;

    public GuiBedPicker(GuiScreen back, TrackSpec spec) {
        this.back = back;
        this.spec = spec;
        for (Object o : Block.blockRegistry) {
            Block block = (Block) o;
            Item item = Item.getItemFromBlock(block);
            if (item == null || !block.renderAsNormalBlock()) continue;
            List<ItemStack> kinds = new ArrayList<ItemStack>();
            try {
                block.getSubBlocks(item, (CreativeTabs) null, kinds);
            } catch (RuntimeException e) {
                // A mod block that needs a real tab; offer its plain form.
                kinds.add(new ItemStack(item));
            }
            for (ItemStack stack : kinds) {
                if (stack.getItemDamage() >= 0 && stack.getItemDamage() < 16) all.add(stack);
            }
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public void initGui() {
        Keyboard.enableRepeatEvents(true);
        buttonList.clear();
        search = new GuiTextField(fontRendererObj, width / 2 - 70, 18, 140, 14);
        search.setFocused(true);
        int y = 42 + ROWS * CELL + 4;
        buttonList.add(new GuiButton(1, width / 2 - 152, y, 20, 18, "<"));
        buttonList.add(new GuiButton(2, width / 2 - 130, y, 20, 18, ">"));
        buttonList.add(new GuiButton(3, width / 2 - 104, y, 90, 18, "Ground below"));
        buttonList.add(new GuiButton(4, width / 2 - 12, y, 60, 18, "No bed"));
        buttonList.add(new GuiButton(5, width / 2 + 92, y, 60, 18, "Back"));
        filter("");
    }

    private void filter(String text) {
        shown.clear();
        for (ItemStack stack : all) {
            if (stack.getDisplayName()
                .toLowerCase()
                .contains(text.toLowerCase())) shown.add(stack);
        }
        page = 0;
    }

    private void turn(int by) {
        int pages = Math.max(1, (shown.size() + COLUMNS * ROWS - 1) / (COLUMNS * ROWS));
        page = (page + by + pages) % pages;
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        if (button.id == 1) turn(-1);
        else if (button.id == 2) turn(1);
        else {
            if (button.id == 3) spec.bed = "ground";
            if (button.id == 4) spec.bed = "none";
            mc.displayGuiScreen(back);
        }
    }

    @Override
    public void handleMouseInput() {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0) turn(wheel > 0 ? -1 : 1);
    }

    private int at(int x, int y) {
        int col = (x - (width / 2 - COLUMNS * CELL / 2)) / CELL, row = (y - 42) / CELL;
        if (x < width / 2 - COLUMNS * CELL / 2 || y < 42 || col >= COLUMNS || row >= ROWS) return -1;
        int i = page * COLUMNS * ROWS + row * COLUMNS + col;
        return i < shown.size() ? i : -1;
    }

    @Override
    protected void mouseClicked(int x, int y, int button) {
        super.mouseClicked(x, y, button);
        search.mouseClicked(x, y, button);
        int i = at(x, y);
        if (i < 0 || button != 0) return;
        ItemStack stack = shown.get(i);
        spec.bed = Block.blockRegistry.getNameForObject(Block.getBlockFromItem(stack.getItem()));
        spec.bedMeta = stack.getItemDamage();
        mc.displayGuiScreen(back);
    }

    @Override
    protected void keyTyped(char c, int key) {
        if (key == Keyboard.KEY_ESCAPE) {
            mc.displayGuiScreen(back);
            return;
        }
        if (search.textboxKeyTyped(c, key)) filter(search.getText());
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partial) {
        drawDefaultBackground();
        drawCenteredString(fontRendererObj, "Bed block: type to search (try \"clay\")", width / 2, 5, 0xFFFFFF);
        search.drawTextBox();
        super.drawScreen(mouseX, mouseY, partial);
        int left = width / 2 - COLUMNS * CELL / 2;
        RenderHelper.enableGUIStandardItemLighting();
        for (int i = 0; i < COLUMNS * ROWS && page * COLUMNS * ROWS + i < shown.size(); i++) {
            ITEMS.renderItemAndEffectIntoGUI(fontRendererObj, mc.getTextureManager(),
                shown.get(page * COLUMNS * ROWS + i), left + i % COLUMNS * CELL, 42 + i / COLUMNS * CELL);
        }
        RenderHelper.disableStandardItemLighting();
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        int i = at(mouseX, mouseY);
        if (i >= 0) renderToolTip(shown.get(i), mouseX, mouseY);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
