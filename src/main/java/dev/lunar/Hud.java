package dev.lunar;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** Lays out, measures and draws every HUD module. */
class Hud {
    private static final long START = System.nanoTime();
    private static final int PANEL = 0x8C0A0D16;
    private static final EquipmentSlot[] GEAR = {EquipmentSlot.HEAD, EquipmentSlot.CHEST,
            EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND};
    private static final float[] PRESS = new float[7];
    private static long lastFrame = System.nanoTime();

    record Box(int x, int y, int w, int h) {
        boolean contains(double px, double py) { return px >= x && px < x + w && py >= y && py < y + h; }
    }

    static int[] size(Minecraft mc, String id) {
        return switch (id) {
            case "Keystrokes" -> new int[] {88, 106};
            case "Armor" -> new int[] {54, Math.max(1, gear(mc).size()) * 18 + 2};
            case "Potions" -> new int[] {110, Math.max(1, effects(mc).size()) * 12 + 2};
            default -> new int[] {mc.font.width(text(mc, id)) + 12, 14};
        };
    }

    /** Screen position in real GUI pixels, after scaling and clamping. */
    static Box box(Minecraft mc, String id, int screenW, int screenH) {
        float scale = LunarClient.config.scale();
        int[] size = size(mc, id);
        int w = Math.round(size[0] * scale), h = Math.round(size[1] * scale);
        int x, y;
        if (LunarClient.config.placed(id)) {
            x = LunarClient.config.number(id + ".x", 4);
            y = LunarClient.config.number(id + ".y", 4);
        } else if (id.equals("Keystrokes")) {
            x = 4;
            y = screenH / 2 - 20;
        } else if (id.equals("Armor")) {
            x = screenW - w - 4;
            y = screenH / 2 - h / 2;
        } else if (id.equals("Potions")) {
            x = screenW - w - 4;
            y = screenH - h - 30;
        } else {
            int index = 0;
            for (String other : Config.IDS) {
                if (other.equals(id)) break;
                if (LunarClient.config.on(other) && !other.equals("Keystrokes") && !other.equals("Armor")
                        && !other.equals("Potions")) index++;
            }
            int step = Math.max(1, Math.round(16 * scale));
            int rows = Math.max(1, (screenH - 40) / step);
            x = 4 + (index / rows) * Math.round(120 * scale);
            y = 4 + (index % rows) * step;
        }
        return new Box(Math.max(0, Math.min(x, screenW - w)), Math.max(0, Math.min(y, screenH - h)), w, h);
    }

    static void drawAll(GuiGraphicsExtractor g, Minecraft mc, boolean editing) {
        long now = System.nanoTime();
        float step = Math.min(1f, (now - lastFrame) / 90_000_000f);
        lastFrame = now;
        KeyMapping[] keys = {mc.options.keyUp, mc.options.keyLeft, mc.options.keyDown, mc.options.keyRight,
                mc.options.keyAttack, mc.options.keyUse, mc.options.keyJump};
        for (int i = 0; i < keys.length; i++)
            PRESS[i] += ((keys[i].isDown() ? 1f : 0f) - PRESS[i]) * step;

        float scale = LunarClient.config.scale();
        for (String id : Config.IDS) {
            if (!LunarClient.config.on(id)) continue;
            Box box = box(mc, id, g.guiWidth(), g.guiHeight());
            g.pose().pushMatrix();
            g.pose().translate(box.x(), box.y());
            g.pose().scale(scale, scale);
            int[] size = size(mc, id);
            switch (id) {
                case "Keystrokes" -> keystrokes(g, mc);
                case "Armor" -> armor(g, mc, editing);
                case "Potions" -> potions(g, mc, editing);
                default -> label(g, mc, text(mc, id), size[0]);
            }
            g.pose().popMatrix();
            if (editing) outline(g, box, LunarClient.config.accent());
        }
    }

    private static void outline(GuiGraphicsExtractor g, Box b, int color) {
        g.fill(b.x(), b.y(), b.x() + b.w(), b.y() + 1, color);
        g.fill(b.x(), b.y() + b.h() - 1, b.x() + b.w(), b.y() + b.h(), color);
        g.fill(b.x(), b.y(), b.x() + 1, b.y() + b.h(), color);
        g.fill(b.x() + b.w() - 1, b.y(), b.x() + b.w(), b.y() + b.h(), color);
    }

