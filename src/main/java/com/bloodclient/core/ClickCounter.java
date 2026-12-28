package com.bloodclient.core;

import java.util.ArrayDeque;
import java.util.Deque;

/** Counts press edges seen in the last second. */
public final class ClickCounter {
    private static final long WINDOW_MS = 1000;

    private final Deque<Long> presses = new ArrayDeque<>();
    private boolean wasDown;

    public void sample(boolean down, long nowMs) {
        if (down && !wasDown) presses.addLast(nowMs);
        wasDown = down;
        prune(nowMs);
    }

    public int count(long nowMs) {
        prune(nowMs);
        return presses.size();
    }

    private void prune(long nowMs) {
        while (!presses.isEmpty() && nowMs - presses.peekFirst() >= WINDOW_MS) {
            presses.removeFirst();
        }
    }
}
