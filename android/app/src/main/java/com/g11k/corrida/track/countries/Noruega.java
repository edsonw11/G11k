package com.g11k.corrida.track.countries;

import com.g11k.corrida.track.LandmarkKind;
import com.g11k.corrida.track.Palette;
import com.g11k.corrida.track.Scenery;
import com.g11k.corrida.track.TrackSpec;
import com.g11k.corrida.track.Weather;

/** Ice and snow up to the North Pole: a snowy day, a night with the northern lights, then a blizzard. The curviest, iciest road. */
public final class Noruega {
    private static final Palette PALETTE = new Palette(0xFFE6F0F8, 0xFFDCE8F3, 0xFF4B5563, 0xFF444D5A, 0xFF2F6FD0, 0xFFFFFFFF,
            0xFFE8F4FF, 0xFFB4D2EE, 0xFF8FB6DC);

    public static final TrackSpec SPEC = TrackSpec.builder("noruega")
            .name("NORUEGA E POLO NORTE", "NORWAY AND THE NORTH POLE", "NORUEGA Y POLO NORTE")
            .scenery(Scenery.ARCTIC)
            .palette(PALETTE)
            .weather(Weather.SNOW, 0.35f)
            .weather(Weather.NIGHT, 0.65f, 1)
            .blizzard(1f)
            .landmark(LandmarkKind.FJORD, 0.30f, -3.9f, "FIORDE", "FJORD", "FIORDO")
            .landmark(LandmarkKind.POLE, 0.88f, 3.0f, "POLO NORTE", "NORTH POLE", "POLO NORTE")
            .traffic(2.0f)
            .length(3500)
            .shape(1.3f, 1.4f)
            .seed(1911)
            .build();

    private Noruega() {
    }
}
