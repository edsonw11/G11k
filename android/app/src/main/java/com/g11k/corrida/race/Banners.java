package com.g11k.corrida.race;

import java.util.ArrayList;
import java.util.List;

/** The big word in the sky (NOITE!, MAIS RÁPIDO!...): one at a time, up to three wait in line. */
public final class Banners {
    public static final float SHOW_TIME = 1.6f;
    private static final int MAX_WAITING = 3;

    private final List<String> waiting = new ArrayList<>();
    private String text;
    private float time;

    public void show(String s) {
        if (time > 0 && text != null) {
            if (waiting.size() < MAX_WAITING && !s.equals(text) && !waiting.contains(s)) waiting.add(s);
            return;
        }
        text = s;
        time = SHOW_TIME;
    }

    /** A word that cannot wait (the cause of a crash): replaces the one on screen and clears the line. */
    public void urgent(String s) {
        waiting.clear();
        text = s;
        time = SHOW_TIME;
    }

    void update(float dt) {
        time -= dt;
        if (time <= 0 && !waiting.isEmpty()) {
            text = waiting.remove(0);
            time = SHOW_TIME;
        }
    }

    /** The word on screen, or null. */
    public String current() {
        return time > 0 ? text : null;
    }

    /** Seconds left for the word on screen. */
    public float timeLeft() {
        return Math.max(0, time);
    }
}
