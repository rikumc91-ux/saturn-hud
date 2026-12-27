package com.bloodclient.core;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CoreTest {
    private static final Logger LOG = LoggerFactory.getLogger("test");

    @Rule public TemporaryFolder tmp = new TemporaryFolder();

    private static final class Sample extends Module {
        final Setting<Integer> size = add(Setting.integer("size", 2, 1, 10));
        boolean failTick;
        Sample() { super("sample", "Sample", "Test module", Category.PVP); }
        @Override protected void onTick() {
            if (failTick) throw new IllegalStateException("boom");
        }
    }

    private static ModuleRegistry registry(Module m) {
        ModuleRegistry r = new ModuleRegistry(LOG);
        r.register(m);
        return r;
    }

    @Test public void persistsAcrossRestart() throws IOException {
        Path file = tmp.getRoot().toPath().resolve("c.json");
        Sample first = new Sample();
        ModuleRegistry r = registry(first);
        first.size.set(7);
        r.setEnabled(first, true);
        assertTrue(new ConfigManager(file, r, LOG).save());

        Sample second = new Sample();
        new ConfigManager(file, registry(second), LOG).load();
        assertTrue(second.enabled());
        assertEquals(Integer.valueOf(7), second.size.get());
    }

    @Test public void rejectsBadValuesAndKeepsUnknownModules() throws IOException {
        Path file = tmp.getRoot().toPath().resolve("c.json");
        Files.writeString(file, "{\"modules\":{\"future\":{\"enabled\":true},"
                + "\"sample\":{\"enabled\":\"yes\",\"settings\":{\"size\":99}}}}");
        Sample s = new Sample();
        ConfigManager c = new ConfigManager(file, registry(s), LOG);
        c.load();
        assertFalse(s.enabled());
        assertEquals(Integer.valueOf(2), s.size.get());
        assertTrue(c.save());
        assertTrue(Files.readString(file).contains("\"future\""));
    }

    @Test public void backsUpCorruptFile() throws IOException {
        Path file = tmp.getRoot().toPath().resolve("c.json");
        Files.writeString(file, "{not json");
        new ConfigManager(file, registry(new Sample()), LOG).load();
        assertFalse(Files.exists(file));
        assertEquals(1, tmp.getRoot().list().length);
    }

    @Test public void leavesNewerSchemaUntouched() throws IOException {
        Path file = tmp.getRoot().toPath().resolve("c.json");
        Files.writeString(file, "{\"schema\":99}");
        ConfigManager c = new ConfigManager(file, registry(new Sample()), LOG);
        c.load();
        assertFalse(c.save());
        assertEquals("{\"schema\":99}", Files.readString(file));
    }

    @Test public void disablesModuleThatThrows() {
        Sample s = new Sample();
        ModuleRegistry r = registry(s);
        r.setEnabled(s, true);
        s.failTick = true;
        r.tick();
        assertFalse(s.enabled());
    }
}
