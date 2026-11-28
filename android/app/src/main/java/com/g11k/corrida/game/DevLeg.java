package com.g11k.corrida.game;

import com.g11k.corrida.track.Landmark;
import com.g11k.corrida.track.TrackSpec;
import com.g11k.corrida.track.Weather;

/** Dev build only: a country forced into one weather for the whole (short) race, so each look can be validated alone. */
public enum DevLeg {
    DAY("DIA", Weather.NOON, 0, false), MORNING("MANHÃ", Weather.MORNING, 0, false), SUNSET("PÔR DO SOL", Weather.SUNSET, 0, false),
    NIGHT("NOITE", Weather.NIGHT, 0, false), RAIN("CHUVA", Weather.RAIN, 0, false), SNOW("NEVE", Weather.SNOW, 0, false),
    STORM("TEMPESTADE", Weather.SNOW, 0, true), FOG("NEBLINA", Weather.FOG, 0, false), TUNNEL("TÚNEL", Weather.NOON, 1, false);

    /** About 30 seconds of racing: enough to see the weather, short enough to repeat. */
    public static final int LENGTH = 900;

    public final String labelPt;
    public final Weather weather;
    public final int tunnels;
    public final boolean storm;

    DevLeg(String labelPt, Weather weather, int tunnels, boolean storm) {
        this.labelPt = labelPt;
        this.weather = weather;
        this.tunnels = tunnels;
        this.storm = storm;
    }

    /** The same country (id, name, scenery, palette, landmarks, traffic, seed) with one weather section and a short road. */
    public TrackSpec apply(TrackSpec base) {
        TrackSpec.Builder b = TrackSpec.builder(base.id).name(base.name.pt, base.name.en, base.name.es)
                .scenery(base.scenery).palette(base.palette).traffic(base.trafficDensity).length(LENGTH)
                .shape(base.curviness, base.hilliness).seed(base.seed);
        for (Landmark l : base.landmarks) b.landmark(l.kind, l.at, l.side, l.name.pt, l.name.en, l.name.es);
        if (storm) b.blizzard(1f);
        else b.weather(weather, 1f, tunnels);
        return b.build();
    }
}
