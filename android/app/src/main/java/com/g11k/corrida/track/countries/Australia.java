package com.g11k.corrida.track.countries;

import com.g11k.corrida.track.LandmarkKind;
import com.g11k.corrida.track.Palette;
import com.g11k.corrida.track.Scenery;
import com.g11k.corrida.track.TrackSpec;
import com.g11k.corrida.track.Weather;

/** Red earth and long straights in the outback, kangaroo signs and heat haze. */
public final class Australia {
    private static final Palette PALETTE = new Palette(0xFFC9693A, 0xFFBF5F33, 0xFF6A5E58, 0xFF625650, 0xFFFFFFFF, 0xFFF2C230,
            0xFFFFF0D0, 0xFFC06A4A, 0xFF9C4A2A);

    public static final TrackSpec SPEC = TrackSpec.builder("australia")
            .name("AUSTRÁLIA", "AUSTRALIA", "AUSTRALIA")
            .scenery(Scenery.OUTBACK)
            .palette(PALETTE)
            .weather(Weather.NOON, 0.3f)
            .weather(Weather.SUNSET, 0.6f)
            .weather(Weather.NIGHT, 1f, 1)
            .landmark(LandmarkKind.ULURU, 0.35f, -4.0f, "ULURU", "ULURU", "ULURU")
            .landmark(LandmarkKind.OPERA, 0.82f, -3.8f, "ÓPERA DE SIDNEI", "SYDNEY OPERA HOUSE", "ÓPERA DE SÍDNEY")
            .traffic(1.9f)
            .length(3500)
            .shape(0.3f, 0.4f)
            .seed(1788)
            .build();

    private Australia() {
    }
}
