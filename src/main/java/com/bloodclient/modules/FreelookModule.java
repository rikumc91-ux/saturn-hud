package com.bloodclient.modules;

import com.bloodclient.Hooks;
import com.bloodclient.core.Category;
import com.bloodclient.core.Module;
import com.bloodclient.core.ServerRules;
import net.minecraft.client.CameraType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;

/** Hold the key to look around in third person. Stays off on Hypixel. */
public final class FreelookModule extends Module {
    private final KeyMapping key;
    private CameraType previous;

    public FreelookModule(KeyMapping key) {
        super("freelook", "Freelook", "Hold Left Alt to look around", Category.VISUAL);
        this.key = key;
    }

    @Override protected void onTick() {
        Minecraft client = Minecraft.getInstance();
        ServerData server = client.getCurrentServer();
        boolean wanted = key.isDown() && client.player != null && client.gui.screen() == null
                && ServerRules.freelookAllowed(server == null ? null : server.ip);
        if (wanted && !Hooks.freelook) {
            previous = client.options.getCameraType();
            Hooks.freelookYaw = client.player.getYRot();
            Hooks.freelookPitch = client.player.getXRot();
            Hooks.freelook = true;
            client.options.setCameraType(CameraType.THIRD_PERSON_BACK);
        } else if (!wanted) {
            stop();
        }
    }

    @Override protected void onDisable() { stop(); }

    private void stop() {
        if (!Hooks.freelook) return;
        Hooks.freelook = false;
        Minecraft.getInstance().options.setCameraType(previous);
    }
}
