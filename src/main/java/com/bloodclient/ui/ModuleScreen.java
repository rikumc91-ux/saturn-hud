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
import net.minecraft.world.item.ItemStack;

/** Mod menu: category sidebar, search and a grid of module cards. */
public final class ModuleScreen extends BloodScreen {
    static final Identifier LOGO = Identifier.fromNamespaceAndPath("bloodclient", "icon.png");
    private static final int HEADER = 34;
    private static final int SIDEBAR = 92;
    private static final int CARD_HEIGHT = 58;
    private static final int GAP = 6;

    private String query = "";
    private Category category; // null = all
    private int scroll; // in rows

    public ModuleScreen(UiContext ui, Screen parent) {
        super("Blood Client", ui, parent);
    }

    private int panelWidth() { return Math.min(440, width - 16); }
    private int panelHeight() { return Math.min(270, height - 16); }
    private int left() { return (width - panelWidth()) / 2; }
    private int top() { return (height - panelHeight()) / 2; }

    @Override
    protected void init() {
        EditBox search = new EditBox(font, left() + panelWidth() - 148, top() + 9, 140, 16,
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
        int w = panelWidth();
        int h = panelHeight();
        g.fill(0, 0, width, height, 0x90000000);
        panel(g, x, y, w, h, theme.background());
        g.fill(x + 2, y, x + w - 2, y + 2, theme.accent());
        g.blit(RenderPipelines.GUI_TEXTURED, LOGO, x + 8, y + 7, 0f, 0f, 22, 22, 256, 256, 256, 256);
        g.text(font, "BLOOD", x + 34, y + 10, theme.text(), true);
        g.text(font, "CLIENT", x + 34, y + 20, theme.accent(), true);
        g.fill(x + 8, y + HEADER, x + w - 8, y + HEADER + 1, 0x30FFFFFF);

        int cy = y + HEADER + 6;
        side(g, "All", null, x + 8, cy, mouseX, mouseY);
        for (Category c : Category.values()) {
            cy += 20;
            side(g, label(c), c, x + 8, cy, mouseX, mouseY);
        }
        button(g, "Edit HUD", x + 8, y + h - 42, SIDEBAR - 8, 16, true, mouseX, mouseY,
                () -> minecraft.gui.setScreen(new HudEditorScreen(ui, this)));
        button(g, theme.label(), x + 8, y + h - 22, SIDEBAR - 8, 16, false, mouseX, mouseY, () -> {
            ui.themeId().set(theme.next().id());
            ui.config().save();
        });

        cards(g, theme, x + SIDEBAR + 8, y + HEADER + 6, w - SIDEBAR - 18, h - HEADER - 12, mouseX, mouseY);
    }

    private void cards(GuiGraphicsExtractor g, Theme theme, int x, int y, int w, int h,
                       int mouseX, int mouseY) {
        List<Module> modules = ui.registry().search(query, category);
        if (modules.isEmpty()) {
            g.text(font, "No modules match.", x + 8, y + 8, theme.muted(), false);
            return;
        }
        int columns = Math.max(1, (w + GAP) / (90 + GAP));
        int cardWidth = (w - GAP * (columns - 1)) / columns;
        int visible = Math.max(1, (h + GAP) / (CARD_HEIGHT + GAP));
        int rows = (modules.size() + columns - 1) / columns;
        scroll = Math.max(0, Math.min(scroll, rows - visible));

        int first = scroll * columns;
        for (int i = first; i < Math.min(modules.size(), first + visible * columns); i++) {
            int cx = x + (i - first) % columns * (cardWidth + GAP);
            int cy = y + (i - first) / columns * (CARD_HEIGHT + GAP);
            card(g, theme, modules.get(i), cx, cy, cardWidth, mouseX, mouseY);
        }
        if (rows > visible) {
            int bar = Math.max(12, h * visible / rows);
            int by = y + (h - bar) * scroll / (rows - visible);
            g.fill(x + w + 3, by, x + w + 5, by + bar, theme.accent());
        }
    }

    private void card(GuiGraphicsExtractor g, Theme theme, Module m, int x, int y, int w,
                      int mouseX, int mouseY) {
        boolean hover = mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + CARD_HEIGHT;
        panel(g, x, y, w, CARD_HEIGHT, theme.panel());
        if (m.enabled()) g.fill(x + 2, y + CARD_HEIGHT - 2, x + w - 2, y + CARD_HEIGHT, theme.accent());
        if (hover) g.outline(x, y, w, CARD_HEIGHT, theme.accent());

        // Item components only exist once a world is loaded.
        if (minecraft.level != null) {
            g.item(new ItemStack(ModuleIcons.of(m.id())), x + w / 2 - 8, y + 7);
        } else {
            g.blit(RenderPipelines.GUI_TEXTURED, LOGO, x + w / 2 - 8, y + 7, 0f, 0f, 16, 16,
                    256, 256, 256, 256);
        }
        String name = font.plainSubstrByWidth(m.name(), w - 6);
        g.text(font, name, x + (w - font.width(name)) / 2, y + 28, theme.text(), false);

        // Registered first so it wins over the whole-card toggle below.
        if (!m.settings().isEmpty()) {
            button(g, "...", x + w - 18, y + 3, 15, 10, false, mouseX, mouseY,
                    () -> minecraft.gui.setScreen(new SettingsScreen(ui, this, m)));
        }
        Runnable flip = () -> {
            ui.registry().setEnabled(m, !m.enabled());
            ui.config().save();
        };
        toggle(g, x + w / 2 - 12, y + 41, m.enabled(), flip);
        hit(x, y, w, CARD_HEIGHT, flip);
    }

    private void side(GuiGraphicsExtractor g, String text, Category c, int x, int y,
                      int mouseX, int mouseY) {
        button(g, text, x, y, SIDEBAR - 8, 17, category == c, mouseX, mouseY, () -> {
            category = c;
            scroll = 0;
        });
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        scroll = Math.max(0, scroll - (int) Math.signum(scrollY));
        return true;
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
