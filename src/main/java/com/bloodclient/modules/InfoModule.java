package com.bloodclient.modules;

import com.bloodclient.core.Category;
import com.bloodclient.core.HudModule;
import java.util.function.Supplier;

/** A one-line HUD readout backed by a supplier. */
final class InfoModule extends HudModule {
    private final Supplier<String> source;

    InfoModule(String id, String name, String description, Category category,
               int slot, Supplier<String> source) {
        super(id, name, description, category,
                0.2 + 0.25 * (slot / 12), 0.02 + 0.07 * (slot % 12));
        this.source = source;
    }

    @Override
    public String text() { return source.get(); }
}
