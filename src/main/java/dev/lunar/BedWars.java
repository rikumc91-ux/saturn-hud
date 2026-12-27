package dev.lunar;

import java.util.Locale;
import java.util.regex.Pattern;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.PrimedTnt;

/** Match stats read from Hypixel-style English server messages, plus a TNT fuse timer. */
final class BedWars {
    static int kills, finals, beds, deaths;
    private static long started;

    private BedWars() {}

    static void register() {
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (!overlay) read(message.getString().replaceAll("\u00a7.", "").trim());
        });
    }

    private static void read(String line) {
        var player = Minecraft.getInstance().player;
        // Lines with a colon are player chat, which must not change the counters.
        if (player == null || line.contains(":")) return;
        if (line.startsWith("Protect your bed and destroy")) {
            kills = finals = beds = deaths = 0;
            started = System.nanoTime();
            return;
        }
        String me = Pattern.quote(player.getGameProfile().name());
        if (line.startsWith("BED DESTRUCTION")) {
            if (Pattern.compile("\\bby " + me + "\\b").matcher(line).find()) beds++;
            return;
        }
        boolean finalKill = line.endsWith("FINAL KILL!");
        if (Pattern.compile("^" + me + " .*(\\.|FINAL KILL!)$").matcher(line).find()) {
            if (!line.contains("disconnected") && !line.contains("reconnected")) deaths++;
        } else if (Pattern.compile("\\b(by|for|of) " + me + "('s [^.]*)?\\.").matcher(line).find()) {
            if (finalKill) finals++;
            else kills++;
        }
    }

    static String gameTime() {
        if (started == 0) return "Game --:--";
        long s = (System.nanoTime() - started) / 1_000_000_000L;
        return String.format(Locale.ROOT, "Game %02d:%02d", s / 60, s % 60);
    }

    /** Shortest fuse among primed TNT that is close and in line of sight. */
    static String tnt(Minecraft mc) {
        int fuse = Integer.MAX_VALUE;
        for (Entity entity : mc.level.entitiesForRendering()) {
            if (entity instanceof PrimedTnt tnt && tnt.distanceToSqr(mc.player) < 256 && mc.player.hasLineOfSight(tnt))
                fuse = Math.min(fuse, tnt.getFuse());
        }
        return fuse == Integer.MAX_VALUE ? "TNT --" : String.format(Locale.ROOT, "TNT %.1fs", fuse / 20f);
    }
}
