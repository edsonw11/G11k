package com.g11k.corrida.render;

import android.graphics.Canvas;
import com.g11k.corrida.race.Countdown;
import com.g11k.corrida.race.RaceState;

/** 3, 2, 1 in big numbers that pop in the middle of the screen (JÁ! is a banner). */
final class CountdownRenderer {
    private static final int[] COLORS = {0xFF7CF08A, 0xFF7CF08A, 0xFFFFD23A, 0xFFFF5A4A};
    private final Kit k;

    CountdownRenderer(Kit k) {
        this.k = k;
    }

    void draw(Canvas c, RaceFrame f) {
        if (f.race.state() != RaceState.COUNTDOWN) return;
        Countdown cd = f.race.countdown;
        int n = cd.number();
        if (n <= 0) return;
        int scale = cd.phase() < 0.15f ? 7 : 6;
        k.text(c, String.valueOf(n), f.half, f.h * 0.42f - 7 * scale / 2f, scale, COLORS[n]);
    }
}
