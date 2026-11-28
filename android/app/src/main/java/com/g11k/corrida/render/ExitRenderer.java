package com.g11k.corrida.render;

import android.graphics.Canvas;
import com.g11k.corrida.game.ExitConfirm;
import com.g11k.corrida.game.Game;
import com.g11k.corrida.game.Layout;

/** The house chip during the race and the "leave?" question: SAIR (house) and CONTINUAR (play triangle), then a one second grace. */
final class ExitRenderer {
    private static final int GREEN = 0xFF35C759, RED = 0xFFE8503A, ROOF = 0xFFFF7043, WALL = 0xFFFFF6DE;
    private final Kit k;

    ExitRenderer(Kit k) {
        this.k = k;
    }

    void draw(Canvas c, Game g) {
        ExitConfirm e = g.exit();
        if (!e.frozen()) {
            if (g.exitAvailable()) chip(c, Layout.exitChip(g.safeTop));
            return;
        }
        k.rect(c, 0, 0, g.viewW, g.viewH, 0xB0101820);
        float cx = g.viewW / 2f;
        if (e.inGrace()) {
            k.text(c, "PREPARE-SE!", cx, g.viewH * 0.38f, 2, 0xFFFFD23A);
            k.text(c, String.valueOf((int) Math.ceil(e.graceLeft())), cx, g.viewH * 0.5f, 6, Kit.WHITE);
            return;
        }
        k.text(c, "SAIR DA CORRIDA?", cx, g.viewH * 0.5f - 40, 1, Kit.WHITE);
        float[] leave = Layout.exitLeave(g.viewW, g.viewH), stay = Layout.exitStay(g.viewW, g.viewH);
        big(c, leave, RED, "SAIR");
        house(c, leave[0] + leave[2] / 2, leave[1] + 18, 1.6f);
        big(c, stay, GREEN, "CONTINUAR");
        play(c, stay[0] + stay[2] / 2, stay[1] + 18, 1.6f);
    }

    private void chip(Canvas c, float[] r) {
        k.roundRect(c, r[0] - 1, r[1] - 1, r[2] + 2, r[3] + 2, 5, Kit.OUTLINE);
        k.roundRect(c, r[0], r[1], r[2], r[3], 5, 0xCC3A5FA8);
        house(c, r[0] + r[2] / 2, r[1] + r[3] / 2, 1f);
    }

    private void big(Canvas c, float[] r, int color, String label) {
        k.roundRect(c, r[0] - 1, r[1] - 1, r[2] + 2, r[3] + 2, 7, Kit.OUTLINE);
        k.roundRect(c, r[0], r[1], r[2], r[3], 6, color);
        k.text(c, label, r[0] + r[2] / 2, r[1] + r[3] - 13, 1, Kit.WHITE);
    }

    /** A little house centered at (cx, cy); unit is 1 for the 18 px chip. */
    private void house(Canvas c, float cx, float cy, float u) {
        k.triangle(c, cx - 7 * u, cy - 0.5f * u, cx, cy - 7 * u, cx + 7 * u, cy - 0.5f * u, Kit.OUTLINE);
        k.triangle(c, cx - 5.5f * u, cy - 1.5f * u, cx, cy - 6 * u, cx + 5.5f * u, cy - 1.5f * u, ROOF);
        k.rect(c, cx - 5 * u, cy - 1 * u, 10 * u, 7 * u, Kit.OUTLINE);
        k.rect(c, cx - 4 * u, cy, 8 * u, 5.5f * u, WALL);
        k.rect(c, cx - 1.2f * u, cy + 2 * u, 2.4f * u, 3.5f * u, ROOF);
    }

    /** A play triangle centered at (cx, cy). */
    private void play(Canvas c, float cx, float cy, float u) {
        k.triangle(c, cx - 5 * u, cy - 7 * u, cx - 5 * u, cy + 7 * u, cx + 7 * u, cy, Kit.OUTLINE);
        k.triangle(c, cx - 3.5f * u, cy - 4.5f * u, cx - 3.5f * u, cy + 4.5f * u, cx + 4.5f * u, cy, Kit.WHITE);
    }
}
