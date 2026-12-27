package dev.lunar;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;

/** Tabbed client menu. */
public class LunarScreen extends SaturnScreen {
    private static final String[] TABS = {"HUD", "PvP", "BedWars", "SMP", "Extras", "Settings"};
    private static int tab;
    private final Screen parent;

    public LunarScreen(Screen parent) {
        super("Nova Client");
        this.parent = parent;
    }

    private int panelW() { return Math.min(400, width - 8); }

    private int panelH() { return Math.min(222, height - 4); }

    @Override
    protected void layout() {
        int left = (width - panelW()) / 2 + 8, top = (height - panelH()) / 2;
        int inner = panelW() - 16;
        int tabW = (inner - (TABS.length - 1) * 4) / TABS.length;
        for (int i = 0; i < TABS.length; i++) {
            int index = i;
            tab(TABS[i], left + i * (tabW + 4), top + 26, tabW, 18, () -> tab == index, () -> {
                tab = index;
                rebuildWidgets();
            });
        }
        int y = top + 50;
        if (tab == 0) tiles(Config.GENERAL, 4, left, y, inner, 27);
        else if (tab == 1) tiles(Config.PVP, 3, left, y, inner, 27);
        else if (tab == 2) tiles(Config.BEDWARS, 3, left, y, inner, 27);
        else if (tab == 3) tiles(Config.SMP, 3, left, y, inner, 27);
        else if (tab == 4) tiles(Config.FEATURES, 2, left, y, inner, 44);
        else {
            int w = (inner - 4) / 2;
            button("Theme colour", left, y, w, 30, () -> LunarClient.config.nextTheme());
            button("HUD size", left + w + 4, y, w, 30, () -> LunarClient.config.nextScale());
            button("Move HUD", left, y + 34, w, 30, () -> minecraft.gui.setScreen(new HudEditorScreen(this)));
            button("Reset HUD positions", left + w + 4, y + 34, w, 30, () -> LunarClient.config.resetPositions());
            toggle("Nova title screen", left, y + 68, inner, 30,
                    () -> LunarClient.config.flag("titleScreen", true),
                    () -> LunarClient.config.set("titleScreen", !LunarClient.config.flag("titleScreen", true)));
        }
        button("Done", width / 2 - 45, top + panelH() - 22, 90, 18, this::onClose);
    }

    private void tiles(String[] ids, int columns, int left, int y, int inner, int h) {
        int w = (inner - (columns - 1) * 4) / columns;
        for (int i = 0; i < ids.length; i++) {
            String id = ids[i];
            tab(id, left + (i % columns) * (w + 4), y + (i / columns) * (h + 3), w, h,
                    () -> LunarClient.config.on(id),
                    () -> LunarClient.config.set(id, !LunarClient.config.on(id)));
        }
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        int x = (width - panelW()) / 2, y = (height - panelH()) / 2;
        int accent = LunarClient.config.accent();
        Draw.round(g, x, y, panelW(), panelH(), 0xEE160C22);
        Draw.star(g, x + 17, y + 13, 8, accent, 1f);
        g.text(font, "NOVA CLIENT", x + 30, y + 9, 0xFFFFFFFF, false);
        String size = "HUD " + Math.round(LunarClient.config.scale() * 100) + "%";
        g.text(font, size, x + panelW() - 10 - font.width(size), y + 9, accent, false);
        drawButtons(g, mouseX, mouseY);
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}
