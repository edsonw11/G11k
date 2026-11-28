package com.g11k.corrida.render;

import android.graphics.Canvas;
import com.g11k.corrida.race.Race;
import com.g11k.corrida.race.power.Power;

/** A small round badge for the power in use: a bolt (TURBO), a shield (ESCUDO) or a magnet (ÍMÃ), with the seconds left. */
final class PowerIconRenderer {
    private final Kit k;

    PowerIconRenderer(Kit k) {
        this.k = k;
    }

    /** Draws the badge centered at (x, y), or nothing when no power is on. */
    void draw(Canvas c, Race r, float x, float y) {
        Power p = r.powers.active();
        boolean turbo = p == null && r.car.boosting();
        if (p == null && !turbo) return;
        float left = p == null ? r.car.boostTime : r.powers.timeLeft();
        if (left < 2f && ((int) (r.clock * 8)) % 2 == 0) return; // blinks when it is about to end
        k.circle(c, x, y, 10, 0xCC101820);
        if (turbo) bolt(c, x, y);
        else if (p == Power.SHIELD) shield(c, x, y);
        else magnet(c, x, y);
        if (p != null) k.text(c, String.valueOf((int) Math.ceil(left)), x, y + 12, 1, 0xFF7CF08A);
    }

    private void bolt(Canvas c, float x, float y) {
        k.triangle(c, x + 2, y - 8, x - 5, y + 1, x + 1, y + 1, 0xFFFFD23A);
        k.triangle(c, x - 2, y + 8, x + 5, y - 1, x - 1, y - 1, 0xFFFFD23A);
    }

    private void shield(Canvas c, float x, float y) {
        k.rect(c, x - 5, y - 7, 10, 8, Kit.WHITE);
        k.triangle(c, x - 5, y + 1, x + 5, y + 1, x, y + 8, Kit.WHITE);
        k.rect(c, x - 4, y - 6, 8, 7, 0xFF3A8CF0);
        k.triangle(c, x - 4, y + 1, x + 4, y + 1, x, y + 6, 0xFF3A8CF0);
    }

    private void magnet(Canvas c, float x, float y) {
        k.rect(c, x - 6, y - 6, 4, 12, 0xFFE24A3A);
        k.rect(c, x + 2, y - 6, 4, 12, 0xFFE24A3A);
        k.rect(c, x - 6, y + 2, 12, 4, 0xFFE24A3A);
        k.rect(c, x - 6, y - 6, 4, 3, Kit.WHITE);
        k.rect(c, x + 2, y - 6, 4, 3, Kit.WHITE);
    }
}
