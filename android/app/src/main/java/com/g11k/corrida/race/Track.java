package com.g11k.corrida.race;

import com.g11k.corrida.track.TrackSpec;
import java.util.Collections;
import java.util.List;

/** The built road of one race: segments, weather sections, light zones, start and finish. Made by TrackBuilder. */
public final class Track {
    public final TrackSpec spec;
    public final List<Segment> segments;
    public final List<Section> sections;
    public final List<LightZone> zones;
    /** The checkered lines. The car brakes to a stop at stopSeg after the finish. */
    public final int startSeg, finishSeg, stopSeg;

    Track(TrackSpec spec, List<Segment> segments, List<Section> sections, List<LightZone> zones, int startSeg, int finishSeg, int stopSeg) {
        this.spec = spec;
        this.segments = Collections.unmodifiableList(segments);
        this.sections = Collections.unmodifiableList(sections);
        this.zones = Collections.unmodifiableList(zones);
        this.startSeg = startSeg;
        this.finishSeg = finishSeg;
        this.stopSeg = stopSeg;
    }

    public int size() {
        return segments.size();
    }

    public Segment get(int i) {
        return segments.get(i);
    }

    public int segIndex(float z) {
        return Math.max(0, Math.min(segments.size() - 1, (int) (z / Road.SEG)));
    }

    /** Height of the road at z, between the two ends of its segment. */
    public float yAt(float z) {
        Segment s = segments.get(segIndex(z));
        float p = Math.max(0f, Math.min(1f, (z - s.index * Road.SEG) / Road.SEG));
        return s.y1 + (s.y2 - s.y1) * p;
    }

    public float finishZ() {
        return finishSeg * Road.SEG;
    }

    public int tunnelCount() {
        int n = 0;
        for (LightZone z : zones) if (z.tunnel) n++;
        return n;
    }
}
