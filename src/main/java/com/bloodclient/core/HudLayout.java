package com.bloodclient.core;

/** Pure HUD placement maths. Positions are stored as fractions of the free screen space. */
public final class HudLayout {
    private HudLayout() {}

    public static int toPixel(double fraction, int screen, int size) {
        return (int) Math.round(fraction * Math.max(0, screen - size));
    }

    public static double toFraction(int pixel, int screen, int size) {
        int free = screen - size;
        return free <= 0 ? 0.0 : Math.max(0.0, Math.min(1.0, pixel / (double) free));
    }

    /** Snaps to the near edge, centre or far edge when within the given distance. */
    public static int snap(int pixel, int screen, int size, int distance) {
        int free = Math.max(0, screen - size);
        for (int target : new int[] {0, free / 2, free}) {
            if (Math.abs(pixel - target) <= distance) return target;
        }
        return Math.max(0, Math.min(free, pixel));
    }
}
