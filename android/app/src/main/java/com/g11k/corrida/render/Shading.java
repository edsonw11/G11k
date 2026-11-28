package com.g11k.corrida.render;

import android.graphics.LightingColorFilter;
import android.graphics.Paint;
import com.g11k.corrida.look.Colors;
import com.g11k.corrida.look.EnvLook;
import com.g11k.corrida.race.Headlights;
import java.util.HashMap;
import java.util.Map;

/** World colors and sprite paints under the look of the moment: tint, darkness (k) and fog, plus the headlight cone. */
final class Shading {
    static final float CONE_BRIGHT = 28f, CONE_DIM = 16f;
    /** How a sprite reacts to the dark: lights and rewards glow, obstacles stay readable, scenery goes dark. */
    static final int GLOW = 0, READABLE = 1, SCENERY = 2;

    private final EnvLook look;
    private final Paint plain;
    private final Map<Integer, Paint> filters = new HashMap<>();
    /** Darkness and fog of what is being drawn now (set per segment). */
    float curK, curFog;

    Shading(EnvLook look, Paint plain) {
        this.look = look;
        this.plain = plain;
    }

    void reset() {
        curK = look.dark;
        curFog = look.fog * 0.6f;
    }

    int shade(int color, float k) {
        return look.shade(color, k);
    }

    /** A world color under the current tint, darkness and fog. */
    int col(int color) {
        int out = look.shade(color, curK);
        return curFog > 0.01f ? Colors.mix(out, EnvLook.FOG_C, curFog) : out;
    }

    /** Like col, for lines and edges that stay easier to see in the dark. */
    int colLine(int color) {
        int out = look.shade(color, curK * 0.25f);
        return curFog > 0.01f ? Colors.mix(out, EnvLook.FOG_C, curFog) : out;
    }

    /** A paint that darkens and fogs a sprite (LightingColorFilter), cached by steps. */
    Paint filter(float k, float fog) {
        int qk = Math.round(Math.max(0f, Math.min(1f, k)) * 8), qf = Math.round(Math.max(0f, Math.min(1f, fog)) * 6);
        if (qk == 0 && qf == 0) return plain;
        int key = qk * 16 + qf;
        Paint cached = filters.get(key);
        if (cached == null) {
            float kk = qk / 8f, ff = qf / 6f;
            int mr = Math.round(255 * (1 - kk * 0.88f) * (1 - ff * 0.8f));
            int mg = Math.round(255 * (1 - kk * 0.86f) * (1 - ff * 0.8f));
            int mb = Math.round(255 * (1 - kk * 0.70f) * (1 - ff * 0.8f));
            int add = Math.round(ff * 0.8f * 215);
            cached = new Paint(plain);
            cached.setColorFilter(new LightingColorFilter((mr << 16) | (mg << 8) | mb, (add << 16) | (add << 8) | add));
            filters.put(key, cached);
        }
        return cached;
    }

    /** The paint of a sprite on slot i (segments ahead), in a tunnel or not, with the headlights at this level. */
    Paint paintFor(int role, boolean tunnel, int i, int lights) {
        float fog = look.fogAt(i);
        if (role == GLOW) return filter(0, fog * 0.5f);
        float k = tunnel ? Math.max(look.dark, 0.8f) : look.dark;
        if (k > 0 && lights > Headlights.OFF) {
            boolean bright = lights == Headlights.BRIGHT;
            float cone = bright ? CONE_BRIGHT : CONE_DIM;
            if (i < cone) k *= (bright ? 0.25f : 0.5f) + (bright ? 0.75f : 0.5f) * i / cone;
        }
        if (role == READABLE) k = Math.min(k, 0.72f);
        return filter(k, fog);
    }
}
