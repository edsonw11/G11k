package com.g11k.corrida.track.countries;

import com.g11k.corrida.track.LandmarkKind;
import com.g11k.corrida.track.Palette;
import com.g11k.corrida.track.Scenery;
import com.g11k.corrida.track.TrackSpec;
import com.g11k.corrida.track.Weather;

/** A desert highway with long straights, red buttes, cactus and a roadside town; the skyline of a big city waits at the end. */
public final class EstadosUnidos {
    private static final Palette PALETTE = new Palette(0xFFD9B26A, 0xFFCFA55C, 0xFF565A62, 0xFF4E525A, 0xFFF2C230, 0xFF2B2B2B,
            0xFFF5E6A8, 0xFFC9864A, 0xFFB5683C);

    public static final TrackSpec SPEC = TrackSpec.builder("eua")
            .name("ESTADOS UNIDOS", "UNITED STATES", "ESTADOS UNIDOS")
            .scenery(Scenery.DESERT)
            .palette(PALETTE)
            .weather(Weather.MORNING, 0.25f)
            .weather(Weather.NOON, 0.5f, 1)
            .weather(Weather.SUNSET, 0.72f)
            .weather(Weather.NIGHT, 1f)
            .landmark(LandmarkKind.NY_SKYLINE, 0.84f, -3.7f, "NOVA YORK", "NEW YORK", "NUEVA YORK")
            .landmark(LandmarkKind.GOLDEN_GATE, 0.38f, 3.8f, "PONTE GOLDEN GATE", "GOLDEN GATE BRIDGE", "PUENTE GOLDEN GATE")
            .traffic(1.0f)
            .length(3500)
            .shape(0.35f, 0.3f)
            .seed(1776)
            .build();

    private EstadosUnidos() {
    }
}
