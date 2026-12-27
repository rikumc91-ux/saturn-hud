package dev.lunar;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

class Hud {
    static final long START = System.nanoTime();

    static String text(Minecraft mc, String id) {
        if (mc.player == null) return id;
        return switch (id) {
            case "FPS" -> mc.getFps() + " FPS";
            case "Coordinates" -> String.format(Locale.ROOT, "XYZ %.0f / %.0f / %.0f",
                    mc.player.getX(), mc.player.getY(), mc.player.getZ());
            case "CPS" -> LunarClient.left.size() + " | " + LunarClient.right.size() + " CPS";
            case "Keystrokes" -> (mc.options.keyUp.isDown() ? "[W] " : " W  ")
                    + (mc.options.keyLeft.isDown() ? "[A] " : " A  ")
                    + (mc.options.keyDown.isDown() ? "[S] " : " S  ")
                    + (mc.options.keyRight.isDown() ? "[D] " : " D  ")
                    + (mc.options.keyJump.isDown() ? "[SPACE]" : " SPACE ");
            case "Clock" -> LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
            case "Ping" -> ping(mc);
            case "Direction" -> "Facing " + mc.player.getDirection().getName().toUpperCase(Locale.ROOT);
            case "Resources" -> "Iron " + count(mc, Items.IRON_INGOT) + "  Gold " + count(mc, Items.GOLD_INGOT)
                    + "  Diamond " + count(mc, Items.DIAMOND) + "  Emerald " + count(mc, Items.EMERALD);
            case "Durability" -> durability(mc.player.getMainHandItem());
            case "Session" -> session();
            default -> "SATURN HUD";
        };
    }

    static String ping(Minecraft mc) {
        var connection = mc.getConnection();
        if (connection == null) return "Ping --";
        var info = connection.getPlayerInfo(mc.player.getUUID());
        return info == null ? "Ping --" : "Ping " + info.getLatency() + " ms";
    }

    static int count(Minecraft mc, Item item) {
        var inventory = mc.player.getInventory();
        int total = 0;
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.is(item)) total += stack.getCount();
        }
        return total;
    }

    static String durability(ItemStack stack) {
        if (stack.isEmpty() || !stack.isDamageableItem()) return "Durability --";
        return "Durability " + (stack.getMaxDamage() - stack.getDamageValue()) + " / " + stack.getMaxDamage();
    }

    static String session() {
        long s = (System.nanoTime() - START) / 1_000_000_000L;
        return String.format(Locale.ROOT, "Session %02d:%02d:%02d", s / 3600, s / 60 % 60, s % 60);
    }

    static int width(Minecraft mc, String id) { return mc.font.width(text(mc, id)) + 8; }

    static void draw(GuiGraphicsExtractor g, Minecraft mc, String id) {
        String s = text(mc, id);
        int w = mc.font.width(s) + 8;
        int x = Math.max(0, Math.min(LunarClient.config.x(id), g.guiWidth() - w));
        int y = Math.max(0, Math.min(LunarClient.config.y(id), g.guiHeight() - 12));
        g.fill(x, y, x + w, y + 12, 0x99101620);
        g.fill(x, y, x + 1, y + 12, LunarClient.config.accent());
        g.text(mc.font, s, x + 4, y + 2, LunarClient.config.accent(), true);
    }
}