    private static void label(GuiGraphicsExtractor g, Minecraft mc, String s, int w) {
        Draw.round(g, 0, 0, w, 14, PANEL);
        g.text(mc.font, s, 6, 3, LunarClient.config.accent(), true);
    }

    private static void key(GuiGraphicsExtractor g, Minecraft mc, int index, String name, String sub,
                            int x, int y, int w, int h) {
        float t = PRESS[index];
        Draw.round(g, x, y, w, h, Draw.mix(PANEL, Draw.alpha(LunarClient.config.accent(), 0.92f), t));
        int color = Draw.mix(0xFFFFFFFF, 0xFF0A0D16, t);
        Draw.centered(g, mc.font, name, x + w / 2, y + (sub == null ? (h - 8) / 2 : 3), color);
        if (sub != null) Draw.centered(g, mc.font, sub, x + w / 2, y + 12, color);
    }

    private static void keystrokes(GuiGraphicsExtractor g, Minecraft mc) {
        key(g, mc, 0, "W", null, 30, 0, 28, 28);
        key(g, mc, 1, "A", null, 0, 30, 28, 28);
        key(g, mc, 2, "S", null, 30, 30, 28, 28);
        key(g, mc, 3, "D", null, 60, 30, 28, 28);
        key(g, mc, 4, "LMB", LunarClient.left.size() + " CPS", 0, 60, 43, 26);
        key(g, mc, 5, "RMB", LunarClient.right.size() + " CPS", 45, 60, 43, 26);
        float t = PRESS[6];
        Draw.round(g, 0, 88, 88, 18, Draw.mix(PANEL, Draw.alpha(LunarClient.config.accent(), 0.92f), t));
        g.fill(28, 96, 60, 98, Draw.mix(0xFFFFFFFF, 0xFF0A0D16, t));
    }

    private static List<ItemStack> gear(Minecraft mc) {
        List<ItemStack> out = new ArrayList<>();
        if (mc.player == null) return out;
        for (EquipmentSlot slot : GEAR) {
            ItemStack stack = mc.player.getItemBySlot(slot);
            if (!stack.isEmpty()) out.add(stack);
        }
        return out;
    }

    private static void armor(GuiGraphicsExtractor g, Minecraft mc, boolean editing) {
        List<ItemStack> items = gear(mc);
        if (items.isEmpty()) {
            if (editing) label(g, mc, "Armor", 54);
            return;
        }
        Draw.round(g, 0, 0, 54, items.size() * 18 + 2, PANEL);
        int y = 2;
        for (ItemStack stack : items) {
            g.item(stack, 2, y);
            if (stack.isDamageableItem()) {
                int left = stack.getMaxDamage() - stack.getDamageValue();
                float health = left / (float) Math.max(1, stack.getMaxDamage());
                int color = Draw.mix(0xFFFF5555, 0xFF7DFF9B, Math.max(0, Math.min(1, health)));
                g.text(mc.font, Integer.toString(left), 22, y + 4, color, true);
            } else {
                g.text(mc.font, "x" + stack.getCount(), 22, y + 4, 0xFFFFFFFF, true);
            }
            y += 18;
        }
    }

    private static List<MobEffectInstance> effects(Minecraft mc) {
        return mc.player == null ? List.of() : new ArrayList<>(mc.player.getActiveEffects());
    }

    private static void potions(GuiGraphicsExtractor g, Minecraft mc, boolean editing) {
        List<MobEffectInstance> active = effects(mc);
        if (active.isEmpty()) {
            if (editing) label(g, mc, "Potions", 110);
            return;
        }
        Draw.round(g, 0, 0, 110, active.size() * 12 + 2, PANEL);
        int y = 3;
        for (MobEffectInstance effect : active) {
            String name = effect.getEffect().value().getDisplayName().getString();
            if (effect.getAmplifier() > 0) name += " " + (effect.getAmplifier() + 1);
            String time = effect.isInfiniteDuration() ? "--"
                    : String.format(Locale.ROOT, "%d:%02d", effect.getDuration() / 1200, effect.getDuration() / 20 % 60);
            g.text(mc.font, mc.font.plainSubstrByWidth(name, 74), 4, y, LunarClient.config.accent(), true);
            g.text(mc.font, time, 106 - mc.font.width(time), y, 0xFFFFFFFF, true);
            y += 12;
        }
    }

