package com.g11k.corrida.race;

import com.g11k.corrida.track.Landmark;
import java.util.ArrayList;
import java.util.List;

/**
 * Notices each landmark once, when it comes into view. The race shows its name; this is also the hook for teaching
 * moments (see docs/ARCHITECTURE.md).
 */
final class LandmarkSpotter {
    /** Segments before the landmark when it is announced. */
    static final int AHEAD = 45;

    private final List<Landmark> landmarks;
    private final int[] segs;
    private final boolean[] seen;

    LandmarkSpotter(List<Landmark> landmarks, int finishSeg) {
        this.landmarks = new ArrayList<>(landmarks);
        segs = new int[landmarks.size()];
        seen = new boolean[landmarks.size()];
        for (int i = 0; i < segs.length; i++) segs[i] = ItemPlacer.landmarkSeg(landmarks.get(i), finishSeg);
    }

    /** Returns a landmark that just came into view, or null. */
    Landmark update(float pseg) {
        for (int i = 0; i < segs.length; i++) {
            if (!seen[i] && pseg >= segs[i] - AHEAD) {
                seen[i] = true;
                return landmarks.get(i);
            }
        }
        return null;
    }
}
