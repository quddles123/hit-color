package dev.custom.hitcolor;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Colour picker: saturation/brightness square, hue bar, strength bar and hex field. */
public final class HitColorScreen extends Screen {
    private static final int W = 260, H = 202;
    private static final int SQ_W = 110, SQ_H = 90, HUE_W = 12, SIDE_W = 100;

    private enum Drag { NONE, SQUARE, HUE, STRENGTH }

    private final Screen parent;
    private boolean editingArmor;
    private float hue, sat, val;
    private Drag drag = Drag.NONE;

    private int left, top, sqX, sqY, hueX, sideX, barY;
    private Button bodyTab, armorTab, toggle;
    private EditBox hex;
    private boolean syncingHex;

    public HitColorScreen(Screen parent) {
        super(Component.literal("Custom HitColor"));
        this.parent = parent;
    }

    private HitColorConfig.Target target() {
        HitColorConfig cfg = HitColorConfig.get();
        return editingArmor ? cfg.armor : cfg.body;
    }

    @Override
    protected void init() {
        left = (width - W) / 2;
        top = (height - H) / 2;
        sqX = left + 10;
        sqY = top + 70;
        hueX = sqX + SQ_W + 8;
        sideX = hueX + HUE_W + 10;
        barY = sqY + 56;

        bodyTab = addRenderableWidget(Button.builder(Component.literal("Player / mobs"), b -> select(false))
                .bounds(left + 10, top + 20, 118, 20).build());
        armorTab = addRenderableWidget(Button.builder(Component.literal("Armor"), b -> select(true))
                .bounds(left + 132, top + 20, 118, 20).build());
        toggle = addRenderableWidget(Button.builder(Component.empty(), b -> {
            target().enabled = !target().enabled;
            changed();
            refreshButtons();
        }).bounds(left + 10, top + 44, W - 20, 20).build());

        hex = new EditBox(font, sideX, sqY + 22, SIDE_W, 18, Component.literal("Hex colour"));
        hex.setMaxLength(7);
        hex.setResponder(this::hexTyped);
        addRenderableWidget(hex);

        addRenderableWidget(Button.builder(Component.literal("Copy to other"), b -> {
            HitColorConfig cfg = HitColorConfig.get();
            HitColorConfig.Target other = editingArmor ? cfg.body : cfg.armor;
            other.rgb = target().rgb;
            other.strength = target().strength;
            changed();
        }).bounds(left + 10, top + H - 28, 90, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Reset"), b -> {
            target().rgb = 0xFF0000;
            target().strength = 0.3f; // vanilla strength
            changed();
            load();
        }).bounds(left + 104, top + H - 28, 60, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(left + W - 90, top + H - 28, 80, 20).build());

        select(editingArmor);
    }

    private void select(boolean armor) {
        editingArmor = armor;
        load();
        refreshButtons();
    }

    private void refreshButtons() {
        bodyTab.active = editingArmor;
        armorTab.active = !editingArmor;
        String name = editingArmor ? "Armor colour: " : "Player / mob colour: ";
        String off = editingArmor ? "OFF (armor doesn't flash)" : "OFF (vanilla red)";
        toggle.setMessage(Component.literal(name + (target().enabled ? "ON" : off)));
    }

    /** Reads the current target's colour into the picker. */
    private void load() {
        int rgb = target().rgb;
        float r = ((rgb >> 16) & 255) / 255f, g = ((rgb >> 8) & 255) / 255f, b = (rgb & 255) / 255f;
        float max = Math.max(r, Math.max(g, b)), d = max - Math.min(r, Math.min(g, b));
        val = max;
        sat = max == 0 ? 0 : d / max;
        if (d == 0) hue = 0;
        else if (max == r) hue = (((g - b) / d + 6) % 6) / 6f;
        else if (max == g) hue = ((b - r) / d + 2) / 6f;
        else hue = ((r - g) / d + 4) / 6f;
        showHex();
    }

    private static int hsv(float h, float s, float v) {
        float x = (h % 1f) * 6f;
        float c = v * s, m = v - c, k = c * (1 - Math.abs(x % 2 - 1));
        float r = 0, g = 0, b = 0;
        switch ((int) x) {
            case 0 -> { r = c; g = k; }
            case 1 -> { r = k; g = c; }
            case 2 -> { g = c; b = k; }
            case 3 -> { g = k; b = c; }
            case 4 -> { r = k; b = c; }
            default -> { r = c; b = k; }
        }
        return (Math.round((r + m) * 255) << 16) | (Math.round((g + m) * 255) << 8) | Math.round((b + m) * 255);
    }

