package com.bloodclient.modules;

import static com.bloodclient.core.Category.HUD;
import static com.bloodclient.core.Category.PVP;
import static com.bloodclient.core.Category.VISUAL;

import com.bloodclient.core.Category;
import com.bloodclient.core.ConfigManager;
import com.bloodclient.core.ModuleRegistry;
import com.bloodclient.core.OverrideModule;
import com.bloodclient.core.Setting;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.components.debug.DebugScreenEntryStatus;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffectInstance;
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
        registry.register(new ArmorHudModule());
        registry.register(new CrosshairModule());
        registry.register(new HitColorModule());
        registry.register(new NametagsModule());
        registry.register(new TimeChangerModule());
        for (String id : new String[] {"no_auto_jump", "fullbright", "no_view_bob", "static_fov",
                "calm_screen", "steady_darkness", "no_glint", "no_lightning_flash", "subtitles",
                "soft_chat", "no_entity_shadows", "short_entities", "no_vsync"}) {
            RETIRED.put(id, config.addGlobal(Setting.text("restore." + id, "")));
        }
        Catalog catalog = new Catalog(registry, config);
        catalog.readouts();
        catalog.overrides(zoomKey);
    }

    private void readouts() {
        ReachTracker reach = new ReachTracker();
        info("reach", "Reach Display", "Distance of your last hit", PVP, reach::text);
        info("server", "Server IP", "Current server address", HUD, () -> {
            ServerData server = Minecraft.getInstance().getCurrentServer();
            return server == null ? "Singleplayer" : server.ip;
        });
        DateTimeFormatter clock = DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT);
        info("clock", "Time", "Your local time", HUD, () -> LocalTime.now().format(clock));
        player("potion_effects", "Potion Status", "Active effects and time left", HUD,
                p -> p.getActiveEffects().stream().map(Catalog::effect)
                        .collect(Collectors.joining(", ")));
        item("arrows", "Arrow Count", HUD, Items.ARROW);
        item("pots", "Pot Count", HUD, Items.POTION, Items.SPLASH_POTION, Items.LINGERING_POTION);
        item("totems", "Totem Count", HUD, Items.TOTEM_OF_UNDYING);
    }

    private void overrides(KeyMapping zoomKey) {
        flag("toggle_sprint", "Toggle Sprint", "Vanilla sprint toggle", PVP,
                () -> options().toggleSprint(), true);
        flag("toggle_sneak", "Toggle Sneak", "Vanilla sneak toggle", PVP,
                () -> options().toggleCrouch(), true);
        add("zoom", "Zoom", "Hold C to narrow the view to FOV 30", VISUAL,
                () -> options().fov(), 30, Integer::valueOf, zoomKey::isDown);
        decimal("no_hurt_tilt", "Hurt Cam", "Turns off the camera tilt on damage", VISUAL,
                () -> options().damageTiltStrength(), 0.0);
        hitbox();
    }

    private void hitbox() {
        Setting<String> backup = config.addGlobal(Setting.text("restore.hitbox", ""));
        registry.register(new OverrideModule<String>("hitbox", "Hitbox", "Vanilla entity hitboxes", PVP,
                () -> {
                    DebugScreenEntryStatus status = Minecraft.getInstance().debugEntries
                            .getStatus(DebugScreenEntries.ENTITY_HITBOXES);
                    return status == null ? DebugScreenEntryStatus.NEVER.name() : status.name();
                },
                value -> Minecraft.getInstance().debugEntries.setStatus(
                        DebugScreenEntries.ENTITY_HITBOXES, DebugScreenEntryStatus.valueOf(value)),
                DebugScreenEntryStatus.ALWAYS_ON.name(), value -> value, backup, () -> true));
    }

    /** Gives back options changed by modules that no longer exist. Call after the config loads. */
    public static void restoreRetired(ConfigManager config) {
        retired(config, "no_auto_jump", () -> options().autoJump(), Boolean::valueOf);
        retired(config, "fullbright", () -> options().gamma(), Double::valueOf);
        retired(config, "no_view_bob", () -> options().bobView(), Boolean::valueOf);
        retired(config, "static_fov", () -> options().fovEffectScale(), Double::valueOf);
        retired(config, "calm_screen", () -> options().screenEffectScale(), Double::valueOf);
        retired(config, "steady_darkness", () -> options().darknessEffectScale(), Double::valueOf);
        retired(config, "no_glint", () -> options().glintStrength(), Double::valueOf);
        retired(config, "no_lightning_flash", () -> options().hideLightningFlash(), Boolean::valueOf);
        retired(config, "subtitles", () -> options().showSubtitles(), Boolean::valueOf);
        retired(config, "soft_chat", () -> options().chatOpacity(), Double::valueOf);
        retired(config, "no_entity_shadows", () -> options().entityShadows(), Boolean::valueOf);
        retired(config, "short_entities", () -> options().entityDistanceScaling(), Double::valueOf);
        retired(config, "no_vsync", () -> options().enableVsync(), Boolean::valueOf);
    }

    /** Registers the saved values; must run before the config loads. */
    private static final Map<String, Setting<String>> RETIRED = new HashMap<>();

    private static <T> void retired(ConfigManager config, String id,
                                    Supplier<OptionInstance<T>> option, Function<String, T> parser) {
        Setting<String> backup = RETIRED.get(id);
        if (backup == null || backup.get().isEmpty()) return;
        option.get().set(parser.apply(backup.get()));
        backup.reset();
        options().save();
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

    private void item(String id, String name, Category category, Item... wanted) {
        player(id, name, "Number in your inventory", category, p -> {
            int total = 0;
            for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
                ItemStack stack = p.getInventory().getItem(i);
                if (Arrays.asList(wanted).contains(stack.getItem())) total += stack.getCount();
            }
            return name + ": " + total;
        });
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
