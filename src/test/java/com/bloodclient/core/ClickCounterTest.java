package com.bloodclient.core;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class ClickCounterTest {
    @Test public void countsEdgesNotHeldFrames() {
        ClickCounter c = new ClickCounter();
        c.sample(true, 0);
        c.sample(true, 10);
        c.sample(false, 20);
        c.sample(true, 30);
        assertEquals(2, c.count(40));
    }

    @Test public void expiresAfterOneSecond() {
        ClickCounter c = new ClickCounter();
        c.sample(true, 0);
        assertEquals(1, c.count(999));
        assertEquals(0, c.count(1000));
    }
}
