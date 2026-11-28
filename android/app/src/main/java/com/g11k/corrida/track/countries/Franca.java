package com.g11k.corrida.track.countries;

import com.g11k.corrida.track.LandmarkKind;
import com.g11k.corrida.track.Palette;
import com.g11k.corrida.track.Scenery;
import com.g11k.corrida.track.TrackSpec;
import com.g11k.corrida.track.Weather;

/** Golden vineyards, a tall iron tower and a night with a tunnel. */
public final class Franca {
    private static final Palette PALETTE = new Palette(0xFFA8C25A, 0xFF9CB650, 0xFF8A8D93, 0xFF81848A, 0xFF2D4FB0, 0xFFFFFFFF,
            0xFFFFFFFF, 0xFFC4B2DE, 0xFF9A86C0);

    public static final TrackSpec SPEC = TrackSpec.builder("franca")
            .name("FRANÇA", "FRANCE", "FRANCIA")
            .scenery(Scenery.VINEYARDS)
            .palette(PALETTE)
            .weather(Weather.MORNING, 0.3f)
            .weather(Weather.SUNSET, 0.55f)
            .weather(Weather.NIGHT, 1f, 1)
            .landmark(LandmarkKind.EIFFEL, 0.8f, -3.2f, "TORRE EIFFEL", "EIFFEL TOWER", "TORRE EIFFEL")
            .landmark(LandmarkKind.ARC, 0.4f, 3.6f, "ARCO DO TRIUNFO", "ARC DE TRIOMPHE", "ARCO DEL TRIUNFO")
            .traffic(1.4f)
            .length(3500)
            .shape(0.9f, 0.9f)
            .seed(1789)
            .build();

    private Franca() {
    }
}
