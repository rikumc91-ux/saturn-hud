package com.bloodclient.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/** Base class for every feature. Only {@link ModuleRegistry} changes its enabled state. */
public abstract class Module {
    private final String id;
    private final String name;
    private final String description;
    private final Category category;
    private final List<Setting<?>> settings = new ArrayList<>();
    boolean enabled;

    protected Module(String id, String name, String description, Category category) {
        if (id == null || !id.matches("[a-z0-9_]+")) {
            throw new IllegalArgumentException("Module id must match [a-z0-9_]+: " + id);
        }
        this.id = id;
        this.name = Objects.requireNonNull(name, "name");
        this.description = Objects.requireNonNull(description, "description");
        this.category = Objects.requireNonNull(category, "category");
    }

    protected final <T> Setting<T> add(Setting<T> setting) {
        if (settings.stream().anyMatch(s -> s.key().equals(setting.key()))) {
            throw new IllegalArgumentException("Duplicate setting: " + setting.key());
        }
        settings.add(setting);
        return setting;
    }

    public final String id() { return id; }
    public final String name() { return name; }
    public final String description() { return description; }
    public final Category category() { return category; }
    public final boolean enabled() { return enabled; }
    public final List<Setting<?>> settings() { return Collections.unmodifiableList(settings); }

    protected void onEnable() {}
    protected void onDisable() {}
    protected void onTick() {}
}
