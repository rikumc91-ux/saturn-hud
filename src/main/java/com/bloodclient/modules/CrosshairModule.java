package com.bloodclient.modules;

import com.bloodclient.core.Category;
import com.bloodclient.core.Module;
import com.bloodclient.core.Setting;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Replaces the vanilla crosshair. Style: 0 cross, 1 dot, 2 ring, 3 cross with dot. */
public final class CrosshairModule extends Module {
    private static final int[] COLORS = {0xFFFFFFFF, 0xFFFF2030, 0xFF40FF70, 0xFF30E0FF};

    private final Setting<Integer> style = add(Setting.integer("style", 0, 0, 3));
    private final Setting<Integer> size = add(Setting.integer("size", 4, 2, 10));
    private final Setting<Integer> gap = add(Setting.integer("gap", 2, 0, 6));
    private final Setting<Integer> color = add(Setting.integer("color", 0, 0, 3));

    public CrosshairModule() {
        super("crosshair", "Custom Crosshair", "Your own crosshair shape and colour", Category.PVP);
    }

    public void draw(GuiGraphicsExtractor g) {
        int x = g.guiWidth() / 2;
        int y = g.guiHeight() / 2;
        int c = COLORS[color.get()];
        int s = size.get();
        int d = gap.get();
        switch (style.get()) {
            case 1 -> g.fill(x - 1, y - 1, x + 1, y + 1, c);
            case 2 -> ring(g, x, y, s + 1, c);
            default -> {
                g.fill(x - d - s, y, x - d, y + 1, c);
                g.fill(x + d + 1, y, x + d + 1 + s, y + 1, c);
                g.fill(x, y - d - s, x + 1, y - d, c);
                g.fill(x, y + d + 1, x + 1, y + d + 1 + s, c);
                if (style.get() == 3) g.fill(x, y, x + 1, y + 1, c);
            }
        }
    }

    private static void ring(GuiGraphicsExtractor g, int x, int y, int radius, int color) {
        for (int degrees = 0; degrees < 360; degrees += 8) {
            double a = Math.toRadians(degrees);
            int px = x + (int) Math.round(Math.cos(a) * radius);
            int py = y + (int) Math.round(Math.sin(a) * radius);
            g.fill(px, py, px + 1, py + 1, color);
        }
    }
}
