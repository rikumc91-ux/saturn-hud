package com.bloodclient.core;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import org.slf4j.Logger;

/** Owns module registration, lifecycle, tick dispatch and search. Client thread only. */
public final class ModuleRegistry {
    private final Map<String, Module> modules = new LinkedHashMap<>();
    private final Logger log;

    public ModuleRegistry(Logger log) { this.log = log; }

    public void register(Module module) {
        if (modules.putIfAbsent(module.id(), module) != null) {
            throw new IllegalStateException("Duplicate module id: " + module.id());
        }
    }

    public Collection<Module> all() { return List.copyOf(modules.values()); }

    public Optional<Module> find(String id) { return Optional.ofNullable(modules.get(id)); }

    /** Case-insensitive search over name and description. A null category means all. */
    public List<Module> search(String query, Category category) {
        String needle = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        return modules.values().stream()
                .filter(m -> category == null || m.category() == category)
                .filter(m -> (m.name() + " " + m.description()).toLowerCase(Locale.ROOT).contains(needle))
                .toList();
    }

    /** Returns true if the module ends up in the requested state. */
    public boolean setEnabled(Module module, boolean enable) {
        if (module.enabled == enable) return true;
        try {
            if (enable) module.onEnable(); else module.onDisable();
            module.enabled = enable;
            log.debug("Module {} enabled={}", module.id(), enable);
            return true;
        } catch (RuntimeException e) {
            log.error("Module {} failed to {}", module.id(), enable ? "enable" : "disable", e);
            if (enable) safeDisable(module);
            module.enabled = false;
            return !enable;
        }
    }

    public void tick() {
        for (Module module : modules.values()) {
            if (!module.enabled) continue;
            try {
                module.onTick();
            } catch (RuntimeException e) {
                log.error("Module {} threw during tick; disabling it", module.id(), e);
                safeDisable(module);
                module.enabled = false;
            }
        }
    }

    private void safeDisable(Module module) {
        try {
            module.onDisable();
        } catch (RuntimeException e) {
            log.error("Module {} failed during cleanup", module.id(), e);
        }
    }
}
