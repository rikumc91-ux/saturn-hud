package com.bloodclient;

import com.bloodclient.core.ConfigManager;
import com.bloodclient.core.ModuleRegistry;
import com.bloodclient.core.Setting;
import com.bloodclient.core.Theme;
import com.bloodclient.modules.Catalog;
import com.bloodclient.modules.InputTracker;
import com.bloodclient.ui.HudRenderer;
import com.bloodclient.ui.ModuleScreen;
import com.bloodclient.ui.UiContext;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class BloodClient implements ClientModInitializer {
    private static final Logger LOG = LoggerFactory.getLogger("BloodClient");

    @Override
    public void onInitializeClient() {
        ModuleRegistry registry = new ModuleRegistry(LOG);
        InputTracker input = new InputTracker();
        ConfigManager config = new ConfigManager(
                FabricLoader.getInstance().getConfigDir().resolve("bloodclient.json"), registry, LOG);
        Setting<String> theme = config.addGlobal(Setting.text("theme", Theme.BLOOD.id()));
        UiContext ui = new UiContext(registry, config, theme);

        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("bloodclient", "main"));
        KeyMapping menuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.bloodclient.menu", InputConstants.Type.KEYBOARD, InputConstants.KEY_RSHIFT, category));
        KeyMapping zoomKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.bloodclient.zoom", InputConstants.Type.KEYBOARD, InputConstants.KEY_C, category));
        Catalog.register(registry, config, input, zoomKey);

        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("bloodclient", "input"),
                input::sample);
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("bloodclient", "hud"),
                new HudRenderer(ui)::render);

        ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
            config.load();
            if (config.debug() || Boolean.getBoolean("bloodclient.debug")) {
                LOG.info("Debug: {} modules registered", registry.all().size());
                registry.all().forEach(m -> LOG.info("Debug: {} enabled={}", m.id(), m.enabled()));
            }
            config.save();
            LOG.info("Blood Client ready");
        });
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.consumeClick()) {
                if (client.gui.screen() == null) {
                    client.gui.setScreen(new ModuleScreen(ui, null));
                }
            }
            registry.tick();
        });
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> config.save());
    }
}
