package dev.lunar;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.ArrayDeque;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public class LunarClient implements ClientModInitializer {
    static final Config config = new Config();
    static final ArrayDeque<Long> left = new ArrayDeque<>(), right = new ArrayDeque<>();
    static double speed;
    static long stopwatchStart = System.nanoTime();
    static String deathPoint = "No death yet";
    private static boolean attack, use;
    private static double lastX, lastZ;
    private static Integer savedFov;
    private static boolean addedNightVision;

    @Override
    public void onInitializeClient() {
        config.load();
        Combat.register();
        BedWars.register();
        var category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("lunarclient", "main"));
        var menu = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.lunarclient.menu",
                InputConstants.Type.KEYBOARD, InputConstants.KEY_RSHIFT, category));
        var zoom = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.lunarclient.zoom",
                InputConstants.Type.KEYBOARD, InputConstants.KEY_C, category));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (menu.consumeClick())
                if (mc.gui.screen() == null) mc.gui.setScreen(new LunarScreen(null));
            if (!MainMenuScreen.vanilla && config.flag("titleScreen", true) && mc.gui.screen() != null && mc.gui.screen().getClass() == TitleScreen.class)
                mc.gui.setScreen(new MainMenuScreen());
            zoom(mc, config.on("Zoom") && zoom.isDown() && mc.gui.screen() == null);
            autoSprint(mc);
            Combat.tick(mc);
            if (!config.on("Stopwatch")) stopwatchStart = System.nanoTime();
            fullbright(mc);
            if (mc.player != null) {
                if (mc.player.isDeadOrDying())
                    deathPoint = "Died at " + mc.player.getBlockX() + " / " + mc.player.getBlockY()
                            + " / " + mc.player.getBlockZ();
                speed = Math.hypot(mc.player.getX() - lastX, mc.player.getZ() - lastZ) * 20;
                lastX = mc.player.getX();
                lastZ = mc.player.getZ();
            }
        });

        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath("lunarclient", "hud"), (g, t) -> {
            var mc = Minecraft.getInstance();
            if (mc.player == null) return;
            sampleClicks(mc);
            if (mc.gui.screen() instanceof HudEditorScreen) return;
            Hud.drawAll(g, mc, false);
            if (config.on("Crosshair") && mc.gui.screen() == null) Hud.crosshair(g);
        });
    }

    private static void autoSprint(Minecraft mc) {
        var player = mc.player;
        if (player == null || !config.on("Auto Sprint")) return;
        if (mc.gui.screen() == null && mc.options.keyUp.isDown() && !player.isShiftKeyDown()
                && !player.isUsingItem() && !player.horizontalCollision
                && player.getFoodData().getFoodLevel() > 6)
            player.setSprinting(true);
    }

    /** Client-only night vision. A real effect from the server is never removed. */
    private static void fullbright(Minecraft mc) {
        var player = mc.player;
        if (player == null) {
            addedNightVision = false;
            return;
        }
        if (config.on("Fullbright")) {
            if (!player.hasEffect(MobEffects.NIGHT_VISION)) {
                player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION,
                        MobEffectInstance.INFINITE_DURATION, 0, false, false, false));
                addedNightVision = true;
            }
        } else if (addedNightVision) {
            player.removeEffect(MobEffects.NIGHT_VISION);
            addedNightVision = false;
        }
    }

    /** Narrows the field of view while the zoom key is held, then restores it. */
    private static void zoom(Minecraft mc, boolean held) {
        if (held && savedFov == null) {
            savedFov = mc.options.fov().get();
            mc.options.fov().set(30);
        } else if (!held && savedFov != null) {
            mc.options.fov().set(savedFov);
            savedFov = null;
        }
    }

    private static void sampleClicks(Minecraft mc) {
        long now = System.nanoTime();
        boolean a = mc.options.keyAttack.isDown(), b = mc.options.keyUse.isDown();
        if (mc.gui.screen() == null) {
            if (a && !attack) left.add(now);
            if (b && !use) right.add(now);
        }
        attack = a;
        use = b;
        for (var queue : java.util.List.of(left, right))
            while (!queue.isEmpty() && now - queue.peek() > 1_000_000_000L) queue.remove();
    }
}
