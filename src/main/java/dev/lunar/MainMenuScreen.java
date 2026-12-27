package dev.lunar;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;

/** Replacement title screen. */
public class MainMenuScreen extends SaturnScreen {
    static boolean vanilla;

    public MainMenuScreen() { super("Saturn Client"); }

    @Override
    protected void layout() {
        int w = 180, x = width / 2 - w / 2, y = height / 2 - 24;
        button("Singleplayer", x, y, w, 20, () -> minecraft.gui.setScreen(new SelectWorldScreen(this)));
        button("Multiplayer", x, y + 24, w, 20, () -> minecraft.gui.setScreen(new JoinMultiplayerScreen(this)));
        button("Options", x, y + 48, 88, 20, () -> minecraft.gui.setScreen(new OptionsScreen(this, minecraft.options, false)));
        button("Client Mods", x + 92, y + 48, 88, 20, () -> minecraft.gui.setScreen(new LunarScreen(this)));
        button("Quit Game", x, y + 72, w, 20, () -> minecraft.stop());
        button("Classic Menu", width - 84, height - 22, 80, 18, () -> {
            vanilla = true;
            minecraft.gui.setScreen(new TitleScreen());
        });
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        Draw.space(g, width, height, 1f);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        int accent = LunarClient.config.accent();
        int top = Math.max(4, height / 2 - 120);
        if (height >= 230) Draw.planet(g, width / 2, top + 28, 18, accent, 1f);
        int logoY = height / 2 - 58;
        Draw.logo(g, width / 2, logoY, 3, 0xFFFFFFFF);
        Draw.centered(g, font, "C  L  I  E  N  T", width / 2, logoY + 25, accent);
        drawButtons(g, mouseX, mouseY);
        g.text(font, "Saturn Client 0.2.0  |  Minecraft 26.3", 4, height - 12, 0xFF8890A8, false);
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }
}
