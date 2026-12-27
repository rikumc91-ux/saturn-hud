package com.bloodclient.ui;

import com.bloodclient.core.Category;
import com.bloodclient.core.Module;
import com.bloodclient.core.Theme;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** Main menu: categories, search, toggles, settings, HUD editor and theme switch. */
public final class ModuleScreen extends BloodScreen {
    private static final int ROW = 30;
    private static final Identifier LOGO =
            Identifier.fromNamespaceAndPath("bloodclient", "icon.png");

    private String query = "";
    private Category category; // null = all
    private int scroll;

    public ModuleScreen(UiContext ui, Screen parent) {
        super("Blood Client", ui, parent);
    }

    private int panelWidth() { return Math.min(420, width - 20); }
    private int panelHeight() { return Math.min(240, height - 20); }
    private int left() { return (width - panelWidth()) / 2; }
    private int top() { return (height - panelHeight()) / 2; }

    @Override
    protected void init() {
        EditBox search = new EditBox(font, left() + panelWidth() - 148, top() + 8, 140, 16,
                Component.literal("Search modules"));
        search.setMaxLength(64);
        search.setValue(query);
        search.setHint(Component.literal("Search modules..."));
        search.setResponder(value -> {
            query = value;
            scroll = 0;
        });
        addRenderableWidget(search);
    }

    @Override
    protected void draw(GuiGraphicsExtractor g, Theme theme, int mouseX, int mouseY) {
        int x = left();
        int y = top();
        panel(g, x, y, panelWidth(), panelHeight(), theme.background());
        g.blit(RenderPipelines.GUI_TEXTURED, LOGO, x + 8, y + 8, 0f, 0f, 16, 16, 256, 256, 256, 256);
        g.text(font, "BLOOD CLIENT", x + 28, y + 12, theme.accent(), true);

        int cy = y + 32;
        button(g, "All", x + 8, cy, 90, 16, category == null, mouseX, mouseY, () -> pick(null));
        for (Category c : Category.values()) {
            cy += 19;
            button(g, label(c), x + 8, cy, 90, 16, category == c, mouseX, mouseY, () -> pick(c));
        }

        List<Module> modules = ui.registry().search(query, category);
        int listX = x + 106;
        int listW = panelWidth() - 114;
        int visible = visibleRows();
        scroll = Math.max(0, Math.min(scroll, modules.size() - visible));
        if (modules.isEmpty()) {
            g.text(font, "No modules here.", listX + 8, y + 40, theme.muted(), false);
        }
        for (int i = scroll; i < Math.min(modules.size(), scroll + visible); i++) {
            Module m = modules.get(i);
            int ry = y + 32 + (i - scroll) * ROW;
            panel(g, listX, ry, listW, ROW - 3, theme.panel());
            g.text(font, m.name(), listX + 8, ry + 4, theme.text(), false);
            g.text(font, font.plainSubstrByWidth(m.description(), listW - 100),
                    listX + 8, ry + 16, theme.muted(), false);
            button(g, "Edit", listX + listW - 70, ry + 6, 32, 15, false, mouseX, mouseY,
                    () -> minecraft.gui.setScreen(new SettingsScreen(ui, this, m)));
            toggle(g, listX + listW - 30, ry + 7, m.enabled(), () -> {
                ui.registry().setEnabled(m, !m.enabled());
                ui.config().save();
            });
        }

        int by = y + panelHeight() - 22;
        button(g, "HUD Editor", x + 8, by, 90, 16, false, mouseX, mouseY,
                () -> minecraft.gui.setScreen(new HudEditorScreen(ui, this)));
        button(g, "Theme: " + theme.label(), x + panelWidth() - 108, by, 100, 16, false,
                mouseX, mouseY, () -> {
                    ui.themeId().set(theme.next().id());
                    ui.config().save();
                });
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        scroll = Math.max(0, scroll - (int) Math.signum(scrollY));
        return true;
    }

    private int visibleRows() { return Math.max(1, (panelHeight() - 60) / ROW); }

    private void pick(Category c) {
        category = c;
        scroll = 0;
    }

    private static String label(Category c) {
        return switch (c) {
            case PVP -> "PvP";
            case BEDWARS -> "BedWars";
            case VISUAL -> "Visual";
            case PERFORMANCE -> "Performance";
        };
    }
}
