package com.g11k.corrida.render;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.ColorMatrix;
import android.graphics.ColorMatrixColorFilter;
import android.graphics.Paint;

/** Draws earned stars in color and missing ones in dim gray, at any size. */
final class StarIcons {
    private final Kit k;
    private final Bitmap star;
    private final Paint dim = new Paint();

    StarIcons(Kit k, Bitmap star) {
        this.k = k;
        this.star = star;
        ColorMatrix gray = new ColorMatrix();
        gray.setSaturation(0f);
        dim.setColorFilter(new ColorMatrixColorFilter(gray));
        dim.setAlpha(110);
        dim.setFilterBitmap(false);
    }

    void one(Canvas c, boolean earned, float x, float y, float size) {
        k.sprite(c, star, x, y, x + size, y + size, earned ? k.bmp : dim);
    }

    /** A row of three stars, the first `earned` of them lit. */
    void row(Canvas c, int earned, float x, float y, float size, float gap) {
        for (int i = 0; i < 3; i++) one(c, i < earned, x + i * (size + gap), y, size);
    }
}
