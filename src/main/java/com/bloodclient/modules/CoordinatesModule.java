package com.bloodclient.modules;

import com.bloodclient.core.Category;
import com.bloodclient.core.HudModule;
import com.bloodclient.core.Setting;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;

public final class CoordinatesModule extends HudModule {
    private final Setting<Integer> decimals;

    public CoordinatesModule() {
        super("coordinates", "Coordinates", "Your X, Y and Z position", Category.VISUAL, 0.01, 0.1);
        decimals = add(Setting.integer("decimals", 0, 0, 2));
    }

    @Override
    public String text() {
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return "";
        String n = "%." + decimals.get() + "f";
        return String.format(Locale.ROOT, "X " + n + "  Y " + n + "  Z " + n,
                player.getX(), player.getY(), player.getZ());
    }
}
