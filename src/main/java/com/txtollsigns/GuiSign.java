package com.txtollsigns;

import java.util.List;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

/** Sign editor. The font selector is a second page of the same screen, so nothing is lost switching. */
public class GuiSign extends GuiScreen {

    private static final ResourceLocation PANEL = new ResourceLocation(TxTollSigns.ID, "textures/gui/editor.png");
    private static final int W = 247, H = 211;
    private static final String[] ALIGN = { "Bottom", "Middle", "Top" };

    private final TileSign tile;
    private final List<Styles.Style> styles;
    private int index, align, size, font, color;
    private String text;
    private boolean picking, dragging, boxed;
    private float tx, ty, textSize, stretch, dragX, dragY;
    /** Screen height of the previewed sign. */
    private float shownHeight = 64F;
    private GuiTextField field;
    private int left, top;

    public GuiSign(TileSign tile) {
        this.tile = tile;
        styles = Styles.group(tile.getStyle().group);
        index = styles.indexOf(Styles.byId(Styles.baseId(tile.getStyle().id)));
        boxed = tile.getStyle().id.endsWith(Styles.BOX);
        align = tile.align;
        size = tile.size;
        font = tile.getFont();
        color = tile.getColor();
        text = tile.getText();
        tx = tile.tx;
        ty = tile.ty;
        textSize = tile.textSize;
        stretch = tile.stretch;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void initGui() {
        Keyboard.enableRepeatEvents(true);
        buttonList.clear();
        left = (width - W) / 2;
        top = (height - H) / 2;
        field = new GuiTextField(fontRendererObj, left + 90, top + 125, 145, 18);
        field.setMaxStringLength(TileSign.MAX_TEXT);
        field.setText(text);
        field.setFocused(true);
        if (picking) {
            for (int i = 0; i < Styles.FONTS.length; i++) {
                buttonList.add(
                    new GuiButton(100 + i, left + 8 + (i / 10) * 117, top + 24 + (i % 10) * 17, 114, 16, ""));
            }
            buttonList.add(new GuiButton(6, left + 73, top + 195, 100, 14, "Back"));
            return;
        }
        if (Styles.canBox(styles.get(index))) {
            // Express toll shields only take a number and the white square around the logo.
            buttonList.add(new GuiButton(8, left + 8, top + 80, 134, 20, "White box: " + (boxed ? "On" : "Off")));
            buttonList.add(new GuiButton(7, left + 73, top + 180, 100, 20, I18n.format("gui.done")));
            return;
        }
        buttonList.add(new GuiButton(0, left + 8, top + 30, 20, 20, "<"));
        buttonList.add(new GuiButton(1, left + 122, top + 30, 20, 20, ">"));
        buttonList.add(new GuiButton(2, left + 8, top + 54, 134, 20, TileSign.COLOR_NAMES[color]));
        buttonList.add(new GuiButton(3, left + 8, top + 80, 66, 20, ALIGN[align]));
        buttonList.add(new GuiButton(4, left + 76, top + 80, 66, 20, "Size " + size + "x"));
        buttonList.add(new GuiButton(5, left + 10, top + 149, 226, 20, "Road Geek Selector: " + Styles.FONT_NAMES[font]));
        String[] adjust = { "A -", "A +", "Narrow", "Wide", "Reset" };
        for (int i = 0; i < adjust.length; i++) {
            buttonList.add(new GuiButton(10 + i, left + 8 + i * 46, top + 103, 45, 20, adjust[i]));
        }
        buttonList.add(new GuiButton(7, left + 73, top + 180, 100, 20, I18n.format("gui.done")));
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        text = field.getText();
        if (button.id >= 100) {
            font = button.id - 100;
            picking = false;
        } else if (button.id == 0 || button.id == 1) {
            index = (index + (button.id == 0 ? styles.size() - 1 : 1)) % styles.size();
        } else if (button.id == 10 || button.id == 11) {
            textSize = GuideData.clamp(textSize * (button.id == 10 ? 1F / 1.1F : 1.1F), 0.3F, 2.5F);
        } else if (button.id == 12 || button.id == 13) {
            stretch = GuideData.clamp(stretch + (button.id == 12 ? -0.05F : 0.05F), 0.5F, 1.8F);
        } else if (button.id == 14) {
            tx = ty = 0F;
            textSize = stretch = 1F;
        } else if (button.id == 8) {
            boxed = !boxed;
        } else if (button.id == 2) {
            color = (color + 1) % TileSign.COLORS.length;
        } else if (button.id == 3) {
            align = (align + 1) % 3;
        } else if (button.id == 4) {
            size = size % 3 + 1;
        } else if (button.id == 5) {
            picking = true;
        } else if (button.id == 6) {
            picking = false;
        } else if (button.id == 7) {
            mc.displayGuiScreen(null);
            return;
        }
        initGui();
    }

    @Override
    protected void keyTyped(char c, int key) {
        if (key == Keyboard.KEY_ESCAPE || key == Keyboard.KEY_RETURN) {
            mc.displayGuiScreen(null);
        } else if (!picking && styles.get(index).hasText()) {
            field.textboxKeyTyped(c, key);
            text = field.getText();
        }
    }

    @Override
    protected void mouseClicked(int x, int y, int button) {
        super.mouseClicked(x, y, button);
        if (picking) return;
        field.mouseClicked(x, y, button);
        // Drag the lettering around inside the preview box.
        if (button == 0 && x >= left + 150 && x < left + 240 && y >= top + 28 && y < top + 102) {
            dragging = true;
            dragX = tx * shownHeight - x;
            dragY = ty * shownHeight - y;
        }
    }

    @Override
    protected void mouseClickMove(int x, int y, int button, long held) {
        if (!dragging || picking) return;
        tx = GuideData.clamp((x + dragX) / shownHeight, -1F, 1F);
        ty = GuideData.clamp((y + dragY) / shownHeight, -1F, 1F);
    }

    @Override
    protected void mouseMovedOrUp(int x, int y, int button) {
        super.mouseMovedOrUp(x, y, button);
        if (button == 0) dragging = false;
    }

    @Override
    public void updateScreen() {
        field.updateCursorCounter();
    }

    /** The picked sign, in its boxed version when the switch is on. */
    private Styles.Style chosen() {
        Styles.Style s = styles.get(index);
        return boxed && Styles.canBox(s) ? Styles.byId(s.id + Styles.BOX) : s;
    }

    /** Closing the screen by any route saves the sign. */
    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
        TxTollSigns.network.sendToServer(
            new MessageSetSign(
                tile.xCoord,
                tile.yCoord,
                tile.zCoord,
                chosen().id,
                text,
                align,
                size,
                font,
                color,
                tx,
                ty,
                textSize,
                stretch));
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partial) {
        drawDefaultBackground();
        GL11.glColor4f(1F, 1F, 1F, 1F);
        mc.getTextureManager()
            .bindTexture(PANEL);
        drawTexturedModalRect(left, top, 0, 0, W, H);
        super.drawScreen(mouseX, mouseY, partial);

        if (picking) {
            drawCenteredString(fontRendererObj, "Road Geek Selector", left + W / 2, top + 8, 0xFFFFFF);
            for (int i = 0; i < Styles.FONTS.length; i++) {
                int x = left + 8 + (i / 10) * 117, y = top + 24 + (i % 10) * 17;
                drawString(fontRendererObj, Styles.FONT_NAMES[i], x + 4, y + 4, i == font ? 0xFFFF55 : 0xFFFFFF);
                lettering("35", i, 0xFFFFFF, x + 90, y + 4, 20, 8);
            }
            return;
        }

        Styles.Style s = styles.get(index);
        drawCenteredString(fontRendererObj, I18n.format("gui.txtollsigns.title"), left + W / 2, top + 8, 0xFFFFFF);
        String name = fontRendererObj.trimStringToWidth(I18n.format("sign.txtollsigns." + s.id), 90);
        drawCenteredString(fontRendererObj, name, left + 75, top + 36, 0xFFFF55);
        preview(chosen());
        if (s.hasText()) {
            drawString(fontRendererObj, "Sign number", left + 12, top + 130, 0xFFFFFF);
            field.drawTextBox();
        } else {
            drawCenteredString(fontRendererObj, "This sign has no number", left + W / 2, top + 130, 0xAAAAAA);
        }
    }

