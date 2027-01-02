package com.txtollsigns;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.resources.I18n;

import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

/**
 * Guide sign editor: a live preview you can drag pieces around on, with toolbars underneath. Pickers (fonts, route
 * shields, arrows, tabs, logos, colors) are pages of the same screen.
 */
public class GuiGuide extends GuiScreen {

    private static final int EDIT = 0, FONTS = 1, SHIELDS = 2, ARROWS = 3, TABS = 4, LOGOS = 5, COLORS = 6, SIZES = 7;
    private static final String[] TITLES = { "Guide Sign", "Road Geek Selector", "Route Shield Gallery", "Arrows",
        "Tabs and Plates", "Tag Logos", "Colors", "Sign Setup" };

    /** name, text, fill, lettering, width, height, where (0 = tab above the panel, 1 = strip along the bottom, 2 = middle) */
    private static final Object[][] PRESETS = {
        { "Exit Tab", "EXIT {exit}", GuideData.GREEN, GuideData.WHITE, 110, 34, 0 },
        { "Exit # Left", "EXIT {exit} LEFT", GuideData.GREEN, GuideData.WHITE, 170, 34, 0 },
        { "Left Exit Tab", "LEFT EXIT {exit}", GuideData.YELLOW, GuideData.BLACK, 140, 34, 0 },
        { "Exit Only Strip", "EXIT      ONLY", GuideData.YELLOW, GuideData.BLACK, 0, 44, 1 },
        { "Pay Toll", "PAY TOLL", GuideData.WHITE, GuideData.BLACK, 160, 32, 0 },
        { "Free Exit", "FREE EXIT", GuideData.YELLOW, GuideData.BLACK, 110, 26, 0 },
        { "Toll Road", "TOLL ROAD", GuideData.YELLOW, GuideData.BLACK, 0, 40, 0 },
        { "Toll Price Tag", "{toll}", GuideData.WHITE, GuideData.BLACK, 80, 30, 2 },
        { "Only Plate", "ONLY", GuideData.WHITE, GuideData.BLACK, 90, 28, 2 },
        { "Blank Plate", "", GuideData.WHITE, GuideData.BLACK, 120, 60, 2 } };

    private final TileGuide tile;
    private final GuideData data = new GuideData();
    private final List<Styles.Style> shields = new ArrayList<Styles.Style>();
    private final String toll;

    private int page, scroll, row, column, font = 5;
    private GuideData.Element selected;
    private boolean colorsFill, dragging, swapping, textMode;
    private float dragX, dragY;
    private GuiTextField field, widthField, heightField, lengthField, exitField;
    // Where the preview is on screen.
    private float originX, originY, scale;

    public GuiGuide(TileGuide tile) {
        this.tile = tile;
        data.read(tile.data.write());
        toll = Power.toll(tile.getWorldObj(), tile.xCoord, tile.yCoord, tile.zCoord);
        for (String group : Styles.GROUPS) {
            shields.addAll(Styles.group(group));
        }
    }

    // ---- layout

