package com.venice.wraith.util;

import java.util.ArrayDeque;
import java.util.Deque;

public final class ClickCounter {

    private static final Deque<Long> CLICKS = new ArrayDeque<Long>();

    private ClickCounter() {}

    public static void record() {
        long now = System.currentTimeMillis();
        CLICKS.addLast(now);
        prune(now);
    }

    public static int cps() {
        long now = System.currentTimeMillis();
        prune(now);
        return CLICKS.size();
    }

    private static void prune(long now) {
        while (!CLICKS.isEmpty() && now - CLICKS.peekFirst() > 1000L) CLICKS.pollFirst();
    }
}
