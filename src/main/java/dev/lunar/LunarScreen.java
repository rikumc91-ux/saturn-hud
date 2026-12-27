package dev.lunar;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class LunarScreen extends Screen {
    public LunarScreen() { super(Component.literal("SATURN HUD")); }

    @Override
    protected void init() {
        int w = Math.min(130, (width - 40) / 2), x = width / 2 - w - 4, y = height / 2 - 85;
        for (int i = 0; i < Config.IDS.length; i++) {
            String id = Config.IDS[i];
            addRenderableWidget(Button.builder(label(id), b -> {
                LunarClient.config.toggle(id);
                b.setMessage(label(id));
            }).bounds(x + (i % 2) * (w + 8), y + (i / 2) * 22, w, 20).build());
        }
        int bottom = y + ((Config.IDS.length + 1) / 2) * 22 + 6;
        addRenderableWidget(Button.builder(Component.literal("Move HUD"),
                b -> minecraft.gui.setScreen(new HudEditorScreen(this))).bounds(x, bottom, w, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Theme"),
                b -> LunarClient.config.nextTheme()).bounds(x + w + 8, bottom, w, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"),
                b -> onClose()).bounds(width / 2 - 50, bottom + 24, 100, 20).build());
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        int half = Math.min(150, width / 2 - 4), top = height / 2 - 108;
        g.fill(width / 2 - half, top, width / 2 + half, top + 220, 0xB0101620);
        g.fill(width / 2 - half, top, width / 2 + half, top + 2, LunarClient.config.accent());
        String heading = "SATURN HUD";
        g.text(font, heading, (width - font.width(heading)) / 2, top + 9, LunarClient.config.accent(), true);
        super.extractRenderState(g, mouseX, mouseY, delta);
    }

    private Component label(String id) {
        return Component.literal(id + "  |  " + (LunarClient.config.on(id) ? "ON" : "OFF"));
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