    @Override
    public void initGui() {
        Keyboard.enableRepeatEvents(true);
        buttonList.clear();
        field = null;
        if (page == SIZES) {
            widthField = number(height / 2 - 52, String.valueOf(data.width), 2);
            heightField = number(height / 2 - 28, String.valueOf(data.height), 2);
            lengthField = number(height / 2 - 4, String.valueOf(data.length), 1);
            exitField = number(height / 2 + 20, data.exit, 6);
            row(height - 22, new int[] { 91 }, new String[] { "Back" });
            return;
        }
        if (page != EDIT) {
            row(height - 22, new int[] { 90, 91, 92 }, new String[] { "< Page", "Back", "Page >" });
            return;
        }
        row(
            height - 80,
            new int[] { 1, 2, 3, 4, 5, 6 },
            new String[] { "+ Text", "+ Route", "+ Arrow", "+ Tab", "+ Logo", "+ Line" });
        row(
            height - 60,
            new int[] { 10, 14, 18, 15, 16 },
            new String[] { data.width + "x" + data.height + "x" + data.length + " / Exit",
                "Side x" + data.columns[row], "Stack x" + data.rows, data.rigidBack ? "Rigid" : "Flat",
                "Lamp " + data.beacons });

        GuideData.Element e = selected;
        if (e == null) {
            textMode = false;
            List<int[]> ids = new ArrayList<int[]>();
            List<String> labels = new ArrayList<String>();
            add(ids, labels, 20, GuideData.COLOR_NAMES[data.colors[row * GuideData.MAX_COLUMNS + column]]);
            add(ids, labels, 39, "Corner: " + GuideData.CORNER_NAMES[data.corners]);
            add(ids, labels, 40, "Edge: " + GuideData.EDGE_NAMES[data.edge]);
            if (data.rows > 1) {
                add(ids, labels, 41, "Taller");
                add(ids, labels, 42, "Shorter");
            }
            buttons(height - 40, ids, labels);
        } else {
            if (e.hasText()) {
                // On its own line, so the buttons below keep their full width.
                field = new GuiTextField(fontRendererObj, 5, height - 99, width - 10, 16);
                field.setMaxStringLength(GuideData.MAX_TEXT);
                field.setText(e.text);
                field.setFocused(true);
            } else {
                textMode = false;
            }
            List<int[]> ids = new ArrayList<int[]>();
            List<String> labels = new ArrayList<String>();
            boolean logo = e.type == GuideData.SHIELD && Styles.canBox(Styles.byId(e.ref));
            if (logo) {
                textMode = false;
                add(ids, labels, 21, "Size -");
                add(ids, labels, 22, "Size +");
                add(ids, labels, 43, "White box: " + (e.ref.endsWith(Styles.BOX) ? "On" : "Off"));
                add(ids, labels, 29, "Delete");
            } else if (textMode) {
                add(ids, labels, 26, "Font");
                add(ids, labels, 34, "A -");
                add(ids, labels, 35, "A +");
                add(ids, labels, 36, "Narrow");
                add(ids, labels, 37, "Wide");
                add(ids, labels, 38, "Reset");
                add(ids, labels, 33, "Back");
            } else {
                add(ids, labels, 21, "Size -");
                add(ids, labels, 22, "Size +");
                if (e.type == GuideData.PLATE || e.type == GuideData.LINE) {
                    add(ids, labels, 23, "W -");
                    add(ids, labels, 24, "W +");
                }
                if (e.type == GuideData.ARROW) add(ids, labels, 25, "Turn");
                if (e.hasText()) add(ids, labels, 33, "Text..");
                if (e.type != GuideData.LOGO) add(ids, labels, 27, "Color");
                if (e.type == GuideData.PLATE) {
                    add(ids, labels, 28, "Fill");
                    add(ids, labels, 31, "Swap");
                }
                if (e.type == GuideData.SHIELD) add(ids, labels, 32, "Shield");
                add(ids, labels, 29, "Delete");
            }
            buttons(height - 40, ids, labels);
        }
        row(height - 20, new int[] { 30 }, new String[] { I18n.format("gui.done") });
    }

    private static void add(List<int[]> ids, List<String> labels, int id, String label) {
        ids.add(new int[] { id });
        labels.add(label);
    }

    private void buttons(int y, List<int[]> ids, List<String> labels) {
        int[] a = new int[ids.size()];
        for (int i = 0; i < a.length; i++) {
            a[i] = ids.get(i)[0];
        }
        row(y, a, labels.toArray(new String[labels.size()]));
    }

    private void row(int y, int[] ids, String[] labels) {
        row(4, y, ids, labels);
    }

