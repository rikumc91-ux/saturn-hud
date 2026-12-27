package com.bloodclient.modules;

import com.bloodclient.core.Category;
import com.bloodclient.core.HudModule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;

public final class PingModule extends HudModule {
    public PingModule() {
        super("ping", "Ping", "Latency reported by the server", Category.VISUAL, 0.01, 0.26);
    }

    @Override
    public String text() {
        Minecraft client = Minecraft.getInstance();
        ClientPacketListener connection = client.getConnection();
        if (connection == null || client.player == null) return "";
        PlayerInfo info = connection.getPlayerInfo(client.player.getUUID());
        return info == null ? "" : info.getLatency() + " ms";
    }
}
