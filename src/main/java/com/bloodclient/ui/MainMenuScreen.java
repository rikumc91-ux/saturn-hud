package com.bloodclient.ui;

import com.bloodclient.core.Theme;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.renderer.RenderPipelines;

/** Blood Client title screen. "Vanilla Menu" switches back until the game restarts. */
public final class MainMenuScreen extends BloodScreen {
    private static boolean vanilla;

    public MainMenuScreen(UiContext ui) {
        super("Blood Client", ui, null);
    }

    public static boolean wantsVanilla() { return vanilla; }

    @Override
    protected void draw(GuiGraphicsExtractor g, Theme theme, int mouseX, int mouseY) {
        g.fillGradient(0, 0, width, height, 0xFF0B0B0E, 0xFF2A0509);
        long time = System.currentTimeMillis();
        for (int i = 0; i < 70; i++) { // rising embers
            int px = Math.floorMod(i * 7919, Math.max(1, width));
            int py = height - Math.floorMod((int) (time / (25 + i % 7 * 9)) + i * 104729,
                    Math.max(1, height));
            g.fill(px, py, px + 1 + i % 2, py + 1 + i % 2, (0x30 + i % 5 * 0x20) << 24 | 0xFF2030);
        }

        int buttons = height / 2 - 14;
        int logo = Math.max(32, Math.min(72, buttons - 40));
        g.blit(RenderPipelines.GUI_TEXTURED, ModuleScreen.LOGO, (width - logo) / 2,
                buttons - logo - 30, 0f, 0f, logo, logo, 256, 256, 256, 256);
        centered(g, "B L O O D   C L I E N T", buttons - 24, theme.text());
        g.fill(width / 2 - 40, buttons - 10, width / 2 + 40, buttons - 9, theme.accent());

        int x = width / 2 - 90;
        button(g, "Singleplayer", x, buttons, 180, 20, false, mouseX, mouseY,
                () -> minecraft.gui.setScreen(new SelectWorldScreen(this)));
        button(g, "Multiplayer", x, buttons + 24, 180, 20, false, mouseX, mouseY,
                () -> minecraft.gui.setScreen(new JoinMultiplayerScreen(this)));
        button(g, "Options", x, buttons + 48, 88, 20, false, mouseX, mouseY,
                () -> minecraft.gui.setScreen(new OptionsScreen(this, minecraft.options)));
        button(g, "Mods", x + 92, buttons + 48, 88, 20, true, mouseX, mouseY,
                () -> minecraft.gui.setScreen(new ModuleScreen(ui, this)));
        button(g, "Quit Game", x, buttons + 72, 180, 20, false, mouseX, mouseY, () -> minecraft.stop());
        button(g, "Vanilla Menu", width - 84, height - 22, 80, 18, false, mouseX, mouseY, () -> {
            vanilla = true;
            minecraft.gui.setScreen(new TitleScreen());
        });
        g.text(font, "Blood Client 0.5.0 | Minecraft 26.3", 4, height - 12, theme.muted(), false);
    }

    private void centered(GuiGraphicsExtractor g, String text, int y, int color) {
        g.text(font, text, (width - font.width(text)) / 2, y, color, true);
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }
}
