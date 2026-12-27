package com.bloodclient.core;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Predicate;

/** A typed, validated, persistable module option. */
public final class Setting<T> {
    private final String key;
    private final T defaultValue;
    private final Predicate<T> validator;
    private final Function<T, JsonPrimitive> encoder;
    private final Function<JsonPrimitive, T> decoder;
    private T value;

    private Setting(String key, T defaultValue, Predicate<T> validator,
                    Function<T, JsonPrimitive> encoder, Function<JsonPrimitive, T> decoder) {
        this.key = Objects.requireNonNull(key, "key");
        this.defaultValue = Objects.requireNonNull(defaultValue, "defaultValue");
        this.validator = validator;
        this.encoder = encoder;
        this.decoder = decoder;
        if (!validator.test(defaultValue)) {
            throw new IllegalArgumentException("Invalid default for setting " + key);
        }
        this.value = defaultValue;
    }

    public static Setting<Boolean> bool(String key, boolean def) {
        return new Setting<>(key, def, v -> true, JsonPrimitive::new,
                p -> p.isBoolean() ? p.getAsBoolean() : null);
    }

    public static Setting<Integer> integer(String key, int def, int min, int max) {
        return new Setting<>(key, def, v -> v >= min && v <= max, JsonPrimitive::new, p -> {
            if (!p.isNumber()) return null;
            double d = p.getAsDouble();
            return d == Math.rint(d) && d >= min && d <= max ? (int) d : null;
        });
    }

    public static Setting<Double> decimal(String key, double def, double min, double max) {
        return new Setting<>(key, def, v -> v >= min && v <= max, JsonPrimitive::new,
                p -> p.isNumber() ? p.getAsDouble() : null);
    }

    public static Setting<String> text(String key, String def) {
        return new Setting<>(key, def, v -> v.length() <= 256, JsonPrimitive::new,
                p -> p.isString() ? p.getAsString() : null);
    }

    public String key() { return key; }

    public T get() { return value; }

    public void set(T newValue) {
        if (newValue == null || !validator.test(newValue)) {
            throw new IllegalArgumentException("Invalid value for " + key + ": " + newValue);
        }
        value = newValue;
    }

    public void reset() { value = defaultValue; }

    JsonElement toJson() { return encoder.apply(value); }

    /** Applies a stored value. Returns false (and keeps the current value) if unusable. */
    boolean fromJson(JsonElement json) {
        if (json == null || !json.isJsonPrimitive()) return false;
        T decoded = decoder.apply(json.getAsJsonPrimitive());
        if (decoded == null || !validator.test(decoded)) return false;
        value = decoded;
        return true;
    }
}