    @SuppressWarnings("unchecked")
    private void row(int left, int y, int[] ids, String[] labels) {
        float each = (width - 4 - left) / (float) ids.length;
        for (int i = 0; i < ids.length; i++) {
            buttonList.add(new GuiButton(ids[i], left + (int) (i * each), y, (int) each - 1, 18, labels[i]));
        }
    }

    // ---- actions

    @Override
    protected void actionPerformed(GuiButton button) {
        int id = button.id;
        GuideData.Element e = selected;
        float pw = data.width * GuideData.UNIT, ph = data.height * GuideData.UNIT;
        if (id >= 90) {
            if (id == 91) page = EDIT;
            else scroll = Math.max(0, Math.min(pages() - 1, scroll + (id == 90 ? -1 : 1)));
        } else if (id == 1) {
            GuideData.Element t = create(GuideData.TEXT, 28);
            if (t != null) t.text = "Text";
        } else if (id >= 2 && id <= 5) {
            open(id == 2 ? SHIELDS : id == 3 ? ARROWS : id == 4 ? TABS : LOGOS);
        } else if (id == 6) {
            GuideData.Element t = create(GuideData.LINE, 4);
            if (t != null) t.w = data.section(row, column)[2] * 0.8F;
        } else if (id == 10) {
            open(SIZES);
        } else if (id == 14) {
            data.columns[row] = data.columns[row] % GuideData.MAX_COLUMNS + 1;
            column = 0;
        } else if (id == 15) {
            data.rigidBack = !data.rigidBack;
        } else if (id == 16) {
            data.beacons = (data.beacons + 1) % 3;
        } else if (id == 18) {
            data.rows = data.rows % GuideData.MAX_ROWS + 1;
            row = column = 0;
        } else if (id == 39) {
            data.corners = (data.corners + 1) % GuideData.CORNER_NAMES.length;
        } else if (id == 40) {
            data.edge = (data.edge + 1) % GuideData.EDGE_NAMES.length;
        } else if (id == 41 || id == 42) {
            data.rowSizes[row] = GuideData.clamp(data.rowSizes[row] * (id == 41 ? 1.15F : 1F / 1.15F), 0.4F, 3F);
        } else if (id == 20 || id == 27 || id == 28) {
            colorsFill = id == 28;
            open(COLORS);
        } else if (e != null && (id == 21 || id == 22)) {
            float f = id == 21 ? 1F / 1.15F : 1.15F;
            e.h = GuideData.clamp(e.h * f, 4, 6 * GuideData.UNIT);
        } else if (e != null && (id == 23 || id == 24)) {
            e.w = GuideData.clamp(e.w + (id == 23 ? -12 : 12), 8, pw);
        } else if (e != null && id == 25) {
            e.rot = (e.rot + 1) % 8;
        } else if (id == 26) {
            open(FONTS);
        } else if (e != null && id == 29) {
            data.elements.remove(e);
            selected = null;
        } else if (e != null && id == 31) {
            int fill = e.bg;
            e.bg = e.color;
            e.color = fill;
        } else if (e != null && id == 32) {
            open(SHIELDS);
            swapping = true;
        } else if (id == 33) {
            textMode = !textMode;
        } else if (e != null && (id == 34 || id == 35)) {
            // A free text has no box, so its size is the letter size.
            float f = id == 34 ? 1F / 1.1F : 1.1F;
            if (e.type == GuideData.TEXT) e.h = GuideData.clamp(e.h * f, 4, 6 * GuideData.UNIT);
            else e.textSize = GuideData.clamp(e.textSize * f, 0.3F, 2.5F);
        } else if (e != null && (id == 36 || id == 37)) {
            e.stretch = GuideData.clamp(e.stretch + (id == 36 ? -0.05F : 0.05F), 0.5F, 1.8F);
        } else if (e != null && id == 38) {
            e.tx = e.ty = 0F;
            e.textSize = e.stretch = 1F;
        } else if (e != null && id == 43) {
            e.ref = e.ref.endsWith(Styles.BOX) ? Styles.baseId(e.ref) : e.ref + Styles.BOX;
        } else if (id == 30) {
            mc.displayGuiScreen(null);
            return;
        }
        // Keep pieces on the sign after it shrinks.
        for (GuideData.Element el : data.elements) {
            el.x = GuideData.clamp(el.x, 0, data.width * GuideData.UNIT);
            el.y = Math.min(el.y, Math.max(ph, data.height * GuideData.UNIT));
        }
        initGui();
    }

