package com.bloodclient.modules;

import com.bloodclient.core.Category;
import com.bloodclient.core.HudModule;

public final class MemoryModule extends HudModule {
    private static final long MIB = 1024L * 1024L;

    public MemoryModule() {
        super("memory", "Memory Usage", "Java heap in use", Category.PERFORMANCE, 0.01, 0.34);
    }

    @Override
    public String text() {
        Runtime runtime = Runtime.getRuntime();
        long used = runtime.totalMemory() - runtime.freeMemory();
        long max = runtime.maxMemory();
        return "RAM " + used / MIB + " / " + max / MIB + " MB (" + used * 100 / max + "%)";
    }
}
