package com.bloodclient.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;

/** JSON persistence with atomic writes, corrupt-file backup and unknown-entry preservation. */
public final class ConfigManager {
    private static final int SCHEMA = 1;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private final Path file;
    private final ModuleRegistry registry;
    private final Logger log;
    private final List<Setting<?>> globals = new ArrayList<>();
    private JsonObject root = new JsonObject();
    private boolean debug;
    private boolean writable = true;

    public ConfigManager(Path file, ModuleRegistry registry, Logger log) {
        this.file = file;
        this.registry = registry;
        this.log = log;
    }

    /** Registers a client-wide option (not owned by a module). Call before {@link #load()}. */
    public <T> Setting<T> addGlobal(Setting<T> setting) {
        globals.add(setting);
        return setting;
    }

    public boolean debug() { return debug; }

    public void load() {
        if (Files.notExists(file)) {
            log.info("No config at {}; using defaults", file);
            return;
        }
        try {
            root = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8)).getAsJsonObject();
        } catch (JsonParseException | IllegalStateException e) {
            log.error("Config {} is corrupt; backing it up and using defaults", file, e);
            backup();
            return;
        } catch (IOException e) {
            writable = false; // never overwrite a file that could not be read
            log.error("Cannot read config {}; changes will not be saved this session", file, e);
            return;
        }
        int schema = readInt(root.get("schema"), SCHEMA);
        if (schema > SCHEMA) {
            writable = false;
            log.warn("Config schema {} is newer than {}; leaving the file untouched", schema, SCHEMA);
            return;
        }
        debug = readBool(root.get("debug"), false);
        JsonObject global = child(root, "global");
        for (Setting<?> s : globals) {
            if (global.has(s.key()) && !s.fromJson(global.get(s.key()))) {
                log.warn("Ignoring invalid value for global.{}", s.key());
            }
        }
        JsonObject stored = child(root, "modules");
        for (Module module : registry.all()) {
            JsonObject entry = child(stored, module.id());
            JsonObject settings = child(entry, "settings");
            for (Setting<?> s : module.settings()) {
                if (settings.has(s.key()) && !s.fromJson(settings.get(s.key()))) {
                    log.warn("Ignoring invalid value for {}.{}", module.id(), s.key());
                }
            }
            registry.setEnabled(module, readBool(entry.get("enabled"), false));
        }
    }

    /** Returns false if nothing was written. */
    public boolean save() {
        if (!writable) return false;
        root.addProperty("schema", SCHEMA);
        root.addProperty("debug", debug);
        JsonObject global = child(root, "global");
        globals.forEach(s -> global.add(s.key(), s.toJson()));
        root.add("global", global);
        JsonObject stored = child(root, "modules");
        root.add("modules", stored);
        for (Module module : registry.all()) {
            JsonObject entry = new JsonObject();
            entry.addProperty("enabled", module.enabled());
            JsonObject settings = new JsonObject();
            module.settings().forEach(s -> settings.add(s.key(), s.toJson()));
            entry.add("settings", settings);
            stored.add(module.id(), entry);
        }
        try {
            Path dir = file.toAbsolutePath().getParent();
            Files.createDirectories(dir);
            Path temp = Files.createTempFile(dir, "bloodclient", ".tmp");
            try {
                Files.writeString(temp, GSON.toJson(root), StandardCharsets.UTF_8);
                try {
                    Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                } catch (AtomicMoveNotSupportedException e) {
                    Files.move(temp, file, StandardCopyOption.REPLACE_EXISTING);
                }
            } finally {
                Files.deleteIfExists(temp);
            }
            return true;
        } catch (IOException e) {
            log.error("Failed to save config {}", file, e);
            return false;
        }
    }

    private void backup() {
        try {
            Path target = file.resolveSibling(file.getFileName() + ".corrupt-" + System.currentTimeMillis());
            Files.move(file, target);
        } catch (IOException e) {
            writable = false;
            log.error("Backup failed; the corrupt config will not be overwritten", e);
        }
    }

    private static JsonObject child(JsonObject parent, String key) {
        JsonElement e = parent.get(key);
        return e != null && e.isJsonObject() ? e.getAsJsonObject() : new JsonObject();
    }

    private static boolean readBool(JsonElement e, boolean fallback) {
        return e != null && e.isJsonPrimitive() && e.getAsJsonPrimitive().isBoolean()
                ? e.getAsBoolean() : fallback;
    }

    private static int readInt(JsonElement e, int fallback) {
        return e != null && e.isJsonPrimitive() && e.getAsJsonPrimitive().isNumber()
                ? e.getAsInt() : fallback;
    }
}
