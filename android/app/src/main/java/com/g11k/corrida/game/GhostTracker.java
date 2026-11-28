package com.g11k.corrida.game;

import com.g11k.corrida.progress.Ghost;
import com.g11k.corrida.progress.GhostRecorder;

/** Records the current run and replays the best one of the country: both by race time. */
final class GhostTracker {
    private final GhostRecorder recorder = new GhostRecorder();
    private Ghost replay;

    /** A new race starts: forget the recording, replay this ghost (may be null). */
    void begin(Ghost best) {
        recorder.reset();
        replay = best;
    }

    void sample(float raceTime, float x) {
        recorder.sample(raceTime, x);
    }

    Ghost recorded() {
        return recorder.build();
    }

    boolean hasReplay() {
        return replay != null;
    }

    float replayX(float raceTime) {
        return replay == null ? 0 : replay.xAt(raceTime);
    }
}