    /** The sign as it will look, inside the black display box. */
    private void preview(Styles.Style s) {
        float scale = Math.min(84F / s.width, 64F / s.height);
        float w = s.width * scale, h = s.height * scale;
        float x = left + 195 - w / 2F, y = top + 65 - h / 2F;
        shownHeight = h;
        GL11.glColor4f(1F, 1F, 1F, 1F);
        GL11.glEnable(GL11.GL_BLEND);
        mc.getTextureManager()
            .bindTexture(new ResourceLocation(TxTollSigns.ID, "textures/signs/" + s.id + ".png"));
        quad(x, y, x + w, y + h, 1F, 1F);
        if (s.hasText()) {
            int rgb = color == 0 ? s.color : TileSign.COLORS[color];
            GuideDraw.begin();
            GuideDraw.signText(s, text, font, rgb, x, y, w, h, tx, ty, textSize, stretch);
        }
    }

    /** Text centered in a box, using the separate glyph textures. */
    private void lettering(String value, int f, int rgb, float bx, float by, float bw, float bh) {
        String t = TileSign.clean(value);
        int total = -Styles.GLYPH_GAP;
        for (int i = 0; i < t.length(); i++) {
            total += Styles.GLYPH_WIDTHS[f][t.charAt(i) - 32] + Styles.GLYPH_GAP;
        }
        if (total <= 0) return;
        float scale = Math.min(bw / total, bh / Styles.CAP_HEIGHT);
        float x = bx + (bw - total * scale) / 2F;
        float y = by + (bh - Styles.CAP_HEIGHT * scale) / 2F - Styles.CAP_TOP * scale;
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glColor4f((rgb >> 16 & 255) / 255F, (rgb >> 8 & 255) / 255F, (rgb & 255) / 255F, 1F);
        for (int i = 0; i < t.length(); i++) {
            char c = t.charAt(i);
            int gw = Styles.GLYPH_WIDTHS[f][c - 32];
            if (c != ' ') {
                mc.getTextureManager()
                    .bindTexture(
                        com.txdotapi.Fonts.texture(f, c));
                quad(x, y, x + gw * scale, y + Styles.GLYPH_SIZE * scale, gw / (float) Styles.GLYPH_SIZE, 1F);
            }
            x += (gw + Styles.GLYPH_GAP) * scale;
        }
        GL11.glColor4f(1F, 1F, 1F, 1F);
    }

    private void quad(float x0, float y0, float x1, float y1, float u1, float v1) {
        Tessellator t = Tessellator.instance;
        t.startDrawingQuads();
        t.addVertexWithUV(x0, y1, zLevel, 0, v1);
        t.addVertexWithUV(x1, y1, zLevel, u1, v1);
        t.addVertexWithUV(x1, y0, zLevel, u1, 0);
        t.addVertexWithUV(x0, y0, zLevel, 0, 0);
        t.draw();
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