    private GuiTextField number(int y, String value, int limit) {
        GuiTextField f = new GuiTextField(fontRendererObj, width / 2, y, 60, 18);
        f.setMaxStringLength(limit);
        f.setText(value);
        return f;
    }

    private GuiTextField[] setupFields() {
        return new GuiTextField[] { widthField, heightField, lengthField, exitField };
    }

    /** Takes the typed values, keeping the old size while a box is empty or out of range. */
    private void readSizes() {
        data.width = parse(widthField.getText(), 2, 16, data.width);
        data.height = parse(heightField.getText(), 1, 10, data.height);
        data.length = parse(lengthField.getText(), 1, 4, data.length);
        data.exit = GuideData.clean(exitField.getText());
        for (GuideData.Element e : data.elements) {
            e.x = GuideData.clamp(e.x, 0, data.width * GuideData.UNIT);
            e.y = Math.min(e.y, data.height * GuideData.UNIT);
        }
    }

    private static int parse(String text, int lo, int hi, int old) {
        try {
            int v = Integer.parseInt(text);
            return v >= lo && v <= hi ? v : old;
        } catch (NumberFormatException e) {
            return old;
        }
    }

    private void open(int next) {
        page = next;
        scroll = 0;
        swapping = false;
    }

    /** Adds a piece in the middle of the chosen section and selects it. */
    private GuideData.Element create(int type, float h) {
        if (data.elements.size() >= GuideData.MAX_ELEMENTS) return null;
        GuideData.Element e = new GuideData.Element();
        e.type = type;
        e.h = h;
        e.font = font;
        float[] s = data.section(row, column);
        e.x = s[0] + s[2] / 2F;
        e.y = s[1] + s[3] / 2F;
        // Start in a color that shows up on the section.
        int under = data.colors[row * GuideData.MAX_COLUMNS + column];
        e.color = under == GuideData.WHITE || under == GuideData.YELLOW ? GuideData.BLACK : GuideData.WHITE;
        data.elements.add(e);
        selected = e;
        return e;
    }

    // ---- pickers

    private int count() {
        switch (page) {
            case FONTS:
                return Styles.FONTS.length;
            case SHIELDS:
                return shields.size();
            case ARROWS:
                return GuideData.ARROW_NAMES.length;
            case TABS:
                return PRESETS.length;
            case LOGOS:
                return GuideData.LOGO_NAMES.length;
            default:
                return GuideData.COLORS.length;
        }
    }

    private int across() {
        return page == SHIELDS ? Math.max(5, width / 56) : page == FONTS ? 4 : page == TABS || page == COLORS ? 2 : 3;
    }

    private int down() {
        return page == SHIELDS ? Math.max(3, (height - 46) / 56) : (count() + across() - 1) / across();
    }

    private int pages() {
        return Math.max(1, (count() + across() * down() - 1) / (across() * down()));
    }

    private float cellW() {
        return (width - 8) / (float) across();
    }

    private float cellH() {
        return Math.min(60F, (height - 46) / (float) down());
    }

