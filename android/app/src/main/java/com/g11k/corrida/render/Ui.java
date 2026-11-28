package com.g11k.corrida.render;

import android.graphics.Canvas;

/** Menu pieces: small chips, big buttons and panels, with the dark outline of the game. */
final class Ui {
    private final Kit k;

    Ui(Kit k) {
        this.k = k;
    }

    void chip(Canvas c, float[] r, String text, int color) {
        k.roundRect(c, r[0] - 1, r[1] - 1, r[2] + 2, r[3] + 2, 5, Kit.OUTLINE);
        k.roundRect(c, r[0], r[1], r[2], r[3], 5, color);
        k.text(c, text, r[0] + r[2] / 2, r[1] + (r[3] - 7) / 2f, 1, Kit.WHITE);
    }

    void button(Canvas c, float[] r, String text, float grow) {
        k.roundRect(c, r[0] - grow - 1, r[1] - grow - 1, r[2] + 2 * grow + 2, r[3] + 2 * grow + 2, 7, Kit.OUTLINE);
        k.roundRect(c, r[0] - grow, r[1] - grow, r[2] + 2 * grow, r[3] + 2 * grow, 6, 0xFFFF7043);
        k.rect(c, r[0] + 4, r[1] + r[3] - 5 + grow, r[2] - 8, 2, 0xFFD84315);
        int scale = PixelFont.width(text, 2) <= r[2] - 8 ? 2 : 1;
        k.text(c, text, r[0] + r[2] / 2, r[1] + r[3] / 2 - 7 * scale / 2f, scale, Kit.WHITE);
    }

    void panel(Canvas c, float x, float y, float w, float h) {
        k.roundRect(c, x - 1, y - 1, w + 2, h + 2, 7, Kit.OUTLINE);
        k.roundRect(c, x, y, w, h, 6, 0xF0FFF6DE);
    }

    /** A label on the left and a value on the right of a row. */
    void row(Canvas c, String label, String value, float left, float right, float y, int color) {
        k.font.draw(c, label, left, y, 1, Kit.OUTLINE, 0);
        k.font.draw(c, value, right - PixelFont.width(value, 1), y, 1, color, 0);
    }
}
