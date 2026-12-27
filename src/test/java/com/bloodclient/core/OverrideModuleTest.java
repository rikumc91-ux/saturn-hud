package com.bloodclient.core;

import static org.junit.Assert.assertEquals;

import java.util.concurrent.atomic.AtomicReference;
import org.junit.Test;
import org.slf4j.LoggerFactory;

public class OverrideModuleTest {
    private final AtomicReference<Double> option = new AtomicReference<>(0.3);
    private final Setting<String> backup = Setting.text("restore.x", "");
    private boolean held = true;

    private OverrideModule<Double> module() {
        return new OverrideModule<>("x", "X", "test", Category.VISUAL, option::get, option::set,
                1.0, Double::valueOf, backup, () -> held);
    }

    private static ModuleRegistry registry(Module m) {
        ModuleRegistry r = new ModuleRegistry(LoggerFactory.getLogger("test"));
        r.register(m);
        return r;
    }

    @Test public void appliesAndRestores() {
        OverrideModule<Double> m = module();
        ModuleRegistry r = registry(m);
        r.setEnabled(m, true);
        assertEquals(Double.valueOf(1.0), option.get());
        held = false;
        r.tick();
        assertEquals(Double.valueOf(0.3), option.get());
    }

    @Test public void keepsOriginalAcrossRestart() {
        OverrideModule<Double> first = module();
        registry(first).setEnabled(first, true);
        OverrideModule<Double> second = module();
        ModuleRegistry r = registry(second);
        r.setEnabled(second, true);
        r.setEnabled(second, false);
        assertEquals(Double.valueOf(0.3), option.get());
    }
}
