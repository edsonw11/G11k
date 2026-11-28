package com.g11k.corrida.race;

import java.util.ArrayList;
import java.util.List;

/** Sounds asked for during an update; the game loop plays and clears them every frame. */
public final class SoundQueue {
    private final List<Integer> pending = new ArrayList<>();

    public void add(int sfx) {
        if (pending.size() < 32) pending.add(sfx);
    }

    /** Moves every pending sound into out (in order) and empties the queue. */
    public void drainTo(List<Integer> out) {
        out.addAll(pending);
        pending.clear();
    }

    public boolean contains(int sfx) {
        return pending.contains(sfx);
    }
}
