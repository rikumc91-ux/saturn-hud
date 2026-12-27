package com.bloodclient.core;

import static org.junit.Assert.assertEquals;

import java.io.IOException;
import java.nio.file.Path;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.slf4j.LoggerFactory;

public class HudTest {
    @Rule public TemporaryFolder tmp = new TemporaryFolder();

    @Test public void snapsAndClamps() {
        assertEquals(0, HudLayout.snap(4, 200, 50, 6));
        assertEquals(75, HudLayout.snap(72, 200, 50, 6));
        assertEquals(150, HudLayout.snap(400, 200, 50, 6));
        assertEquals(30, HudLayout.snap(30, 200, 50, 6));
        assertEquals(0, HudLayout.snap(10, 40, 50, 6));
    }

    @Test public void fractionRoundTrips() {
        assertEquals(37, HudLayout.toPixel(HudLayout.toFraction(37, 320, 60), 320, 60));
        assertEquals(0.0, HudLayout.toFraction(5, 40, 50), 0.0);
    }

    @Test public void persistsThemeAndRejectsUnknown() throws IOException {
        Path file = tmp.getRoot().toPath().resolve("c.json");
        var log = LoggerFactory.getLogger("test");
        ConfigManager first = new ConfigManager(file, new ModuleRegistry(log), log);
        first.addGlobal(Setting.text("theme", "blood")).set("charcoal");
        first.save();
        ConfigManager second = new ConfigManager(file, new ModuleRegistry(log), log);
        Setting<String> theme = second.addGlobal(Setting.text("theme", "blood"));
        second.load();
        assertEquals(Theme.CHARCOAL, Theme.byId(theme.get()));
        assertEquals(Theme.BLOOD, Theme.byId("nope"));
    }
}
