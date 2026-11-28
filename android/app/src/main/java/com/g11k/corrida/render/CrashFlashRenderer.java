package com.g11k.corrida.render;

import android.graphics.Canvas;
import com.g11k.corrida.look.Colors;
import com.g11k.corrida.race.Race;

/** A red frame around the screen right after a crash (the shake and the blinking car say what was hit). */
final class CrashFlashRenderer {
    private final Kit k;

    CrashFlashRenderer(Kit k) {
        this.k = k;
    }

    void draw(Canvas c, RaceFrame f) {
        float t = f.race.crashTime / Race.CRASH_TIME;
        if (t <= 0) return;
        int col = Colors.alpha((int) (150 * t), 0xFF2A1A);
        int edge = 6 + (int) (6 * t);
        k.rect(c, 0, 0, f.w, edge, col);
        k.rect(c, 0, f.h - edge, f.w, edge, col);
        k.rect(c, 0, edge, edge, f.h - 2 * edge, col);
        k.rect(c, f.w - edge, edge, edge, f.h - 2 * edge, col);
    }
}
