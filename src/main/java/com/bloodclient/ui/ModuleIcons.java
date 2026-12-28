package com.bloodclient.ui;

import static java.util.Map.entry;

import java.util.Map;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/** Vanilla item used as each module's menu icon. */
final class ModuleIcons {
    private static final Map<String, Item> ICONS = Map.ofEntries(
            entry("cps", Items.STICK), entry("keystrokes", Items.REPEATER),
            entry("crosshair", Items.SPYGLASS), entry("armor_hud", Items.DIAMOND_CHESTPLATE),
            entry("health", Items.APPLE), entry("hunger", Items.BREAD),
            entry("armor_points", Items.SHIELD), entry("helmet", Items.IRON_HELMET),
            entry("chestplate", Items.IRON_CHESTPLATE), entry("leggings", Items.IRON_LEGGINGS),
            entry("boots", Items.IRON_BOOTS), entry("held_item", Items.IRON_SWORD),
            entry("potion_effects", Items.POTION), entry("arrows", Items.ARROW),
            entry("golden_apples", Items.GOLDEN_APPLE), entry("ender_pearls", Items.ENDER_PEARL),
            entry("toggle_sprint", Items.FEATHER), entry("toggle_sneak", Items.LEATHER_BOOTS),
            entry("no_auto_jump", Items.SLIME_BALL),
            entry("iron", Items.IRON_INGOT), entry("gold", Items.GOLD_INGOT),
            entry("diamonds", Items.DIAMOND), entry("emeralds", Items.EMERALD),
            entry("tnt", Items.TNT), entry("fireballs", Items.FIRE_CHARGE),
            entry("coordinates", Items.MAP), entry("direction", Items.COMPASS),
            entry("clock", Items.CLOCK), entry("light", Items.TORCH),
            entry("fullbright", Items.GLOWSTONE_DUST), entry("zoom", Items.ENDER_EYE),
            entry("experience", Items.EXPERIENCE_BOTTLE), entry("free_slots", Items.CHEST),
            entry("server", Items.NAME_TAG), entry("players", Items.PLAYER_HEAD),
            entry("no_glint", Items.ENCHANTED_BOOK), entry("subtitles", Items.NOTE_BLOCK),
            entry("soft_chat", Items.PAPER), entry("memory", Items.REDSTONE),
            entry("short_entities", Items.ARMOR_STAND));

    static Item of(String id) { return ICONS.getOrDefault(id, Items.NETHER_STAR); }

    private ModuleIcons() {}
}
