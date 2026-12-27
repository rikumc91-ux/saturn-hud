package dev.lunar;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.Properties;
import java.util.stream.Stream;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

class Config {
    static final Logger LOG = LoggerFactory.getLogger("saturnhud");
    static final String[] GENERAL = {"FPS", "CPS", "Ping", "Keystrokes", "Armor", "Potions", "Coordinates",
            "Direction", "Speed", "Clock", "Session", "Memory", "Server", "Watermark"};
    static final String[] BEDWARS = {"Resources", "Blocks", "Arrows", "Fireballs", "TNT", "Pearls",
            "Gapples", "Health", "Players", "Held Item", "Kills", "Final Kills", "Beds Broken", "Deaths",
            "Game Time", "TNT Timer"};
    static final String[] SMP = {"Day", "Weather", "Nether Coords", "Death Point", "Light Level", "Totems",
            "Food", "XP Level", "Free Slots", "Chunk", "Tool Warning"};
    static final String[] PVP = {"Combo", "Reach", "Compass", "Angle", "Looking At", "Stopwatch", "Packs"};
    static final String[] IDS = Stream.of(GENERAL, BEDWARS, SMP, PVP).flatMap(Arrays::stream).toArray(String[]::new);
    static final String[] FEATURES = {"Auto Sprint", "Fullbright", "Zoom", "Crosshair"};
    private static final String DEFAULT_ON = "|FPS|CPS|Ping|Keystrokes|Armor|Potions|Coordinates|Watermark|Zoom|";
    static final int[] ACCENTS = {0xFFFF7A66, 0xFF5EE6FF, 0xFFFFC857, 0xFF7DFF9B, 0xFFFF7AB6, 0xFFB28DFF, 0xFFFFFFFF};

    private final Properties p = new Properties();
    private final Path path = FabricLoader.getInstance().getConfigDir().resolve("saturnhud.properties");

    boolean on(String id) {
        return flag(id, DEFAULT_ON.contains("|" + id + "|"));
    }

    boolean flag(String key, boolean fallback) {
        return Boolean.parseBoolean(p.getProperty(key, Boolean.toString(fallback)));
    }

    void set(String key, boolean value) {
        p.setProperty(key, Boolean.toString(value));
        save();
    }

    int number(String key, int fallback) {
        try {
            return Integer.parseInt(p.getProperty(key, Integer.toString(fallback)).trim());
        } catch (NumberFormatException e) {
            LOG.warn("Invalid number for {}, using {}", key, fallback);
            return fallback;
        }
    }

    boolean placed(String id) { return p.containsKey(id + ".x"); }

    void move(String id, int x, int y) {
        p.setProperty(id + ".x", Integer.toString(x));
        p.setProperty(id + ".y", Integer.toString(y));
    }

    int accent() { return ACCENTS[Math.floorMod(number("theme", 0), ACCENTS.length)]; }

    void nextTheme() {
        p.setProperty("theme", Integer.toString(Math.floorMod(number("theme", 0) + 1, ACCENTS.length)));
        save();
    }

    float scale() { return Math.max(50, Math.min(150, number("scale", 100))) / 100f; }

    void nextScale() {
        int next = number("scale", 100) + 25;
        p.setProperty("scale", Integer.toString(next > 150 ? 50 : next));
        save();
    }

    void resetPositions() {
        for (String id : IDS) {
            p.remove(id + ".x");
            p.remove(id + ".y");
        }
        save();
    }

    void load() {
        try (InputStream in = Files.newInputStream(path)) {
            p.load(in);
        } catch (NoSuchFileException e) {
            LOG.info("No config yet, using defaults");
        } catch (IOException | IllegalArgumentException e) {
            LOG.warn("Could not read {}, using defaults", path, e);
        }
    }

    void save() {
        try {
            Files.createDirectories(path.getParent());
            Path temp = path.resolveSibling(path.getFileName() + ".tmp");
            try (OutputStream out = Files.newOutputStream(temp)) {
                p.store(out, "Saturn HUD");
            }
            Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            LOG.error("Could not save {}", path, e);
        }
    }
}
