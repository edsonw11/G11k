package com.g11k.corrida.edu;

import com.g11k.corrida.player.Profile;
import com.g11k.corrida.race.Track;
import com.g11k.corrida.race.TrackBuilder;
import com.g11k.corrida.race.gate.Gate;
import com.g11k.corrida.race.gate.GatePlan;
import com.g11k.corrida.track.TrackSpec;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * The question gates of a race: math and vocabulary of the country (English or Spanish) by profile, 4 to 6 per race, with
 * adaptive difficulty and missed questions coming back. Create ONE instance for the whole session and give it to the game:
 * it remembers what the player got right and wrong. The same seed plans the same spots and, with the same answers, the
 * same questions. SÓ CORRER gets none.
 */
public final class EduGatePlan implements GatePlan {
    private final EduSession session;

    public EduGatePlan() {
        this(new EduSession());
    }

    public EduGatePlan(EduSession session) {
        this.session = session;
    }

    public EduSession session() {
        return session;
    }

    @Override
    public List<Gate> plan(TrackSpec spec, Profile profile, long seed) {
        if (!profile.questions) return Collections.emptyList();
        Track track = TrackBuilder.build(spec);
        CountryEdu edu = CountryEdu.forCountry(spec.id);
        Random rnd = new Random(seed * 7919L + 17);
        Random preview = new Random(seed * 104729L + 3);
        List<Gate> gates = new ArrayList<>();
        List<Float> spots = GateSpots.choose(track, rnd);
        for (int i = 0; i < spots.size(); i++) {
            Domain domain = i % 2 == 0 ? Domain.VOCAB : Domain.MATH;
            EduGateSource source = new EduGateSource(session, profile, edu, domain, new Random(rnd.nextLong()));
            gates.add(source.provisional(spots.get(i), preview));
        }
        return gates;
    }
}
