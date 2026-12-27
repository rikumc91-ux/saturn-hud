package dev.lunar;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;

public class HudEditorScreen extends SaturnScreen {
    private final Screen parent;
    private String dragged;
    private int offsetX, offsetY;

    public HudEditorScreen(Screen parent) {
        super("Move HUD");
        this.parent = parent;
    }

    @Override
    protected void layout() {
        button("Reset", width / 2 - 84, height / 2, 80, 20, () -> LunarClient.config.resetPositions());
        button("Done", width / 2 + 4, height / 2, 80, 20, this::onClose);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        Draw.centered(g, font, "Drag any element", width / 2, height / 2 - 14, 0xFFFFFFFF);
        drawButtons(g, mouseX, mouseY);
        Hud.drawAll(g, minecraft, true);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            for (int i = Config.IDS.length - 1; i >= 0; i--) {
                String id = Config.IDS[i];
                if (!LunarClient.config.on(id)) continue;
                Hud.Box box = Hud.box(minecraft, id, width, height);
                if (box.contains(event.x(), event.y())) {
                    dragged = id;
                    offsetX = (int) event.x() - box.x();
                    offsetY = (int) event.y() - box.y();
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (dragged == null) return super.mouseDragged(event, dragX, dragY);
        LunarClient.config.move(dragged, (int) event.x() - offsetX, (int) event.y() - offsetY);
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (dragged == null) return super.mouseReleased(event);
        dragged = null;
        LunarClient.config.save();
        return true;
    }

    @Override
    public void removed() {
        LunarClient.config.save();
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}
