package com.bloodclient.modules;

import com.bloodclient.core.Category;
import com.bloodclient.core.GridHud;
import com.bloodclient.core.HudModule;
import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;

public final class KeystrokesModule extends HudModule implements GridHud {
    public KeystrokesModule() {
        super("keystrokes", "Keystrokes", "Movement and mouse keys", Category.HUD, 0.99, 0.5);
    }

    @Override
    public String text() { return name(); }

    @Override
    public int gridWidth() { return 58; }

    @Override
    public int gridHeight() { return 70; }

    @Override
    public List<Cell> cells() {
        Options o = Minecraft.getInstance().options;
        return List.of(
                key(o.keyUp, 20, 0),
                key(o.keyLeft, 0, 20),
                key(o.keyDown, 20, 20),
                key(o.keyRight, 40, 20),
                new Cell("LMB", 0, 40, 28, 18, o.keyAttack.isDown()),
                new Cell("RMB", 30, 40, 28, 18, o.keyUse.isDown()),
                new Cell("___", 0, 60, 58, 10, o.keyJump.isDown()));
    }

    private static Cell key(KeyMapping mapping, int x, int y) {
        String label = mapping.getTranslatedKeyMessage().getString();
        if (label.length() > 3) label = label.substring(0, 3);
        return new Cell(label, x, y, 18, 18, mapping.isDown());
    }
}
