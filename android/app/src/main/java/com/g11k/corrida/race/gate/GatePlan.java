package com.g11k.corrida.race.gate;

import com.g11k.corrida.player.Profile;
import com.g11k.corrida.track.TrackSpec;
import java.util.List;

/**
 * Makes the question gates of one race. The edu package will implement it (math, English, Spanish by profile and
 * country); the race only places, shows and resolves the gates.
 */
public interface GatePlan {
    List<Gate> plan(TrackSpec spec, Profile profile, long seed);

    /** No questions (the bootstrap, and the SÓ CORRER profile). */
    GatePlan NONE = (spec, profile, seed) -> java.util.Collections.emptyList();
}
