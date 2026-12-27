package dev.lunar;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Shared drawing primitives and palette. */
public final class Draw {
    private Draw() {}

    public static int alpha(int color, float a) {
        int v = Math.max(0, Math.min(255, (int) ((color >>> 24) * a)));
        return (v << 24) | (color & 0xFFFFFF);
    }

    public static int mix(int a, int b, float t) {
        int out = 0;
        for (int shift = 0; shift <= 24; shift += 8) {
            int x = (a >>> shift) & 255, y = (b >>> shift) & 255;
            out |= (int) (x + (y - x) * t) << shift;
        }
        return out;
    }

    /** Rectangle with rounded corners, radius up to 6 pixels. */
    public static void round(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        if (w <= 0 || h <= 0) return;
        int r = Math.min(6, Math.min(w, h) / 2);
        for (int i = 0; i < r; i++) {
            double dy = r - i - 0.5;
            int inset = r - (int) Math.round(Math.sqrt(r * r - dy * dy));
            g.fill(x + inset, y + i, x + w - inset, y + i + 1, color);
            g.fill(x + inset, y + h - i - 1, x + w - inset, y + h - i, color);
        }
        g.fill(x, y + r, x + w, y + h - r, color);
    }

    public static void centered(GuiGraphicsExtractor g, Font font, String s, int cx, int y, int color) {
        g.text(font, s, cx - font.width(s) / 2, y, color, false);
    }

    /** Four-point star built from rectangles, so it works before textures load. */
    public static void star(GuiGraphicsExtractor g, int cx, int cy, int r, int accent, float a) {
        for (int dy = -r; dy <= r; dy++) {
            float t = 1f - Math.abs(dy) / (float) r;
            int half = Math.round(r * t * t * t);
            g.fill(cx - half, cy + dy, cx + half + 1, cy + dy + 1,
                    alpha(mix(accent, 0xFFFFFFFF, t), a));
        }
        g.fill(cx - r, cy, cx + r + 1, cy + 1, alpha(accent, a));
    }

    private static final String[][] GLYPHS = {
        {"10001", "11001", "11001", "10101", "10011", "10011", "10001"},
        {"01110", "10001", "10001", "10001", "10001", "10001", "01110"},
        {"10001", "10001", "10001", "10001", "01010", "01010", "00100"},
        {"01110", "10001", "10001", "11111", "10001", "10001", "10001"}};

    /** The word NOVA in block letters, centred on cx. */
    public static void logo(GuiGraphicsExtractor g, int cx, int y, int size, int color) {
        int x = cx - (GLYPHS.length * 7 - 2) * size / 2;
        for (String[] glyph : GLYPHS) {
            for (int row = 0; row < 7; row++)
                for (int col = 0; col < 5; col++)
                    if (glyph[row].charAt(col) == '1')
                        g.fill(x + col * size, y + row * size, x + (col + 1) * size, y + (row + 1) * size, color);
            x += 7 * size;
        }
    }

    public static void space(GuiGraphicsExtractor g, int width, int height, float a) {
        g.fillGradient(0, 0, width, height, alpha(0xFF12081F, a), alpha(0xFF3A1430, a));
        long t = System.currentTimeMillis();
        for (int i = 0; i < 110; i++) {
            int x = Math.floorMod(i * 7919 + (int) (t / (60 + i % 5 * 25)), Math.max(1, width));
            int y = Math.floorMod(i * 104729, Math.max(1, height));
            float twinkle = 0.35f + 0.65f * (float) Math.abs(Math.sin(t / 900.0 + i));
            g.fill(x, y, x + 1, y + 1, alpha(0xFFFFFFFF, a * twinkle));
        }
    }
}
