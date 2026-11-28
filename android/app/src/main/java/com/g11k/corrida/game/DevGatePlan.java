package com.g11k.corrida.game;

import com.g11k.corrida.player.Profile;
import com.g11k.corrida.race.gate.Gate;
import com.g11k.corrida.race.gate.GatePlan;
import com.g11k.corrida.track.TrackSpec;
import java.util.ArrayList;
import java.util.List;

/**
 * Dev build only: takes the gates of the real plan and moves them to the start of the race, so a question shows in a few
 * seconds. A kind keeps only one subject (the voice language tells them apart: math speaks pt, words speak en or es).
 * The moved gates have no source: they never touch what the player has learned.
 */
public final class DevGatePlan implements GatePlan {
    /** Which questions to keep. */
    public enum Kind {
        ALL(null), MATH("pt"), ENGLISH("en"), SPANISH("es");

        final String lang;

        Kind(String lang) {
            this.lang = lang;
        }
    }

    static final float[] SPOTS = {0.06f, 0.12f, 0.18f, 0.24f};

    private final GatePlan inner;
    private final Kind kind;

    public DevGatePlan(GatePlan inner, Kind kind) {
        this.inner = inner;
        this.kind = kind;
    }

    @Override
    public List<Gate> plan(TrackSpec spec, Profile profile, long seed) {
        List<Gate> out = new ArrayList<>();
        for (Gate g : inner.plan(spec, profile, seed)) {
            if (out.size() == SPOTS.length) break;
            if (kind.lang != null && !kind.lang.equals(g.sayLang)) continue;
            String[] answers = {g.answer(0), g.answer(1), g.answer(2)};
            out.add(new Gate(SPOTS[out.size()], g.prompt, answers, g.correctLane, g.sayLang, g.sayText, g.icon, g.iconCount, null));
        }
        return out;
    }
}
