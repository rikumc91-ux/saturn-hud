package com.bloodclient.modules;

import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionResult;
import java.util.Locale;

/** Remembers the distance of your last hit for the display. It never changes an attack. */
final class ReachTracker {
    private static final long TIMEOUT = 3_000_000_000L;
    private double distance;
    private long lastHit;
    private boolean hasHit;

    ReachTracker() {
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (level.isClientSide() && player == Minecraft.getInstance().player) {
                distance = Math.sqrt(entity.getBoundingBox().distanceToSqr(player.getEyePosition()));
                lastHit = System.nanoTime();
                hasHit = true;
            }
            return InteractionResult.PASS;
        });
    }

    String text() {
        if (!hasHit || System.nanoTime() - lastHit > TIMEOUT) return "Reach --";
        return String.format(Locale.ROOT, "Reach %.2f", distance);
    }
}
