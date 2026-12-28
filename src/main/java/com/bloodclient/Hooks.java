package com.bloodclient;

/** State shared between modules and mixins. Written on the client thread. */
public final class Hooks {
    /** Time of day to display, in ticks; negative leaves the real time. */
    public static volatile long forcedTime = -1;
    /** Whether to show your own nametag in third person. */
    public static volatile boolean ownNametag;

    /** Freelook camera state. */
    public static boolean freelook;
    public static float freelookYaw;
    public static float freelookPitch;

    private Hooks() {}
}
