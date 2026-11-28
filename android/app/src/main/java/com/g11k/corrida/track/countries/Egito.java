package com.g11k.corrida.track.countries;

import com.g11k.corrida.track.LandmarkKind;
import com.g11k.corrida.track.Palette;
import com.g11k.corrida.track.Scenery;
import com.g11k.corrida.track.TrackSpec;
import com.g11k.corrida.track.Weather;

/** Pale sand, dunes, palms and obelisks, with the heat haze at noon. */
public final class Egito {
    private static final Palette PALETTE = new Palette(0xFFEBCB7E, 0xFFE2C073, 0xFF5A5550, 0xFF524E49, 0xFFE08A2E, 0xFFFFFFFF,
            0xFFFFF4D0, 0xFFE0B068, 0xFFD9A85A);

    public static final TrackSpec SPEC = TrackSpec.builder("egito")
            .name("EGITO", "EGYPT", "EGIPTO")
            .scenery(Scenery.NILE)
            .palette(PALETTE)
            .weather(Weather.NOON, 0.35f)
            .weather(Weather.SUNSET, 0.65f)
            .weather(Weather.NIGHT, 1f, 1)
            .landmark(LandmarkKind.GIZA, 0.4f, -4.0f, "PIRÂMIDES DE GIZÉ", "PYRAMIDS OF GIZA", "PIRÁMIDES DE GUIZA")
            .landmark(LandmarkKind.SPHINX, 0.82f, 3.4f, "ESFINGE", "SPHINX", "ESFINGE")
            .traffic(1.7f)
            .length(3500)
            .shape(0.5f, 0.5f)
            .seed(1922)
            .build();

    private Egito() {
    }
}
