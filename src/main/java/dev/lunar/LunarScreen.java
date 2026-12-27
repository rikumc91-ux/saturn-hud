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

    private int panelW() { return Math.min(480, width - 8); }

    private int panelH() { return Math.min(270, height - 4); }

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
        int y = top + 52;
        if (tab == 0) cards(Config.GENERAL, 5, left, y, inner);
        else if (tab == 1) cards(Config.PVP, 4, left, y, inner);
        else if (tab == 2) cards(Config.BEDWARS, 5, left, y, inner);
        else if (tab == 3) cards(Config.SMP, 4, left, y, inner);
        else if (tab == 4) cards(Config.FEATURES, 2, left, y, inner);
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
        button("Move HUD", left + inner - 164, top + panelH() - 22, 80, 18,
                () -> minecraft.gui.setScreen(new HudEditorScreen(this)));
        button("Done", left + inner - 80, top + panelH() - 22, 80, 18, this::onClose);
    }

    /** Card grid that shrinks its rows to fit short screens. */
    private void cards(String[] ids, int columns, int left, int y, int inner) {
        int rows = (ids.length + columns - 1) / columns;
        int h = Math.max(20, Math.min(46, (panelH() - 52 - 26) / rows - 4));
        int w = (inner - (columns - 1) * 4) / columns;
        for (int i = 0; i < ids.length; i++) {
            String id = ids[i];
            card(id, left + (i % columns) * (w + 4), y + (i / columns) * (h + 4), w, h,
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
        Draw.round(g, x + 6, y + 24, panelW() - 12, 22, 0x18FFFFFF);
        drawButtons(g, mouseX, mouseY);
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}
