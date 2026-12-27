package com.bloodclient.core;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * Temporarily overrides one vanilla option and restores it afterwards. The previous value is
 * kept in a persisted setting, so it survives a restart or crash.
 */
public final class OverrideModule<T> extends Module {
    private final Supplier<T> getter;
    private final Consumer<T> setter;
    private final T target;
    private final Function<String, T> parser;
    private final Setting<String> backup;
    private final BooleanSupplier active;

    public OverrideModule(String id, String name, String description, Category category,
                          Supplier<T> getter, Consumer<T> setter, T target,
                          Function<String, T> parser, Setting<String> backup,
                          BooleanSupplier active) {
        super(id, name, description, category);
        this.getter = getter;
        this.setter = setter;
        this.target = target;
        this.parser = parser;
        this.backup = backup;
        this.active = active;
    }

    @Override protected void onEnable() { sync(); }

    @Override protected void onTick() { sync(); }

    @Override protected void onDisable() { release(); }

    private void sync() {
        if (!active.getAsBoolean()) {
            release();
        } else if (backup.get().isEmpty()) {
            backup.set(String.valueOf(getter.get()));
            setter.accept(target);
        }
    }

    private void release() {
        if (backup.get().isEmpty()) return;
        setter.accept(parser.apply(backup.get()));
        backup.reset();
    }
}
