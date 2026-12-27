package dev.lunar;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

class Config {
    static final Logger LOG = LoggerFactory.getLogger("saturnhud");
    static final String[] IDS = {"FPS", "Coordinates", "CPS", "Keystrokes", "Clock", "Watermark",
            "Ping", "Direction", "Resources", "Durability", "Session"};
    static final int[] ACCENTS = {0xFFD9ECFF, 0xFFFFD27F, 0xFF9CFFB0, 0xFFFF9CC8};

    final Properties p = new Properties();
    final Path path = FabricLoader.getInstance().getConfigDir().resolve("lunarclient.properties");

    boolean on(String id) {
        return Boolean.parseBoolean(p.getProperty(id, Boolean.toString(id.equals("FPS") || id.equals("Watermark"))));
    }

    int number(String key, int fallback) {
        try {
            return Integer.parseInt(p.getProperty(key, Integer.toString(fallback)).trim());
        } catch (NumberFormatException e) {
            LOG.warn("Invalid number for {}, using {}", key, fallback);
            return fallback;
        }
    }

    int x(String id) { return number(id + ".x", 8); }

    int y(String id) {
        for (int i = 0; i < IDS.length; i++)
            if (IDS[i].equals(id)) return number(id + ".y", 8 + i * 15);
        return number(id + ".y", 8);
    }

    int accent() { return ACCENTS[Math.floorMod(number("theme", 0), ACCENTS.length)]; }

    void move(String id, int x, int y) {
        p.setProperty(id + ".x", Integer.toString(x));
        p.setProperty(id + ".y", Integer.toString(y));
    }

    void nextTheme() {
        p.setProperty("theme", Integer.toString(Math.floorMod(number("theme", 0) + 1, ACCENTS.length)));
        save();
    }

    void resetPositions() {
        for (String id : IDS) {
            p.remove(id + ".x");
            p.remove(id + ".y");
        }
        save();
    }

    void toggle(String id) {
        p.setProperty(id, Boolean.toString(!on(id)));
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