    private static String text(Minecraft mc, String id) {
        if (id.equals("Watermark")) return "NOVA CLIENT";
        if (mc.player == null || mc.level == null) return id;
        return switch (id) {
            case "FPS" -> mc.getFps() + " FPS";
            case "CPS" -> LunarClient.left.size() + " | " + LunarClient.right.size() + " CPS";
            case "Ping" -> ping(mc);
            case "Coordinates" -> String.format(Locale.ROOT, "XYZ %.0f / %.0f / %.0f",
                    mc.player.getX(), mc.player.getY(), mc.player.getZ());
            case "Direction" -> "Facing " + mc.player.getDirection().getName().toUpperCase(Locale.ROOT);
            case "Speed" -> String.format(Locale.ROOT, "%.1f blocks/s", LunarClient.speed);
            case "Clock" -> LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
            case "Session" -> session();
            case "Day" -> "Day " + (mc.level.getGameTime() / 24000L + 1);
            case "Memory" -> {
                Runtime r = Runtime.getRuntime();
                yield "Mem " + (r.totalMemory() - r.freeMemory()) / 1048576 + " / " + r.maxMemory() / 1048576 + " MB";
            }
            case "Server" -> mc.getCurrentServer() == null ? "Singleplayer" : mc.getCurrentServer().ip;
            case "Resources" -> "Iron " + count(mc, Items.IRON_INGOT) + "  Gold " + count(mc, Items.GOLD_INGOT)
                    + "  Dia " + count(mc, Items.DIAMOND) + "  Em " + count(mc, Items.EMERALD);
            case "Held Item" -> held(mc);
            case "Blocks" -> "Blocks " + blocks(mc);
            case "Arrows" -> "Arrows " + count(mc, Items.ARROW);
            case "Fireballs" -> "Fireballs " + count(mc, Items.FIRE_CHARGE);
            case "TNT" -> "TNT " + count(mc, Items.TNT);
            case "Pearls" -> "Pearls " + count(mc, Items.ENDER_PEARL);
            case "Gapples" -> "Gapples " + count(mc, Items.GOLDEN_APPLE);
            case "Health" -> String.format(Locale.ROOT, "HP %.1f / %.0f",
                    mc.player.getHealth() + mc.player.getAbsorptionAmount(), mc.player.getMaxHealth());
            case "Players" -> mc.getConnection() == null ? "Players --"
                    : "Players " + mc.getConnection().getOnlinePlayers().size();
            case "Weather" -> mc.level.isThundering() ? "Thunder" : mc.level.isRaining() ? "Rain" : "Clear";
            case "Nether Coords" -> nether(mc);
            case "Death Point" -> LunarClient.deathPoint;
            case "Light Level" -> "Block light "
                    + mc.level.getBrightness(LightLayer.BLOCK, mc.player.blockPosition());
            case "Totems" -> "Totems " + count(mc, Items.TOTEM_OF_UNDYING);
            case "Food" -> String.format(Locale.ROOT, "Food %d  Sat %.1f",
                    mc.player.getFoodData().getFoodLevel(), mc.player.getFoodData().getSaturationLevel());
            case "XP Level" -> "XP Level " + mc.player.experienceLevel;
            case "Free Slots" -> "Free slots " + freeSlots(mc);
            case "Chunk" -> "Chunk " + (mc.player.getBlockX() >> 4) + ", " + (mc.player.getBlockZ() >> 4);
            case "Tool Warning" -> toolWarning(mc.player.getMainHandItem());
            case "Kills" -> "Kills " + BedWars.kills;
            case "Final Kills" -> "Finals " + BedWars.finals;
            case "Beds Broken" -> "Beds " + BedWars.beds;
            case "Deaths" -> "Deaths " + BedWars.deaths;
            case "Game Time" -> BedWars.gameTime();
            case "TNT Timer" -> BedWars.tnt(mc);
            case "Combo" -> Combat.combo() + " Combo";
            case "Reach" -> Combat.reach();
            case "Compass" -> compass(mc.player.getYRot());
            case "Angle" -> String.format(Locale.ROOT, "Yaw %.1f  Pitch %.1f",
                    wrap(mc.player.getYRot()), mc.player.getXRot());
            case "Looking At" -> lookingAt(mc);
            case "Stopwatch" -> stopwatch();
            case "Packs" -> "Packs " + mc.getResourcePackRepository().getSelectedIds().size();
            default -> id;
        };
    }

