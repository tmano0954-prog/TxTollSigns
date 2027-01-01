package com.txrail;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

/** The track menu: every shape as its own button, length and curve boxes, and a live picture of the piece. */
public class GuiTrack extends GuiScreen {

    private static final int DONE = 100, GAUGE = 20, TIE = 21, CROSSING = 22, LEVEL = 23, WIDTH = 24, SNAP = 25,
        BED = 26, MINUS = 30, PLUS = 40;
    private static final String[] NUMBERS = { "Length", "Radius", "Degrees" };
    private static final int[] STEPS = { 1, 2, 5 };

    private final TrackSpec spec;
    private final GuiTextField[] fields = new GuiTextField[3];
    private boolean cancelled, picking;
    private static final RenderItem ITEMS = new RenderItem();

    public GuiTrack(TrackSpec spec) {
        this.spec = spec;
    }

    private int number(int i) {
        return i == 0 ? spec.length : i == 1 ? spec.radius : spec.angle;
    }

    private void set(int i, int value) {
        if (i == 0) spec.length = Math.max(2, Math.min(64, value));
        else if (i == 1) spec.radius = Math.max(6, Math.min(200, value));
        else spec.angle = Math.max(5, Math.min(180, value));
    }

    @Override
    @SuppressWarnings("unchecked")
    public void initGui() {
        picking = false;
        Keyboard.enableRepeatEvents(true);
        buttonList.clear();
        int left = width / 2 - 158;
        for (int i = 0; i < TrackSpec.TYPES.length; i++) {
            String name = i == 9 ? "Dead end" : i == 8 ? "Diamond" : TrackSpec.TYPES[i];
            add(i, left + i % 2 * 78, 14 + i / 2 * 17, 77, name);
        }
        for (int i = 0; i < 3; i++) {
            int y = 102 + i * 17;
            add(MINUS + i, left + 44, y, 20, "-");
            fields[i] = new GuiTextField(fontRendererObj, left + 68, y + 2, 50, 12);
            fields[i].setMaxStringLength(3);
            fields[i].setText(String.valueOf(number(i)));
            add(PLUS + i, left + 122, y, 20, "+");
        }
        add(GAUGE, left, 155, 77, "");
        add(TIE, left + 78, 155, 77, "");
        add(CROSSING, left, 172, 155, "");
        add(LEVEL, left, 189, 155, "");
        add(WIDTH, left, 206, 77, "");
        add(SNAP, left + 78, 206, 77, "");
        add(BED, left, 223, 155, "");
        add(DONE, left + 238, 223, 78, "Done");
        labels();
    }

    @SuppressWarnings("unchecked")
    private void add(int id, int x, int y, int w, String label) {
        buttonList.add(new GuiButton(id, x, y, w, 16, label));
    }

    private void labels() {
        for (Object o : buttonList) {
            GuiButton b = (GuiButton) o;
            if (b.id < TrackSpec.TYPES.length) b.packedFGColour = b.id == spec.type ? 0xFFFF55 : 0;
            else if (b.id == GAUGE) b.displayString = TrackSpec.GAUGE_NAMES[spec.gauge];
            else if (b.id == TIE) b.displayString = TrackSpec.TIES[spec.tie];
            else if (b.id == CROSSING) b.displayString = TrackSpec.CROSSINGS[spec.crossing];
            else if (b.id == LEVEL) b.displayString = spec.flush ? "Flush with road (no hump)" : "Raised on the ground";
            else if (b.id == WIDTH) b.displayString = "Bed width " + spec.bedWidth;
            else if (b.id == SNAP) b.displayString = "Snap 45: " + Option.onOff(spec.snap);
            else if (b.id == BED) b.displayString = "Bed: " + bedName();
        }
    }

    private String bedName() {
        if (spec.bed.equals("ground")) return "the ground below";
        if (spec.bed.equals("none")) return "none";
        ItemStack stack = bedStack();
        return stack == null ? spec.bed : stack.getDisplayName();
    }

