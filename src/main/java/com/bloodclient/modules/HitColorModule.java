package com.bloodclient.modules;

import com.bloodclient.core.Category;
import com.bloodclient.core.Module;
import com.bloodclient.core.Setting;
import com.bloodclient.mixin.OverlayTextureAccessor;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;

/** Recolours the flash on damaged mobs and players. Colour: 0 blue, 1 green, 2 white, 3 purple. */
public final class HitColorModule extends Module {
    private static final int VANILLA = 0xB2FF0000;
    private static final int[] COLORS = {0xB23070FF, 0xB220FF50, 0xB2FFFFFF, 0xB2B030FF};

    private final Setting<Integer> color = add(Setting.integer("color", 0, 0, 3));
    private int applied = VANILLA;

    public HitColorModule() {
        super("hit_color", "Hit Color", "Recolour the damage flash", Category.PVP);
    }

    @Override protected void onEnable() { paint(COLORS[color.get()]); }

    @Override protected void onTick() {
        if (applied != COLORS[color.get()]) paint(COLORS[color.get()]);
    }

    @Override protected void onDisable() { paint(VANILLA); }

    private void paint(int argb) {
        Object overlay = Minecraft.getInstance().gameRenderer.overlayTexture();
        DynamicTexture texture = ((OverlayTextureAccessor) overlay).bloodclient$texture();
        NativeImage pixels = texture.getPixels();
        for (int y = 0; y < 8; y++) { // rows 0-7 hold the damage colour
            for (int x = 0; x < 16; x++) pixels.setPixel(x, y, argb);
        }
        texture.upload();
        applied = argb;
    }
}
