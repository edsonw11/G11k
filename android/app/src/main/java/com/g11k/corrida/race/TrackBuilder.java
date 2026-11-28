package com.g11k.corrida.race;

import com.g11k.corrida.track.TrackSpec;
import java.util.Random;

/** Turns a TrackSpec into a Track. The same spec always gives the same road. */
public final class TrackBuilder {
    /** The checkered start line; the car waits just before it (Road.PLAYER_Z is 4.2 segments). */
    public static final int START_SEG = 5;

    private TrackBuilder() {
    }

    public static Track build(TrackSpec spec) {
        Random rnd = new Random(spec.seed);
        RoadShaper shaper = new RoadShaper(rnd, spec.curviness, spec.hilliness);
        shaper.layout(spec.length);
        int finish = shaper.finishSeg();
        SectionPlanner plan = new SectionPlanner(spec.weather, shaper.segments(), START_SEG, finish);
        ItemPlacer items = new ItemPlacer(shaper.segments(), rnd);
        items.scenery(spec.scenery, finish, spec.landmarks);
        items.landmarks(spec.landmarks, finish);
        items.finish(finish);
        items.patterns(START_SEG, finish);
        return new Track(spec, shaper.segments(), plan.sections, plan.zones, START_SEG, finish, shaper.stopSeg());
    }
}
