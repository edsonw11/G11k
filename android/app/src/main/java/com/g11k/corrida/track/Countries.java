package com.g11k.corrida.track;

import com.g11k.corrida.track.countries.Australia;
import com.g11k.corrida.track.countries.Brasil;
import com.g11k.corrida.track.countries.Canada;
import com.g11k.corrida.track.countries.Egito;
import com.g11k.corrida.track.countries.Espanha;
import com.g11k.corrida.track.countries.EstadosUnidos;
import com.g11k.corrida.track.countries.Franca;
import com.g11k.corrida.track.countries.Italia;
import com.g11k.corrida.track.countries.Japao;
import com.g11k.corrida.track.countries.Mexico;
import com.g11k.corrida.track.countries.Noruega;
import com.g11k.corrida.track.countries.ReinoUnido;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Every country of the game, in the order of the world tour. Add a new country class here. */
public final class Countries {
    public static final List<TrackSpec> ALL = Collections.unmodifiableList(Arrays.asList(
            Brasil.SPEC, EstadosUnidos.SPEC, Mexico.SPEC, Canada.SPEC, ReinoUnido.SPEC, Franca.SPEC, Espanha.SPEC, Italia.SPEC,
            Egito.SPEC, Japao.SPEC, Australia.SPEC, Noruega.SPEC));

    private Countries() {
    }

    public static TrackSpec first() {
        return ALL.get(0);
    }

    /** Position in the world tour (0 based), or -1. */
    public static int indexOf(TrackSpec spec) {
        return ALL.indexOf(spec);
    }

    /** The country after this one, or null after the last (then the WORLD TOUR loop starts, later). */
    public static TrackSpec next(TrackSpec spec) {
        int i = ALL.indexOf(spec);
        return i < 0 || i + 1 >= ALL.size() ? null : ALL.get(i + 1);
    }

    public static TrackSpec byId(String id) {
        for (TrackSpec s : ALL) if (s.id.equals(id)) return s;
        return null;
    }
}
