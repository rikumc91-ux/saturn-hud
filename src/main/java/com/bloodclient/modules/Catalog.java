package com.bloodclient.modules;

import static com.bloodclient.core.Category.BEDWARS;
import static com.bloodclient.core.Category.PERFORMANCE;
import static com.bloodclient.core.Category.PVP;
import static com.bloodclient.core.Category.VISUAL;

import com.bloodclient.core.Category;
import com.bloodclient.core.ConfigManager;
import com.bloodclient.core.ModuleRegistry;
import com.bloodclient.core.OverrideModule;
import com.bloodclient.core.Setting;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Registers the text readouts and vanilla option switches. */
public final class Catalog {
    private final ModuleRegistry registry;
    private final ConfigManager config;
    private final long started = System.nanoTime();
    private int slot;

    private Catalog(ModuleRegistry registry, ConfigManager config) {
        this.registry = registry;
        this.config = config;
    }

    public static void register(ModuleRegistry registry, ConfigManager config,
                                InputTracker input, KeyMapping zoomKey) {
        registry.register(new CpsModule(input));
        registry.register(new KeystrokesModule());
        registry.register(new CoordinatesModule());
        registry.register(new PingModule());
        registry.register(new FpsModule());
        registry.register(new MemoryModule());
        registry.register(new ArmorHudModule());
        registry.register(new CrosshairModule());
        Catalog catalog = new Catalog(registry, config);
        catalog.readouts();
        catalog.overrides(zoomKey);
    }

