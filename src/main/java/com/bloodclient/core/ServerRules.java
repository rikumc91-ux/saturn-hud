package com.bloodclient.core;

import java.util.Locale;

/** Servers where certain features must stay off. */
public final class ServerRules {
    private ServerRules() {}

    public static boolean freelookAllowed(String address) {
        if (address == null) return true; // singleplayer
        String host = address.trim().toLowerCase(Locale.ROOT).replaceFirst(":\\d+$", "").replaceFirst("\\.$", "");
        return !host.matches("(.*\\.)?hypixel\\.(net|io)");
    }
}