    private void drawPicker(int mouseX, int mouseY) {
        float cw = cellW(), ch = cellH();
        int per = across() * down();
        for (int k = 0; k < per && scroll * per + k < count(); k++) {
            int i = scroll * per + k;
            float x = 4 + k % across() * cw, y = 18 + k / across() * ch;
            boolean over = mouseX >= x && mouseX < x + cw && mouseY >= y && mouseY < y + ch;
            drawRect((int) x, (int) y, (int) (x + cw) - 1, (int) (y + ch) - 1, over ? 0xA0606060 : 0x60404040);
            float mx = x + cw / 2F, my = y + ch / 2F;
            GL11.glColor4f(1F, 1F, 1F, 1F);
            GL11.glEnable(GL11.GL_BLEND);
            if (page == FONTS) {
                drawCenteredString(fontRendererObj, Styles.FONT_NAMES[i], (int) mx, (int) y + 3, 0xFFFF55);
                GuideDraw.lettering("Exit 35E", i, 0xFFFFFF, mx, y + ch * 0.68F, cw - 8, Math.min(14F, ch * 0.4F));
            } else if (page == SHIELDS) {
                Styles.Style s = shields.get(i);
                float f = Math.min((cw - 6) / s.width, (ch - 6) / s.height);
                GuideDraw.image("signs/" + s.id, mx - s.width * f / 2F, my - s.height * f / 2F, s.width * f,
                    s.height * f, 0xFFFFFF);
            } else if (page == ARROWS) {
                float a = Math.min(cw, ch) - 6;
                GuideDraw.image("guide/arrow_" + i, mx - a / 2F, my - a / 2F, a, a, 0xFFFFFF);
            } else if (page == LOGOS) {
                float a = Math.min(cw, ch) - 6;
                GuideDraw.image("guide/logo_" + i, mx - a / 2F, my - a / 2F, a, a, 0xFFFFFF);
            } else if (page == TABS) {
                GuideDraw.panel(x + 4, y + 2, cw - 8, ch - 5, (Integer) PRESETS[i][2], true);
                GuideDraw.lettering((String) PRESETS[i][0], 5, GuideData.COLORS[(Integer) PRESETS[i][3]], mx, my,
                    cw - 18, Math.min(10F, ch * 0.4F));
            } else {
                GuideDraw.round(x + 3, y + 2, ch * 1.4F, ch - 5, 2, GuideData.COLORS[i]);
                drawString(fontRendererObj, GuideData.COLOR_NAMES[i], (int) (x + ch * 1.4F) + 8, (int) my - 4,
                    0xFFFFFF);
            }
        }
    }

    private void pick(int i) {
        GuideData.Element e = selected;
        if (page == FONTS) {
            font = i;
            if (e != null) e.font = i;
        } else if (page == SHIELDS && swapping && e != null) {
            e.ref = shields.get(i).id;
        } else if (page == SHIELDS) {
            GuideData.Element s = create(GuideData.SHIELD, 72);
            if (s != null) s.ref = shields.get(i).id;
        } else if (page == ARROWS) {
            GuideData.Element a = create(GuideData.ARROW, 48);
            if (a != null) a.ref = String.valueOf(i);
        } else if (page == LOGOS) {
            GuideData.Element l = create(GuideData.LOGO, 56);
            if (l != null) l.ref = String.valueOf(i);
        } else if (page == TABS) {
            preset(PRESETS[i]);
        } else if (e == null) {
            data.colors[row * GuideData.MAX_COLUMNS + column] = i;
        } else if (colorsFill) {
            e.bg = i;
        } else {
            e.color = i;
            e.recolored = true;
        }
        page = EDIT;
        initGui();
    }

