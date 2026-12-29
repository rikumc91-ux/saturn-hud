package com.bloodclient.ui;

import static java.util.Map.entry;

import java.util.Map;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/** Vanilla item used as each module's menu icon. */
final class ModuleIcons {
    private static final Map<String, Item> ICONS = Map.ofEntries(
            entry("fps", Items.REDSTONE), entry("cps", Items.STICK),
            entry("ping", Items.ENDER_EYE), entry("keystrokes", Items.REPEATER),
            entry("reach", Items.FISHING_ROD), entry("coordinates", Items.MAP),
            entry("server", Items.NAME_TAG), entry("clock", Items.CLOCK),
            entry("potion_effects", Items.BREWING_STAND), entry("arrows", Items.ARROW),
            entry("pots", Items.GLASS_BOTTLE), entry("totems", Items.TOTEM_OF_UNDYING),
            entry("armor_hud", Items.DIAMOND_CHESTPLATE), entry("crosshair", Items.TARGET),
            entry("nametags", Items.OAK_SIGN), entry("zoom", Items.SPYGLASS),
            entry("hit_color", Items.REDSTONE_BLOCK), entry("hitbox", Items.ARMOR_STAND),
            entry("no_hurt_tilt", Items.SHIELD), entry("toggle_sprint", Items.FEATHER),
            entry("toggle_sneak", Items.LEATHER_BOOTS), entry("time_changer", Items.DAYLIGHT_DETECTOR),
            entry("freelook", Items.ENDER_PEARL),
            entry("fullbright", Items.GLOWSTONE_DUST),
            entry("direction", Items.COMPASS),
            entry("memory", Items.COMPARATOR),
            entry("session", Items.CLOCK),
            entry("players", Items.PLAYER_HEAD),
            entry("speed", Items.SUGAR),
            entry("light", Items.TORCH),
            entry("experience", Items.EXPERIENCE_BOTTLE),
            entry("free_slots", Items.CHEST),
            entry("health", Items.APPLE),
            entry("hunger", Items.BREAD),
            entry("held_item", Items.IRON_SWORD),
            entry("golden_apples", Items.GOLDEN_APPLE),
            entry("ender_pearls", Items.ENDER_PEARL),
            entry("static_fov", Items.LEAD),
            entry("no_view_bob", Items.SADDLE),
            entry("no_glint", Items.ENCHANTED_BOOK));

    static Item of(String id) { return ICONS.getOrDefault(id, Items.NETHER_STAR); }

    private ModuleIcons() {}
}
