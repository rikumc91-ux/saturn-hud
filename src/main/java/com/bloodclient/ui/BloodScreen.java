package com.bloodclient.ui;

import com.bloodclient.core.Theme;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Base screen: themed drawing helpers and click regions rebuilt every frame. */
abstract class BloodScreen extends Screen {
    private record Hit(int x, int y, int width, int height, Runnable action) {}

    protected final UiContext ui;
    private final Screen parent;
    private final List<Hit> hits = new ArrayList<>();

    BloodScreen(String title, UiContext ui, Screen parent) {
        super(Component.literal(title));
        this.ui = ui;
        this.parent = parent;
    }

    /** Draws this screen's content. Widgets are drawn on top afterwards. */
    protected abstract void draw(GuiGraphicsExtractor graphics, Theme theme, int mouseX, int mouseY);

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        hits.clear();
        draw(graphics, ui.theme(), mouseX, mouseY);
        super.extractRenderState(graphics, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (super.mouseClicked(event, doubleClick)) return true;
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) return false;
        for (Hit hit : List.copyOf(hits)) {
            if (event.x() >= hit.x() && event.x() < hit.x() + hit.width()
                    && event.y() >= hit.y() && event.y() < hit.y() + hit.height()) {
                hit.action().run();
                return true;
            }
        }
        return false;
    }

    /** Adds an invisible click region. */
    protected void hit(int x, int y, int w, int h, Runnable action) {
        hits.add(new Hit(x, y, w, h, action));
    }

    /** Rectangle with clipped corners. */
    protected void panel(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        g.fill(x + 2, y, x + w - 2, y + h, color);
        g.fill(x, y + 2, x + 2, y + h - 2, color);
        g.fill(x + w - 2, y + 2, x + w, y + h - 2, color);
    }

    protected void button(GuiGraphicsExtractor g, String label, int x, int y, int w, int h,
                          boolean active, int mouseX, int mouseY, Runnable action) {
        Theme theme = ui.theme();
        boolean hover = mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
        panel(g, x, y, w, h, active ? theme.accent() : theme.panel());
        if (hover) g.outline(x, y, w, h, theme.accent());
        g.text(font, label, x + (w - font.width(label)) / 2, y + (h - 8) / 2, theme.text(), false);
        hits.add(new Hit(x, y, w, h, action));
    }

    protected void toggle(GuiGraphicsExtractor g, int x, int y, boolean on, Runnable action) {
        Theme theme = ui.theme();
        panel(g, x, y, 24, 12, on ? theme.accent() : 0xFF4A4F5C);
        int knob = on ? x + 14 : x + 2;
        panel(g, knob, y + 2, 8, 8, 0xFFFFFFFF);
        hits.add(new Hit(x, y, 24, 12, action));
    }

    @Override
    public void onClose() {
        ui.config().save();
        minecraft.gui.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
