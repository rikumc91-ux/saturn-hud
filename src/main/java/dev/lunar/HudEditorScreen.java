package dev.lunar;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public class HudEditorScreen extends Screen {
    private final Screen parent;
    private String dragged;
    private int offsetX, offsetY;

    public HudEditorScreen(Screen parent) {
        super(Component.literal("Move HUD"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        addRenderableWidget(Button.builder(Component.literal("Reset"),
                b -> LunarClient.config.resetPositions()).bounds(width / 2 - 104, height - 28, 100, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"),
                b -> onClose()).bounds(width / 2 + 4, height - 28, 100, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractRenderState(g, mouseX, mouseY, delta);
        for (String id : Config.IDS)
            if (LunarClient.config.on(id)) Hud.draw(g, minecraft, id);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
            for (int i = Config.IDS.length - 1; i >= 0; i--) {
                String id = Config.IDS[i];
                if (!LunarClient.config.on(id)) continue;
                int w = Hud.width(minecraft, id);
                int x = Math.max(0, Math.min(LunarClient.config.x(id), width - w));
                int y = Math.max(0, Math.min(LunarClient.config.y(id), height - 12));
                if (event.x() >= x && event.x() < x + w && event.y() >= y && event.y() < y + 12) {
                    dragged = id;
                    offsetX = (int) event.x() - x;
                    offsetY = (int) event.y() - y;
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (dragged == null) return super.mouseDragged(event, dragX, dragY);
        int x = Math.max(0, Math.min((int) event.x() - offsetX, width - Hud.width(minecraft, dragged)));
        int y = Math.max(0, Math.min((int) event.y() - offsetY, height - 12));
        LunarClient.config.move(dragged, x, y);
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

    @Override
    public boolean isPauseScreen() { return false; }
}
