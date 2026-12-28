package com.bloodclient.core;

/** A module that draws one line of text on the HUD. Position and size persist as settings. */
public abstract class HudModule extends Module {
    public final Setting<Double> x;
    public final Setting<Double> y;
    public final Setting<Double> scale;
    public final Setting<Boolean> background;
    public final Setting<Boolean> shadow;

    protected HudModule(String id, String name, String description, Category category,
                        double defaultX, double defaultY) {
        super(id, name, description, category);
        x = add(Setting.decimal("x", defaultX, 0.0, 1.0));
        y = add(Setting.decimal("y", defaultY, 0.0, 1.0));
        scale = add(Setting.decimal("scale", 1.0, 0.5, 3.0));
        background = add(Setting.bool("background", true));
        shadow = add(Setting.bool("shadow", true));
    }

    public void resetLayout() {
        x.reset();
        y.reset();
        scale.reset();
    }

    public void resize(double delta) {
        double next = Math.round((scale.get() + delta) * 10.0) / 10.0;
        scale.set(Math.max(0.5, Math.min(3.0, next)));
    }

    /** Current HUD text; empty when the game has no data to show. */
    public abstract String text();

    /** Text shown in the editor when {@link #text()} is empty. */
    public String preview() { return name(); }
}