    private void preset(Object[] p) {
        GuideData.Element e = create(GuideData.PLATE, (Integer) p[5]);
        if (e == null) return;
        int where = (Integer) p[6];
        // Tabs belong to the top row, strips to the bottom one, everything else to the chosen section.
        int r = where == 0 ? 0 : where == 1 ? data.rows - 1 : row;
        int c = Math.min(column, data.columns[r] - 1);
        float[] s = data.section(r, c);
        float cw = s[2];
        e.x = s[0] + cw / 2F;
        e.text = (String) p[1];
        e.bg = (Integer) p[2];
        e.color = (Integer) p[3];
        int w = (Integer) p[4];
        e.w = w == 0 ? cw - 4 : Math.min(w, cw);
        if (where == 0) {
            e.y = -e.h / 2F;
            // Tabs line up with the right edge of their section, left exit tabs with the left.
            if (w != 0) e.x = "Left Exit Tab".equals(p[0]) ? s[0] + e.w / 2F : s[0] + cw - e.w / 2F;
        } else if (where == 1) {
            e.y = data.height * GuideData.UNIT - e.h / 2F - 4;
            GuideData.Element arrow = create(GuideData.ARROW, 32);
            if (arrow != null) {
                arrow.ref = "1";
                arrow.color = GuideData.BLACK;
                arrow.y = e.y;
                selected = e;
            }
        }
    }

    // ---- mouse and keys

    @Override
    protected void mouseClicked(int x, int y, int button) {
        super.mouseClicked(x, y, button);
        if (button != 0) return;
        if (page == SIZES) {
            for (GuiTextField f : setupFields()) {
                f.mouseClicked(x, y, button);
            }
            return;
        }
        if (page != EDIT) {
            if (y < 18 || y >= height - 24 || x < 4) return;
            int col = (int) ((x - 4) / cellW()), line = (int) ((y - 18) / cellH());
            if (col >= across() || line >= down()) return;
            int i = scroll * across() * down() + line * across() + col;
            if (i < count()) pick(i);
            return;
        }
        if (field != null) field.mouseClicked(x, y, button);
        if (y >= height - 102 || y < 14) return;
        GuideDraw.exit = data.exit;
        float sx = (x - originX) / scale, sy = (y - originY) / scale;
        // The piece on top wins.
        GuideData.Element found = null;
        for (int i = data.elements.size() - 1; i >= 0 && found == null; i--) {
            float[] b = GuideDraw.bounds(data.elements.get(i), toll);
            if (sx >= b[0] - 2 && sx <= b[2] + 2 && sy >= b[1] - 2 && sy <= b[3] + 2) found = data.elements.get(i);
        }
        if (textMode && selected != null && selected.type != GuideData.TEXT && found == selected) {
            dragging = true;
            dragX = selected.tx * selected.h - sx;
            dragY = selected.ty * selected.h - sy;
            return;
        }
        selected = found;
        if (found != null) {
            dragging = true;
            dragX = found.x - sx;
            dragY = found.y - sy;
        } else {
            int[] at = data.sectionAt(sx, sy);
            if (at != null) {
                row = at[0];
                column = at[1];
            }
        }
        initGui();
    }

    @Override
    protected void mouseClickMove(int x, int y, int button, long held) {
        if (!dragging || selected == null || page != EDIT) return;
        float pw = data.width * GuideData.UNIT;
        float nx = (x - originX) / scale + dragX, ny = (y - originY) / scale + dragY;
        if (textMode && selected.type != GuideData.TEXT) {
            selected.tx = GuideData.clamp(nx / selected.h, -2F, 2F);
            selected.ty = GuideData.clamp(ny / selected.h, -1F, 1F);
            // Snap back to the middle.
            if (Math.abs(selected.tx) < 0.03F) selected.tx = 0F;
            if (Math.abs(selected.ty) < 0.03F) selected.ty = 0F;
            return;
        }
        // Snap to the middle of a section.
        for (int r = 0; r < data.rows; r++) {
            for (int c = 0; c < data.columns[r]; c++) {
                float[] s = data.section(r, c);
                float mx = s[0] + s[2] / 2F, my = s[1] + s[3] / 2F;
                if (ny >= s[1] && ny < s[1] + s[3] && Math.abs(nx - mx) < 5) nx = mx;
                if (nx >= s[0] && nx < s[0] + s[2] && Math.abs(ny - my) < 5) ny = my;
            }
        }
        selected.x = GuideData.clamp(nx, 0, pw);
        selected.y = GuideData.clamp(ny, -96, data.height * GuideData.UNIT);
    }

