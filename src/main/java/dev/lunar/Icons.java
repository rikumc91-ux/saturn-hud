package dev.lunar;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Small 7x7 pixel icons for the menu cards. */
final class Icons {
    private Icons() {}

    private static final String[] GAUGE = {"0011100", "0100010", "1000101", "1001001", "1000001", "0100010", "0011100"};
    private static final String[] KEYS = {"0011100", "0011100", "0000000", "1110111", "1110111", "0000000", "0000000"};
    private static final String[] SHIELD = {"1111111", "1000001", "1000001", "1000001", "0100010", "0010100", "0001000"};
    private static final String[] PIN = {"0011100", "0100010", "0101010", "0100010", "0010100", "0001000", "0001000"};
    private static final String[] CLOCK = {"0011100", "0101010", "1001001", "1001111", "1000001", "0100010", "0011100"};
    private static final String[] SWORD = {"0000011", "0000111", "0001110", "1011100", "0111000", "0110000", "1001000"};
    private static final String[] BOX = {"0111110", "1111111", "1000001", "1001001", "1000001", "1000001", "1111111"};
    private static final String[] HEART = {"0110110", "1111111", "1111111", "1111111", "0111110", "0011100", "0001000"};
    private static final String[] BOLT = {"0001110", "0011100", "0111000", "1111110", "0001100", "0011000", "0010000"};
    private static final String[] STAR = {"0001000", "0001000", "0011100", "1111111", "0011100", "0001000", "0001000"};

    private static String[] pick(String id) {
        return switch (id) {
            case "FPS", "CPS", "Ping", "Speed", "Memory" -> GAUGE;
            case "Keystrokes" -> KEYS;
            case "Armor", "Beds Broken", "Tool Warning" -> SHIELD;
            case "Coordinates", "Direction", "Compass", "Nether Coords", "Death Point", "Chunk", "Angle" -> PIN;
            case "Clock", "Session", "Day", "Stopwatch", "Game Time", "TNT Timer" -> CLOCK;
            case "Combo", "Reach", "Kills", "Final Kills", "Crosshair" -> SWORD;
            case "Resources", "Blocks", "Arrows", "Fireballs", "TNT", "Pearls", "Totems", "Free Slots",
                    "Held Item", "Packs", "Looking At" -> BOX;
            case "Health", "Food", "Gapples", "Potions", "Deaths" -> HEART;
            case "Auto Sprint", "Fullbright", "XP Level" -> BOLT;
            default -> STAR;
        };
    }

    static void draw(GuiGraphicsExtractor g, String id, int x, int y, int color) {
        String[] rows = pick(id);
        for (int r = 0; r < 7; r++)
            for (int c = 0; c < 7; c++)
                if (rows[r].charAt(c) == '1') g.fill(x + c, y + r, x + c + 1, y + r + 1, color);
    }
}
