package com.bloodclient.ui;

import com.bloodclient.core.HudLayout;
import com.bloodclient.core.HudModule;
import com.bloodclient.core.Module;
import com.bloodclient.core.Theme;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;

/** Drag to move (with snapping), scroll to resize, right-click to reset. */
final class HudEditorScreen extends BloodScreen {
    private static final int SNAP = 6;

    private final HudRenderer renderer;
    private HudModule dragged;
    private int grabX;
    private int grabY;

    HudEditorScreen(UiContext ui, Screen parent) {
        super("HUD Editor", ui, parent);
        this.renderer = new HudRenderer(ui);
    }

    private List<HudModule> elements() {
        List<HudModule> list = new ArrayList<>();
        for (Module m : ui.registry().all()) {
            if (m instanceof HudModule hud && hud.enabled()) list.add(hud);
        }
        return list;
    }

    private String shownText(HudModule hud) {
        String text = hud.text();
        return text.isEmpty() ? hud.preview() : text;
    }

    private HudRenderer.Bounds boundsOf(HudModule hud) {
        return renderer.bounds(font, hud, shownText(hud), width, height);
    }

    private HudModule at(double x, double y) {
        List<HudModule> list = elements();
        for (int i = list.size() - 1; i >= 0; i--) { // topmost first
            if (boundsOf(list.get(i)).contains(x, y)) return list.get(i);
        }
        return null;
    }

    @Override
    protected void draw(GuiGraphicsExtractor g, Theme theme, int mouseX, int mouseY) {
        List<HudModule> list = elements();
        String help = list.isEmpty()
                ? "Enable a HUD module first."
                : "Drag to move. Scroll to resize. Right-click to reset.";
        g.text(font, help, (width - font.width(help)) / 2, height / 2 - 24, theme.muted(), true);
        if (dragged != null) {
            g.fill(width / 2, 0, width / 2 + 1, height, 0x60FFFFFF);
            g.fill(0, height / 2, width, height / 2 + 1, 0x60FFFFFF);
        }
        for (HudModule hud : list) {
            HudRenderer.Bounds b = boundsOf(hud);
            renderer.draw(g, font, hud, shownText(hud), b);
            g.outline(b.x(), b.y(), b.width(), b.height(), theme.accent());
        }
        button(g, "Reset all", width / 2 - 74, height / 2, 70, 18, false, mouseX, mouseY, () ->
                elements().forEach(HudModule::resetLayout));
        button(g, "Done", width / 2 + 4, height / 2, 70, 18, true, mouseX, mouseY, this::onClose);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        // Buttons win over HUD elements, so an element cannot cover "Done".
        if (super.mouseClicked(event, doubleClick)) return true;
        HudModule hit = at(event.x(), event.y());
        if (hit != null && event.button() == InputConstants.MOUSE_BUTTON_RIGHT) {
            hit.resetLayout();
            return true;
        }
        if (hit != null && event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            HudRenderer.Bounds b = boundsOf(hit);
            dragged = hit;
            grabX = (int) event.x() - b.x();
            grabY = (int) event.y() - b.y();
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (dragged == null) return super.mouseDragged(event, dragX, dragY);
        HudRenderer.Bounds b = boundsOf(dragged);
        int px = HudLayout.snap((int) event.x() - grabX, width, b.width(), SNAP);
        int py = HudLayout.snap((int) event.y() - grabY, height, b.height(), SNAP);
        dragged.x.set(HudLayout.toFraction(px, width, b.width()));
        dragged.y.set(HudLayout.toFraction(py, height, b.height()));
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragged = null;
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        HudModule hit = at(mouseX, mouseY);
        if (hit == null) return false;
        hit.resize(Math.signum(scrollY) * 0.1);
        return true;
    }
}
