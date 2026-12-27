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
import net.minecraft.resources.Identifier;

public class LunarClient implements ClientModInitializer {
    static final Config config = new Config();
    static final ArrayDeque<Long> left = new ArrayDeque<>(), right = new ArrayDeque<>();
    static boolean attack, use;

    @Override
    public void onInitializeClient() {
        config.load();
        var key = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.lunarclient.menu",
                InputConstants.Type.KEYBOARD, InputConstants.KEY_RSHIFT,
                KeyMapping.Category.register(Identifier.fromNamespaceAndPath("lunarclient", "main"))));

        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (key.consumeClick()) if (mc.gui.screen() == null) mc.gui.setScreen(new LunarScreen());
        });

        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath("lunarclient", "hud"), (g, t) -> {
            var mc = Minecraft.getInstance();
            if (mc.player == null) return;
            sampleClicks(mc);
            if (mc.gui.screen() instanceof HudEditorScreen) return;
            for (String id : Config.IDS)
                if (config.on(id)) Hud.draw(g, mc, id);
        });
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
