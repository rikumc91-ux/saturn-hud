package dev.lunar;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;

/** Module menu. */
public class LunarScreen extends SaturnScreen {
    private final Screen parent;

    public LunarScreen(Screen parent) {
        super("Saturn Client");
        this.parent = parent;
    }

    private int panelW() { return Math.min(380, width - 8); }

    private int panelH() { return 34 + ((Config.IDS.length + 2) / 3) * 22 + 30; }

    @Override
    protected void layout() {
        int x = (width - panelW()) / 2 + 8, y = (height - panelH()) / 2 + 30;
        int w = (panelW() - 24) / 3;
        for (int i = 0; i < Config.IDS.length; i++) {
            String id = Config.IDS[i];
            toggle(id, x + (i % 3) * (w + 4), y + (i / 3) * 22, w, 19,
                    () -> LunarClient.config.on(id),
                    () -> LunarClient.config.set(id, !LunarClient.config.on(id)));
        }
        int by = y + ((Config.IDS.length + 2) / 3) * 22 + 6;
        int bw = (panelW() - 28) / 4;
        button("Move HUD", x, by, bw, 20, () -> minecraft.gui.setScreen(new HudEditorScreen(this)));
        button("Theme", x + (bw + 4), by, bw, 20, () -> LunarClient.config.nextTheme());
        button("HUD Size", x + 2 * (bw + 4), by, bw, 20, () -> LunarClient.config.nextScale());
        button("Done", x + 3 * (bw + 4), by, bw, 20, this::onClose);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        int x = (width - panelW()) / 2, y = (height - panelH()) / 2;
        Draw.round(g, x, y, panelW(), panelH(), 0xE60B0F1C);
        Draw.planet(g, x + 22, y + 15, 6, LunarClient.config.accent(), 1f);
        g.text(font, "SATURN CLIENT", x + 40, y + 11, 0xFFFFFFFF, false);
        String size = "HUD " + Math.round(LunarClient.config.scale() * 100) + "%";
        g.text(font, size, x + panelW() - 10 - font.width(size), y + 11, LunarClient.config.accent(), false);
        g.fill(x + 8, y + 25, x + panelW() - 8, y + 26, Draw.alpha(LunarClient.config.accent(), 0.6f));
        drawButtons(g, mouseX, mouseY);
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}
