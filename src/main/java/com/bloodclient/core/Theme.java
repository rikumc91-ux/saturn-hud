package com.bloodclient.core;

/** ARGB colour set used by every Blood Client screen and HUD element. */
public record Theme(String id, String label, int accent, int background, int panel, int text, int muted) {
    public static final Theme BLOOD = new Theme("blood", "Blood",
            0xFFE10613, 0xF00B0F14, 0xFF1A1F2B, 0xFFFFFFFF, 0xFF9AA0B0);
    public static final Theme CHARCOAL = new Theme("charcoal", "Charcoal",
            0xFF9E1020, 0xF0121212, 0xFF222222, 0xFFEDEDED, 0xFF8C8C8C);

    /** Unknown ids fall back to the Blood theme. */
    public static Theme byId(String id) {
        return CHARCOAL.id.equals(id) ? CHARCOAL : BLOOD;
    }

    public Theme next() {
        return this.equals(BLOOD) ? CHARCOAL : BLOOD;
    }
}
