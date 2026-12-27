package dev.lunar;

import java.util.Locale;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionResult;

/** Tracks hits for the combo and reach displays. Read only: it never changes an attack. */
final class Combat {
    private static final long TIMEOUT = 3_000_000_000L;
    private static int combo;
    private static double distance;
    private static long lastHit;

    private Combat() {}

    static void register() {
        AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (level.isClientSide() && player == Minecraft.getInstance().player) {
                distance = Math.sqrt(entity.getBoundingBox().distanceToSqr(player.getEyePosition()));
                combo = combo() + 1;
                lastHit = System.nanoTime();
            }
            return InteractionResult.PASS;
        });
    }

    /** Taking damage ends the combo. */
    static void tick(Minecraft mc) {
        if (mc.player == null || mc.player.hurtTime > 0) combo = 0;
    }

    static int combo() { return System.nanoTime() - lastHit > TIMEOUT ? 0 : combo; }

    static String reach() {
        if (System.nanoTime() - lastHit > TIMEOUT) return "Reach --";
        return String.format(Locale.ROOT, "Reach %.2f", distance);
    }
}
