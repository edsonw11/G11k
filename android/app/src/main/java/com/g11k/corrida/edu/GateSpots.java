package com.g11k.corrida.edu;

import com.g11k.corrida.race.Track;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Where the gates stand, as fractions of the race: 4 to 6 of them, never closer than 8 s, none in the first 20 s, none in or
 * next to a tunnel, none in the last 4 s. Time is estimated at the top speed of the road (about 40 segments a second), so the
 * real gaps are never shorter than the numbers here.
 */
final class GateSpots {
    static final float SEGS_PER_SECOND = 40f, MIN_GAP_S = 8f, FIRST_S = 20f, LAST_S = 4f;
    private static final int TUNNEL_MARGIN = 8;
    private static final float STEP = 0.004f, MAX_AT = 0.9f;

    private GateSpots() {
    }

    static List<Float> choose(Track track, Random rnd) {
        float fin = track.finishSeg;
        float lo = (track.startSeg + (FIRST_S + 1f) * SEGS_PER_SECOND) / fin;
        float hi = Math.min(MAX_AT, (fin - LAST_S * SEGS_PER_SECOND) / fin);
        float gap = MIN_GAP_S * 1.05f * SEGS_PER_SECOND / fin;
        List<Float> out = new ArrayList<>();
        int n = 4 + rnd.nextInt(3);
        while (n > 1 && hi - lo < gap * (n - 1)) n--;
        if (hi < lo) return out;
        float slot = (hi - lo) / n;
        float prev = -1f;
        for (int i = 0; i < n; i++) {
            float minAt = i == 0 ? lo : prev + gap;
            float maxAt = hi - (n - 1 - i) * gap;
            float target = lo + (i + 0.5f) * slot + (rnd.nextFloat() - 0.5f) * slot * 0.4f;
            float at = nearestFree(track, Math.max(minAt, Math.min(maxAt, target)), minAt, maxAt);
            if (Float.isNaN(at)) continue;
            out.add(at);
            prev = at;
        }
        return out;
    }

    private static float nearestFree(Track track, float target, float min, float max) {
        for (int k = 0; target - k * STEP >= min || target + k * STEP <= max; k++) {
            float a = target + k * STEP, b = target - k * STEP;
            if (a <= max && free(track, a)) return a;
            if (k > 0 && b >= min && free(track, b)) return b;
        }
        return Float.NaN;
    }

    private static boolean free(Track track, float at) {
        int seg = Math.round(at * track.finishSeg);
        for (int s = seg - TUNNEL_MARGIN; s <= seg + TUNNEL_MARGIN; s++) {
            if (s >= 0 && s < track.size() && track.get(s).tunnel) return false;
        }
        return true;
    }
}