    private void readouts() {
        player("health", "Health", "Current and maximum health", PVP,
                p -> String.format(Locale.ROOT, "HP %.1f / %.0f", p.getHealth(), p.getMaxHealth()));
        player("hunger", "Hunger", "Food level", PVP,
                p -> "Food " + p.getFoodData().getFoodLevel() + " / 20");
        player("armor_points", "Armor Points", "Total armor value", PVP,
                p -> "Armor " + p.getArmorValue());
        armor("helmet", "Helmet", EquipmentSlot.HEAD);
        armor("chestplate", "Chestplate", EquipmentSlot.CHEST);
        armor("leggings", "Leggings", EquipmentSlot.LEGS);
        armor("boots", "Boots", EquipmentSlot.FEET);
        player("held_item", "Held Item", "Main hand item", PVP,
                p -> describe(p.getMainHandItem()));
        player("potion_effects", "Potion Effects", "Active effects and time left", PVP,
                p -> p.getActiveEffects().stream().map(Catalog::effect)
                        .collect(Collectors.joining(", ")));
        item("arrows", "Arrow Count", PVP, Items.ARROW);
        item("golden_apples", "Golden Apples", PVP, Items.GOLDEN_APPLE);
        item("ender_pearls", "Ender Pearls", PVP, Items.ENDER_PEARL);

        item("iron", "Iron", BEDWARS, Items.IRON_INGOT);
        item("gold", "Gold", BEDWARS, Items.GOLD_INGOT);
        item("diamonds", "Diamonds", BEDWARS, Items.DIAMOND);
        item("emeralds", "Emeralds", BEDWARS, Items.EMERALD);
        item("tnt", "TNT", BEDWARS, Items.TNT);
        item("fireballs", "Fireballs", BEDWARS, Items.FIRE_CHARGE);

        player("direction", "Direction", "Compass facing", VISUAL,
                p -> "Facing " + p.getDirection().getName());
        player("speed", "Speed", "Horizontal blocks per second", VISUAL,
                p -> String.format(Locale.ROOT, "%.1f b/s",
                        p.getDeltaMovement().horizontalDistance() * 20));
        player("light", "Light Level", "Light at your position", VISUAL, p -> {
            Minecraft client = Minecraft.getInstance();
            return client.level == null ? ""
                    : "Light " + client.level.getMaxLocalRawBrightness(p.blockPosition());
        });
        player("experience", "Experience", "Level and progress", VISUAL,
                p -> "XP " + p.experienceLevel + " (" + (int) (p.experienceProgress * 100) + "%)");
        player("free_slots", "Free Slots", "Empty inventory slots", VISUAL, p -> {
            int free = 0;
            for (int i = 0; i < 36; i++) {
                if (p.getInventory().getItem(i).isEmpty()) free++;
            }
            return free + " free slots";
        });
        info("server", "Server Address", "Current server", VISUAL, () -> {
            ServerData server = Minecraft.getInstance().getCurrentServer();
            return server == null ? "Singleplayer" : server.ip;
        });
        info("players", "Player Count", "Players in the tab list", VISUAL, () -> {
            ClientPacketListener connection = Minecraft.getInstance().getConnection();
            return connection == null ? "" : connection.getOnlinePlayers().size() + " players";
        });
        DateTimeFormatter clock = DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT);
        info("clock", "Clock", "Your local time", VISUAL, () -> LocalTime.now().format(clock));
        info("session", "Session Time", "Time since the game started", VISUAL, () -> {
            long s = (System.nanoTime() - started) / 1_000_000_000L;
            return String.format(Locale.ROOT, "Session %d:%02d:%02d", s / 3600, s / 60 % 60, s % 60);
        });
    }

    private void overrides(KeyMapping zoomKey) {
        flag("toggle_sprint", "Toggle Sprint", "Vanilla sprint toggle", PVP,
                () -> options().toggleSprint(), true);
        flag("toggle_sneak", "Toggle Sneak", "Vanilla sneak toggle", PVP,
                () -> options().toggleCrouch(), true);
        flag("no_auto_jump", "No Auto Jump", "Keeps auto jump off", PVP,
                () -> options().autoJump(), false);
        decimal("fullbright", "Fullbright", "Vanilla maximum brightness", VISUAL,
                () -> options().gamma(), 1.0);
        add("zoom", "Zoom", "Hold C to narrow the view to FOV 30", VISUAL,
                () -> options().fov(), 30, Integer::valueOf, zoomKey::isDown);
        flag("no_view_bob", "No View Bobbing", "Steadies the camera", VISUAL,
                () -> options().bobView(), false);
        decimal("static_fov", "Static FOV", "No speed or sprint FOV changes", VISUAL,
                () -> options().fovEffectScale(), 0.0);
        decimal("calm_screen", "Calm Screen", "No nausea or portal distortion", VISUAL,
                () -> options().screenEffectScale(), 0.0);
        decimal("steady_darkness", "Steady Darkness", "No darkness pulsing", VISUAL,
                () -> options().darknessEffectScale(), 0.0);
        decimal("no_hurt_tilt", "No Hurt Tilt", "No camera tilt on damage", VISUAL,
                () -> options().damageTiltStrength(), 0.0);
        decimal("no_glint", "No Glint", "Hides enchantment shimmer", VISUAL,
                () -> options().glintStrength(), 0.0);
        flag("no_lightning_flash", "No Lightning Flash", "Hides sky flashes", VISUAL,
                () -> options().hideLightningFlash(), true);
        flag("subtitles", "Sound Subtitles", "Shows vanilla subtitles", VISUAL,
                () -> options().showSubtitles(), true);
        decimal("soft_chat", "Soft Chat", "Half-transparent chat text", VISUAL,
                () -> options().chatOpacity(), 0.5);
        flag("no_entity_shadows", "No Entity Shadows", "Skips entity shadows", PERFORMANCE,
                () -> options().entityShadows(), false);
        decimal("short_entities", "Short Entity Range", "Entity distance at 50%", PERFORMANCE,
                () -> options().entityDistanceScaling(), 0.5);
        flag("no_vsync", "VSync Off", "Turns VSync off", PERFORMANCE,
                () -> options().enableVsync(), false);
    }

    private static net.minecraft.client.Options options() {
        return Minecraft.getInstance().options;
    }

    private void info(String id, String name, String description, Category category,
                      Supplier<String> source) {
        registry.register(new InfoModule(id, name, description, category, slot++, source));
    }

    private void player(String id, String name, String description, Category category,
                        Function<LocalPlayer, String> source) {
        info(id, name, description, category, () -> {
            LocalPlayer p = Minecraft.getInstance().player;
            return p == null ? "" : source.apply(p);
        });
    }

    private void armor(String id, String name, EquipmentSlot equipment) {
        player(id, name, name + " and durability", PVP, p -> describe(p.getItemBySlot(equipment)));
    }

    private void item(String id, String name, Category category, Item item) {
        player(id, name, "Number in your inventory", category, p -> {
            int total = 0;
            for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
                ItemStack stack = p.getInventory().getItem(i);
                if (stack.getItem() == item) total += stack.getCount();
            }
            return name + ": " + total;
        });
    }

    private static String describe(ItemStack stack) {
        if (stack.isEmpty()) return "";
        String name = stack.getHoverName().getString();
        if (stack.isDamageableItem()) {
            return name + " " + (stack.getMaxDamage() - stack.getDamageValue())
                    + "/" + stack.getMaxDamage();
        }
        return stack.getCount() > 1 ? name + " x" + stack.getCount() : name;
    }

    private static String effect(MobEffectInstance e) {
        String name = e.getEffect().value().getDisplayName().getString() + " " + (e.getAmplifier() + 1);
        if (e.isInfiniteDuration()) return name;
        int seconds = e.getDuration() / 20;
        return String.format(Locale.ROOT, "%s %d:%02d", name, seconds / 60, seconds % 60);
    }

    private void flag(String id, String name, String description, Category category,
                      Supplier<OptionInstance<Boolean>> option, boolean target) {
        add(id, name, description, category, option, target, Boolean::valueOf, () -> true);
    }

    private void decimal(String id, String name, String description, Category category,
                         Supplier<OptionInstance<Double>> option, double target) {
        add(id, name, description, category, option, target, Double::valueOf, () -> true);
    }

    private <T> void add(String id, String name, String description, Category category,
                         Supplier<OptionInstance<T>> option, T target,
                         Function<String, T> parser, BooleanSupplier active) {
        Setting<String> backup = config.addGlobal(Setting.text("restore." + id, ""));
        registry.register(new OverrideModule<>(id, name, description, category,
                () -> option.get().get(),
                value -> {
                    option.get().set(value);
                    options().save();
                },
                target, parser, backup, active));
    }
}