    private void showHex() {
        syncingHex = true;
        hex.setValue(String.format("#%06X", target().rgb));
        syncingHex = false;
    }

    private void hexTyped(String text) {
        if (syncingHex) return;
        String s = text.startsWith("#") ? text.substring(1) : text;
        if (!s.matches("[0-9a-fA-F]{6}")) return;
        target().rgb = Integer.parseInt(s, 16);
        changed();
        // Update the picker without rewriting the text being typed.
        String typed = hex.getValue();
        load();
        syncingHex = true;
        hex.setValue(typed);
        syncingHex = false;
    }

    private void changed() {
        OverlayColors.apply();
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private static float unit(double value) {
        return (float) Math.max(0, Math.min(1, value));
    }

    private void dragTo(double mx, double my) {
        if (drag == Drag.STRENGTH) {
            target().strength = unit((mx - sideX) / SIDE_W);
        } else {
            if (drag == Drag.SQUARE) {
                sat = unit((mx - sqX) / SQ_W);
                val = 1 - unit((my - sqY) / SQ_H);
            } else {
                hue = unit((my - sqY) / SQ_H) * 0.999f;
            }
            target().rgb = hsv(hue, sat, val);
            showHex();
        }
        changed();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        if (event.button() == 0) {
            if (inside(mx, my, sqX, sqY, SQ_W, SQ_H)) drag = Drag.SQUARE;
            else if (inside(mx, my, hueX, sqY, HUE_W, SQ_H)) drag = Drag.HUE;
            else if (inside(mx, my, sideX, barY, SIDE_W, 12)) drag = Drag.STRENGTH;
            if (drag != Drag.NONE) {
                dragTo(mx, my);
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (drag != Drag.NONE) {
            dragTo(event.x(), event.y());
            return true;
        }
        return super.mouseDragged(event, dx, dy);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        drag = Drag.NONE;
        return super.mouseReleased(event);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        g.fill(left, top, left + W, top + H, 0xE0101014);
        g.text(font, title, left + 10, top + 7, 0xFFFFFFFF, true);

        // Saturation (left to right) and brightness (top to bottom).
        for (int i = 0; i < SQ_W; i++) {
            int colour = 0xFF000000 | hsv(hue, i / (float) (SQ_W - 1), 1);
            g.fillGradient(sqX + i, sqY, sqX + i + 1, sqY + SQ_H, colour, 0xFF000000);
        }
        for (int i = 0; i < SQ_H; i++) {
            g.fill(hueX, sqY + i, hueX + HUE_W, sqY + i + 1, 0xFF000000 | hsv(i / (float) SQ_H, 1, 1));
        }
        int cx = sqX + Math.round(sat * (SQ_W - 1)), cy = sqY + Math.round((1 - val) * (SQ_H - 1));
        g.fill(cx - 3, cy - 3, cx + 3, cy + 3, 0xFF000000);
        g.fill(cx - 2, cy - 2, cx + 2, cy + 2, 0xFFFFFFFF);
        int hy = sqY + Math.round(hue * (SQ_H - 1));
        g.fill(hueX - 2, hy - 1, hueX + HUE_W + 2, hy + 1, 0xFFFFFFFF);

        // Preview: left is the picked colour, right is how it looks mixed over a grey surface.
        HitColorConfig.Target t = target();
        g.fill(sideX, sqY, sideX + SIDE_W / 2, sqY + 18, 0xFF000000 | t.rgb);
        g.fill(sideX + SIDE_W / 2, sqY, sideX + SIDE_W, sqY + 18, 0xFF9A9A9A);
        g.fill(sideX + SIDE_W / 2, sqY, sideX + SIDE_W, sqY + 18, (Math.round(t.strength * 255) << 24) | t.rgb);

        g.text(font, "Strength " + Math.round(t.strength * 100) + "%", sideX, barY - 11, 0xFFFFFFFF, true);
        g.fill(sideX, barY, sideX + SIDE_W, barY + 12, 0xFF303038);
        g.fill(sideX, barY, sideX + Math.round(t.strength * SIDE_W), barY + 12, 0xFF000000 | t.rgb);

        super.extractRenderState(g, mouseX, mouseY, delta);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void removed() {
        HitColorConfig.get().save();
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}
