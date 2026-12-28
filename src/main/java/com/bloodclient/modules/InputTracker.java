package com.bloodclient.modules;

import com.bloodclient.core.ClickCounter;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Read-only observer of the attack and use keys, sampled once per rendered frame. */
public final class InputTracker {
    private final ClickCounter left = new ClickCounter();
    private final ClickCounter right = new ClickCounter();

    /** Registered as a HUD element for its per-frame callback; draws nothing. */
    public void sample(GuiGraphicsExtractor graphics, DeltaTracker delta) {
        Minecraft client = Minecraft.getInstance();
        long now = now();
        left.sample(client.options.keyAttack.isDown(), now);
        right.sample(client.options.keyUse.isDown(), now);
    }

    public int leftCps() { return left.count(now()); }

    public int rightCps() { return right.count(now()); }

    private static long now() { return System.nanoTime() / 1_000_000L; }
}
