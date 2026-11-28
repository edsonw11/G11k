package com.g11k.corrida.race;

import com.g11k.corrida.track.WeatherStep;
import java.util.ArrayList;
import java.util.List;

/** Cuts the road into weather sections, turns night sections into light zones, and digs the tunnels of each section. */
final class SectionPlanner {
    static final int TUNNEL_LEN = 40;

    final List<Section> sections = new ArrayList<>();
    final List<LightZone> zones = new ArrayList<>();

    SectionPlanner(List<WeatherStep> schedule, List<Segment> segs, int startSeg, int finishSeg) {
        int from = 0;
        for (int i = 0; i < schedule.size(); i++) {
            WeatherStep step = schedule.get(i);
            int end = i == schedule.size() - 1 ? segs.size() : (int) (step.end * finishSeg);
            Section s = new Section(from, end, step.weather);
            sections.add(s);
            if (step.weather.dark()) zones.add(new LightZone(s.start, s.end, false));
            from = end;
        }
        for (int i = 0; i < schedule.size(); i++) {
            Section s = sections.get(i);
            int count = schedule.get(i).tunnels;
            int end = Math.min(s.end, finishSeg);
            for (int k = 0; k < count; k++) {
                int want = s.start + (end - s.start) * (k + 1) / (count + 1) - TUNNEL_LEN / 2;
                dig(segs, want, Math.max(s.start, startSeg), end, finishSeg);
            }
        }
    }

    /** Puts a tunnel near want, inside [lo, hi), away from the start, the finish and the other tunnels. */
    private void dig(List<Segment> segs, int want, int lo, int hi, int finishSeg) {
        for (int k = 0; k < 40; k++) {
            int a = want + ((k + 1) / 2) * 5 * (k % 2 == 0 ? 1 : -1);
            int b = a + TUNNEL_LEN;
            if (!free(a, b, lo, hi, finishSeg)) continue;
            zones.add(new LightZone(a, b, true));
            for (int i = a; i <= b; i++) segs.get(i).tunnel = true;
            return;
        }
    }

    private boolean free(int a, int b, int lo, int hi, int finishSeg) {
        if (a - Road.PROMPT_SEGS < 12 || a < lo + 10 || b > hi - 10 || b > finishSeg - 40) return false;
        for (LightZone z : zones) {
            if (z.tunnel && b + 5 > z.start - Road.PROMPT_SEGS && a - Road.PROMPT_SEGS < z.end + 5) return false;
        }
        return true;
    }
}
