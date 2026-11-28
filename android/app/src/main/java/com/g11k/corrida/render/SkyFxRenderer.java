package com.g11k.corrida.render;

import android.graphics.Canvas;
import com.g11k.corrida.look.Colors;
import com.g11k.corrida.look.EnvLook;
import com.g11k.corrida.track.SkyFx;

/** The special sky of a country: the northern lights at night, the heat haze at noon. Both are drawn from the clock only. */
final class SkyFxRenderer {
    private final Kit k;

    SkyFxRenderer(Kit k) {
        this.k = k;
    }

    /** How strong the northern lights are (0..1): only in the dark, only in a country that has them. */
    static float auroraAmount(SkyFx fx, EnvLook e) {
        return fx == SkyFx.AURORA ? clamp((e.dark - 0.3f) / 0.4f) : 0f;
    }

    /** How strong the heat haze is (0..1): at noon, when the sun is high. */
    static float hazeAmount(SkyFx fx, EnvLook e) {
        return fx == SkyFx.HAZE ? clamp((55f - e.sunY) / 35f) * e.sunA : 0f;
    }

    private static float clamp(float v) {
        return Math.max(0f, Math.min(1f, v));
    }

    /** Moving green and violet curtains high in the sky (behind the skyline). */
    void aurora(Canvas c, RaceFrame f) {
        float a = auroraAmount(f.track.spec.scenery.fx, f.look);
        if (a < 0.02f) return;
        float t = f.race.clock, hz = f.horizon;
        for (int x = 0; x < f.w; x += 4) {
            float top = hz * 0.16f + (float) Math.sin(x * 0.045f + t * 0.5f) * 6 + (float) Math.sin(x * 0.013f - t * 0.2f) * 9;
            float len = hz * 0.5f * (0.45f + 0.55f * (float) Math.sin(x * 0.03f - t * 0.35f) * (float) Math.sin(x * 0.03f - t * 0.35f));
            k.rect(c, x, top, 4, len * 0.35f, Colors.alpha((int) (a * 38), 0xA070FF));
            k.rect(c, x, top + len * 0.35f, 4, len * 0.35f, Colors.alpha((int) (a * 60), 0x4CFFB0));
            k.rect(c, x, top + len * 0.7f, 4, len * 0.3f, Colors.alpha((int) (a * 26), 0x4CFFB0));
        }
    }

    /** Light wavy bands over the horizon, like hot air above the road. */
    void haze(Canvas c, RaceFrame f) {
        float a = hazeAmount(f.track.spec.scenery.fx, f.look);
        if (a < 0.02f) return;
        float t = f.race.clock, hz = f.horizon;
        k.rect(c, 0, hz - 12, f.w, 26, Colors.alpha((int) (a * 30), 0xFFE8B0));
        for (int j = 0; j < 6; j++) {
            float y = hz - 9 + j * 3.5f;
            for (int x = 0; x < f.w; x += 6) {
                float dy = (float) Math.sin(x * 0.21f + t * 4f + j * 1.7f) * 1.3f;
                k.rect(c, x, y + dy, 6, 1.5f, Colors.alpha((int) (a * 46), 0xFFF6D8));
            }
        }
    }
}