    private static int blocks(Minecraft mc) {
        var inventory = mc.player.getInventory();
        int total = 0;
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.getItem() instanceof BlockItem) total += stack.getCount();
        }
        return total;
    }

    /** Empty slots in the 36-slot main inventory. */
    private static int freeSlots(Minecraft mc) {
        var inventory = mc.player.getInventory();
        int free = 0;
        for (int i = 0; i < 36; i++)
            if (inventory.getItem(i).isEmpty()) free++;
        return free;
    }

    private static String nether(Minecraft mc) {
        double x = mc.player.getX(), z = mc.player.getZ();
        if (mc.level.dimension() == Level.NETHER)
            return String.format(Locale.ROOT, "Overworld %.0f / %.0f", x * 8, z * 8);
        if (mc.level.dimension() == Level.OVERWORLD)
            return String.format(Locale.ROOT, "Nether %.0f / %.0f", x / 8, z / 8);
        return "Nether --";
    }

    private static String toolWarning(ItemStack stack) {
        if (stack.isEmpty() || !stack.isDamageableItem()) return "Tool OK";
        int left = stack.getMaxDamage() - stack.getDamageValue();
        return left * 10 <= stack.getMaxDamage() ? "REPAIR SOON: " + left + " uses" : "Tool OK";
    }

    private static float wrap(float degrees) {
        float d = degrees % 360f;
        if (d >= 180f) d -= 360f;
        if (d < -180f) d += 360f;
        return d;
    }

    /** Heading with its two neighbours. Yaw 0 faces south. */
    private static String compass(float yaw) {
        String[] points = {"S", "SW", "W", "NW", "N", "NE", "E", "SE"};
        int i = Math.floorMod(Math.round(yaw / 45f), 8);
        return points[(i + 7) % 8] + "   [ " + points[i] + " ]   " + points[(i + 1) % 8];
    }

    private static String lookingAt(Minecraft mc) {
        if (mc.hitResult instanceof BlockHitResult hit && hit.getType() == HitResult.Type.BLOCK)
            return mc.level.getBlockState(hit.getBlockPos()).getBlock().getName().getString();
        return "Looking at nothing";
    }

    private static String stopwatch() {
        long tenths = (System.nanoTime() - LunarClient.stopwatchStart) / 100_000_000L;
        return String.format(Locale.ROOT, "%02d:%02d.%d", tenths / 600, tenths / 10 % 60, tenths % 10);
    }

    static void crosshair(GuiGraphicsExtractor g) {
        int x = g.guiWidth() / 2, y = g.guiHeight() / 2, color = LunarClient.config.accent();
        g.fill(x - 6, y, x - 2, y + 1, color);
        g.fill(x + 3, y, x + 7, y + 1, color);
        g.fill(x, y - 6, x + 1, y - 2, color);
        g.fill(x, y + 3, x + 1, y + 7, color);
    }

    private static String ping(Minecraft mc) {
        var connection = mc.getConnection();
        if (connection == null) return "-- ms";
        var info = connection.getPlayerInfo(mc.player.getUUID());
        return info == null ? "-- ms" : info.getLatency() + " ms";
    }

    private static int count(Minecraft mc, Item item) {
        var inventory = mc.player.getInventory();
        int total = 0;
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.is(item)) total += stack.getCount();
        }
        return total;
    }

    private static String held(Minecraft mc) {
        ItemStack stack = mc.player.getMainHandItem();
        if (stack.isEmpty()) return "Empty hand";
        return stack.getHoverName().getString() + " x" + count(mc, stack.getItem());
    }

    private static String session() {
        long s = (System.nanoTime() - START) / 1_000_000_000L;
        return String.format(Locale.ROOT, "Session %02d:%02d:%02d", s / 3600, s / 60 % 60, s % 60);
    }
}
