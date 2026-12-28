package com.bloodclient.modules;

import com.bloodclient.Hooks;
import com.bloodclient.core.Category;
import com.bloodclient.core.Module;
import com.bloodclient.core.Setting;

public final class TimeChangerModule extends Module {
    private final Setting<Integer> hour = add(Setting.integer("hour", 12, 0, 23));

    public TimeChangerModule() {
        super("time_changer", "Time Changer", "Pick the sky's time of day", Category.VISUAL);
    }

    @Override protected void onEnable() { apply(); }

    @Override protected void onTick() { apply(); }

    @Override protected void onDisable() { Hooks.forcedTime = -1; }

    /** Tick 0 of a Minecraft day is 06:00. */
    private void apply() { Hooks.forcedTime = Math.floorMod(hour.get() - 6, 24) * 1000L; }
}
