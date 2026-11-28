package com.g11k.corrida.track.countries;

import com.g11k.corrida.track.LandmarkKind;
import com.g11k.corrida.track.Palette;
import com.g11k.corrida.track.Scenery;
import com.g11k.corrida.track.TrackSpec;
import com.g11k.corrida.track.Weather;

/** Dry hills with cactus, colorful adobe towns and a volcano on the horizon. */
public final class Mexico {
    private static final Palette PALETTE = new Palette(0xFFA9B04A, 0xFF9DA441, 0xFF7A6F66, 0xFF71665E, 0xFFE0453A, 0xFF2FA35A,
            0xFFFFF2C0, 0xFFB8A0A0, 0xFF8E8A58);

    public static final TrackSpec SPEC = TrackSpec.builder("mexico")
            .name("MÉXICO", "MEXICO", "MÉXICO")
            .scenery(Scenery.MEXICAN)
            .palette(PALETTE)
            .weather(Weather.NOON, 0.33f)
            .weather(Weather.SUNSET, 0.62f)
            .weather(Weather.NIGHT, 1f, 1)
            .landmark(LandmarkKind.MAYA_PYRAMID, 0.55f, -3.6f, "PIRÂMIDE DE CHICHÉN ITZÁ", "CHICHEN ITZA PYRAMID", "PIRÁMIDE DE CHICHÉN ITZÁ")
            .traffic(1.1f)
            .length(3500)
            .shape(0.8f, 0.8f)
            .seed(1821)
            .build();

    private Mexico() {
    }
}
