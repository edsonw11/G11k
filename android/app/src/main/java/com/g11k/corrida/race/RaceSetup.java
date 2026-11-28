package com.g11k.corrida.race;

import com.g11k.corrida.car.CarSpec;
import com.g11k.corrida.car.Crew;
import com.g11k.corrida.player.Profile;
import com.g11k.corrida.race.gate.GatePlan;
import com.g11k.corrida.track.TrackSpec;

/** Everything a race is made of: the country, the car, who rides, the player profile, the question plan and the seed. */
public final class RaceSetup {
    public final TrackSpec track;
    public final CarSpec car;
    public final Crew crew;
    public final Profile profile;
    public final GatePlan gates;
    public final long seed;
    /** The first race of the first country: no traffic for the first seconds, lane arrows (see Race.setTutorial). */
    public final boolean tutorial;
    /** The best run of this country to race against, or null (see Race.setGhost). */
    public final GhostSource ghost;

    public RaceSetup(TrackSpec track, CarSpec car, Crew crew, Profile profile, GatePlan gates, long seed) {
        this(track, car, crew, profile, gates, seed, false, null);
    }

    public RaceSetup(TrackSpec track, CarSpec car, Crew crew, Profile profile, GatePlan gates, long seed, boolean tutorial,
                     GhostSource ghost) {
        if (track == null || car == null || crew == null || profile == null || gates == null) throw new IllegalArgumentException("incomplete setup");
        if (!crew.fits(car)) throw new IllegalArgumentException("the crew does not fit in the " + car.id);
        this.track = track;
        this.car = car;
        this.crew = crew;
        this.profile = profile;
        this.gates = gates;
        this.seed = seed;
        this.tutorial = tutorial;
        this.ghost = ghost;
    }
}
