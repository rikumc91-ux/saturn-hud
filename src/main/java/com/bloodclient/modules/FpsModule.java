package com.bloodclient.modules;

import com.bloodclient.core.Category;
import com.bloodclient.core.HudModule;
import net.minecraft.client.Minecraft;

public final class FpsModule extends HudModule {
    public FpsModule() {
        super("fps", "FPS Counter", "Frames per second", Category.PERFORMANCE, 0.01, 0.02);
    }

    @Override
    public String text() {
        return Minecraft.getInstance().getFps() + " FPS";
    }
}