    private ItemStack bedStack() {
        Block block = Block.getBlockFromName(spec.bed);
        Item item = block == null ? null : Item.getItemFromBlock(block);
        return item == null ? null : new ItemStack(item, 1, spec.bedMeta);
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        int id = button.id;
        if (id < TrackSpec.TYPES.length) spec.type = id;
        else if (id == GAUGE) spec.gauge = (spec.gauge + 1) % TrackSpec.GAUGES.length;
        else if (id == TIE) spec.tie = (spec.tie + 1) % TrackSpec.TIES.length;
        else if (id == CROSSING) spec.crossing = (spec.crossing + 1) % TrackSpec.CROSSINGS.length;
        else if (id == LEVEL) spec.flush = !spec.flush;
        else if (id == WIDTH) spec.bedWidth = spec.bedWidth >= 6 ? 2 : spec.bedWidth + 1;
        else if (id == SNAP) spec.snap = !spec.snap;
        else if (id == BED) {
            picking = true;
            mc.displayGuiScreen(new GuiBedPicker(this, spec));
            return;
        } else if (id == DONE) {
            mc.displayGuiScreen(null);
            return;
        } else {
            int i = id % 10;
            set(i, number(i) + (id >= PLUS ? STEPS[i] : -STEPS[i]));
            fields[i].setText(String.valueOf(number(i)));
        }
        labels();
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
        if (key == Keyboard.KEY_ESCAPE || key == Keyboard.KEY_RETURN) {
            cancelled = key == Keyboard.KEY_ESCAPE;
            mc.displayGuiScreen(null);
            return;
        }
        for (int i = 0; i < 3; i++) {
            if (!fields[i].isFocused()) continue;
            fields[i].textboxKeyTyped(c, key);
            try {
                set(i, Integer.parseInt(
                    fields[i].getText()
                        .trim()));
            } catch (NumberFormatException e) {
                // Half typed; keep the last good number.
            }
        }
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partial) {
        drawDefaultBackground();
        drawCenteredString(fontRendererObj, "Railroad Track", width / 2, 3, 0xFFFFFF);
        int left = width / 2 - 158;
        for (int i = 0; i < 3; i++) {
            drawString(fontRendererObj, NUMBERS[i], left, 106 + i * 17, 0xFFFFFF);
            fields[i].drawTextBox();
        }
        preview(left + 160, 14, left + 316, 220);
        super.drawScreen(mouseX, mouseY, partial);
        ItemStack bed = bedStack();
        if (bed != null) {
            RenderHelper.enableGUIStandardItemLighting();
            ITEMS.renderItemAndEffectIntoGUI(fontRendererObj, mc.getTextureManager(), bed, left + 160, 223);
            RenderHelper.disableStandardItemLighting();
        }
    }

    /** The piece seen from above, with you at the bottom looking up the screen. */
    private void preview(int x0, int y0, int x1, int y1) {
        drawRect(x0, y0, x1, y1, 0xFF3B4A32);
        TrackSpec s = TrackSpec.read(spec.write());
        s.x = s.z = s.heading = 0;
        TrackPath[] paths = s.paths();
        double lo = 0, hi = 0, near = 0, far = 1;
        for (TrackPath p : paths) {
            for (double d = 0; d <= p.length + 0.4D; d += 0.5D) {
                double[] a = p.at(Math.min(d, p.length));
                lo = Math.min(lo, a[0]);
                hi = Math.max(hi, a[0]);
                near = Math.min(near, a[1]);
                far = Math.max(far, a[1]);
            }
        }
        double scale = Math.min(12D, Math.min((x1 - x0 - 16) / (hi - lo + 4D), (y1 - y0 - 30) / (far - near + 2D)));
        double cx = (x0 + x1) / 2D + (lo + hi) / 2D * scale, cy = (y0 + y1) / 2D + (near + far) / 2D * scale - 5;
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        double gauge = TrackSpec.GAUGES[s.gauge], half = s.halfWidth();
        for (TrackPath p : paths) {
            strip(p, -half, half, s.crossing > 0 ? 0xAAA69B : 0x807A72, cx, cy, scale);
        }
        for (TrackPath p : paths) {
            for (double d = 0.3D; d < p.length; d += 0.9D) {
                double[] a = p.at(d), b = p.at(Math.min(p.length, d + 0.3D));
                band(a, b, -1.25D * gauge / 1.435D, 1.25D * gauge / 1.435D, 0x58402D, cx, cy, scale);
            }
            double rail = Math.max(0.08D, 1D / scale);
            strip(p, -gauge / 2 - rail / 2, -gauge / 2 + rail / 2, 0xE8E8EE, cx, cy, scale);
            strip(p, gauge / 2 - rail / 2, gauge / 2 + rail / 2, 0xE8E8EE, cx, cy, scale);
        }
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glColor4f(1F, 1F, 1F, 1F);
        drawCenteredString(fontRendererObj, "you are here", (int) cx, (int) Math.min(y1 - 10, cy + 3), 0xFFFF55);
        boolean curve = s.type >= 1 && s.type <= 7;
        String info = curve ? "R " + s.radius + ", " + s.angle + " deg" : s.length + " blocks";
        drawString(fontRendererObj, info, x0 + 3, y0 + 3, 0xFFFFFF);
    }

    private void strip(TrackPath p, double from, double to, int color, double cx, double cy, double scale) {
        for (double d = 0; d < p.length - 0.001D; d += 0.5D) {
            band(p.at(d), p.at(Math.min(p.length, d + 0.5D)), from, to, color, cx, cy, scale);
        }
    }

    /** One quad between two points of a path; left of travel is left on the screen. */
    private void band(double[] a, double[] b, double from, double to, int color, double cx, double cy, double scale) {
        Tessellator t = Tessellator.instance;
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glColor4f((color >> 16 & 255) / 255F, (color >> 8 & 255) / 255F, (color & 255) / 255F, 1F);
        t.startDrawingQuads();
        double[][] corners = { { from, 0 }, { from, 1 }, { to, 1 }, { to, 0 } };
        for (double[] c : corners) {
            double[] p = c[1] == 0 ? a : b;
            double x = p[0] + c[0] * Math.cos(p[2]), z = p[1] - c[0] * Math.sin(p[2]);
            t.addVertex(cx - x * scale, cy - z * scale, 0);
        }
        t.draw();
        GL11.glEnable(GL11.GL_CULL_FACE);
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
        if (picking || cancelled) return;
        TxRail.network.sendToServer(new MessageTrack(spec));
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
