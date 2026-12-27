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

    /** Rectangle with softly rounded corners. */
    public static void round(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        if (w < 6 || h < 6) {
            g.fill(x, y, x + w, y + h, color);
            return;
        }
        g.fill(x + 2, y, x + w - 2, y + 1, color);
        g.fill(x + 1, y + 1, x + w - 1, y + 2, color);
        g.fill(x, y + 2, x + w, y + h - 2, color);
        g.fill(x + 1, y + h - 2, x + w - 1, y + h - 1, color);
        g.fill(x + 2, y + h - 1, x + w - 2, y + h, color);
    }

    public static void centered(GuiGraphicsExtractor g, Font font, String s, int cx, int y, int color) {
        g.text(font, s, cx - font.width(s) / 2, y, color, false);
    }

    /** Ringed planet built from rectangles, so it works before textures load. */
    public static void planet(GuiGraphicsExtractor g, int cx, int cy, int r, int accent, float a) {
        ring(g, cx, cy, r, accent, a, false);
        for (int dy = -r; dy <= r; dy++) {
            int half = (int) Math.sqrt(r * r - dy * dy);
            float t = (dy + r) / (2f * r);
            g.fill(cx - half, cy + dy, cx + half + 1, cy + dy + 1, alpha(mix(0xFFF4E3B2, 0xFF8A5A2B, t), a));
        }
        ring(g, cx, cy, r, accent, a, true);
    }

    private static void ring(GuiGraphicsExtractor g, int cx, int cy, int r, int accent, float a, boolean front) {
        double tilt = -0.35;
        for (int i = 0; i < 240; i++) {
            double angle = Math.PI * 2 * i / 240;
            if ((Math.sin(angle) > 0) != front) continue;
            double px = Math.cos(angle) * r * 1.85, py = Math.sin(angle) * r * 0.48;
            int x = cx + (int) Math.round(px * Math.cos(tilt) - py * Math.sin(tilt));
            int y = cy + (int) Math.round(px * Math.sin(tilt) + py * Math.cos(tilt));
            g.fill(x, y, x + 2, y + 2, alpha(accent, a));
        }
    }

    private static final String[][] GLYPHS = {
        {"01111", "10000", "10000", "01110", "00001", "00001", "11110"},
        {"01110", "10001", "10001", "11111", "10001", "10001", "10001"},
        {"11111", "00100", "00100", "00100", "00100", "00100", "00100"},
        {"10001", "10001", "10001", "10001", "10001", "10001", "01110"},
        {"11110", "10001", "10001", "11110", "10100", "10010", "10001"},
        {"10001", "11001", "11001", "10101", "10011", "10011", "10001"}};

    /** The word SATURN in block letters, centred on cx. */
    public static void logo(GuiGraphicsExtractor g, int cx, int y, int size, int color) {
        int x = cx - (6 * 5 + 5 * 2) * size / 2;
        for (String[] glyph : GLYPHS) {
            for (int row = 0; row < 7; row++)
                for (int col = 0; col < 5; col++)
                    if (glyph[row].charAt(col) == '1')
                        g.fill(x + col * size, y + row * size, x + (col + 1) * size, y + (row + 1) * size, color);
            x += 7 * size;
        }
    }

    public static void space(GuiGraphicsExtractor g, int width, int height, float a) {
        g.fillGradient(0, 0, width, height, alpha(0xFF070A14, a), alpha(0xFF1B1433, a));
        long t = System.currentTimeMillis();
        for (int i = 0; i < 110; i++) {
            int x = Math.floorMod(i * 7919 + (int) (t / (60 + i % 5 * 25)), Math.max(1, width));
            int y = Math.floorMod(i * 104729, Math.max(1, height));
            float twinkle = 0.35f + 0.65f * (float) Math.abs(Math.sin(t / 900.0 + i));
            g.fill(x, y, x + 1, y + 1, alpha(0xFFFFFFFF, a * twinkle));
        }
    }
}