    @Override
    protected void mouseMovedOrUp(int x, int y, int button) {
        super.mouseMovedOrUp(x, y, button);
        if (button == 0) dragging = false;
    }

    @Override
    protected void keyTyped(char c, int key) {
        if (key == Keyboard.KEY_ESCAPE) {
            if (page != EDIT) {
                page = EDIT;
                initGui();
            } else {
                mc.displayGuiScreen(null);
            }
        } else if (page == SIZES) {
            // The sizes take digits only; an exit number can be like 252B.
            if (c >= 32 && !Character.isDigit(c) && !exitField.isFocused()) return;
            for (GuiTextField f : setupFields()) {
                f.textboxKeyTyped(c, key);
            }
            // Sizes apply as you type; the boxes keep what was typed.
            readSizes();
        } else if (page == EDIT && field != null && selected != null) {
            field.textboxKeyTyped(c, key);
            selected.text = GuideData.clean(field.getText());
        }
    }

    @Override
    public void updateScreen() {
        if (field != null) field.updateCursorCounter();
        if (page == SIZES) {
            for (GuiTextField f : setupFields()) {
                f.updateCursorCounter();
            }
        }
    }

    /** Closing by any route saves the sign. */
    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
        TxTollSigns.network
            .sendToServer(new MessageSetGuide(tile.xCoord, tile.yCoord, tile.zCoord, data.write()));
    }

    // ---- drawing

    @Override
    public void drawScreen(int mouseX, int mouseY, float partial) {
        drawDefaultBackground();
        drawCenteredString(fontRendererObj, TITLES[page], width / 2, 5, 0xFFFFFF);
        if (page == SIZES) {
            String[] names = { "Width (2-16)", "Height (1-10)", "Length (1-4)", "Exit number" };
            for (int k = 0; k < names.length; k++) {
                drawString(fontRendererObj, names[k], width / 2 - 90, height / 2 - 47 + k * 24, 0xFFFFFF);
                setupFields()[k].drawTextBox();
            }
        } else if (page != EDIT) {
            drawPicker(mouseX, mouseY);
        } else {
            float pw = data.width * GuideData.UNIT, ph = data.height * GuideData.UNIT;
            // Leave room above the panel for tabs.
            float headroom = 48F, areaH = height - 102 - 16;
            scale = Math.min((width - 16) / pw, areaH / (ph + headroom));
            originX = (width - pw * scale) / 2F;
            originY = 16 + (areaH - (ph + headroom) * scale) / 2F + headroom * scale;
            GL11.glPushMatrix();
            GL11.glTranslatef(originX, originY, 0F);
            GL11.glScalef(scale, scale, 1F);
            GuideDraw.sign(data, toll);
            GL11.glPopMatrix();
            if (selected == null && (data.rows > 1 || data.columns[0] > 1)) {
                float[] s = data.section(row, column);
                outline(s[0], s[1], s[0] + s[2], s[1] + s[3], 0);
            }
            if (selected != null) {
                float[] b = GuideDraw.bounds(selected, toll);
                outline(b[0], b[1], b[2], b[3], 2);
            }
            if (field != null) field.drawTextBox();
        }
        GL11.glColor4f(1F, 1F, 1F, 1F);
        super.drawScreen(mouseX, mouseY, partial);
    }

    private void outline(float left, float top, float right, float bottom, int grow) {
        int x0 = (int) (originX + left * scale) - grow, y0 = (int) (originY + top * scale) - grow;
        int x1 = (int) (originX + right * scale) + grow, y1 = (int) (originY + bottom * scale) + grow;
        drawHorizontalLine(x0, x1, y0, 0xFFFF00FF);
        drawHorizontalLine(x0, x1, y1, 0xFFFF00FF);
        drawVerticalLine(x0, y0, y1, 0xFFFF00FF);
        drawVerticalLine(x1, y0, y1, 0xFFFF00FF);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
