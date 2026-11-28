package com.g11k.corrida.render;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;

/** Shared drawing tools in virtual pixels: paints, a path, the pixel font and flat shapes. One per renderer tree. */
final class Kit {
    static final int OUTLINE = 0xFF2B1D1A, WHITE = 0xFFFFFFFF;

    final Paint p = new Paint();
    final Paint bmp = new Paint();
    final Path path = new Path();
    final RectF rf = new RectF();
    final Rect dst = new Rect();
    final PixelFont font;

    Kit(PixelFont font) {
        this.font = font;
        p.setAntiAlias(false);
        bmp.setFilterBitmap(false);
    }

    /** Anti alias for the vector shapes in the 32 bit look (the 16 bit look keeps the hard pixel edges). */
    private void smooth(Canvas c) {
        p.setAntiAlias(c instanceof HdCanvas);
    }

    void rect(Canvas c, float x, float y, float w, float h, int color) {
        if (w <= 0 || h <= 0) return;
        p.setColor(color);
        c.drawRect(Math.round(x), Math.round(y), Math.round(x + w), Math.round(y + h), p);
    }

    void oval(Canvas c, float cx, float cy, float rx, float ry, int color) {
        smooth(c);
        p.setColor(color);
        rf.set(cx - rx, cy - ry, cx + rx, cy + ry);
        c.drawOval(rf, p);
    }

    void circle(Canvas c, float cx, float cy, float r, int color) {
        smooth(c);
        p.setColor(color);
        c.drawCircle(cx, cy, r, p);
    }

    void line(Canvas c, float x1, float y1, float x2, float y2, float width, int color) {
        smooth(c);
        p.setColor(color);
        p.setStrokeWidth(width);
        c.drawLine(x1, y1, x2, y2, p);
    }

    /** A filled quad (the road pieces). */
    void quad(Canvas c, float ax, float ay, float bx, float by, float cx, float cy, float dx, float dy, int color) {
        path.reset();
        path.moveTo(ax, ay);
        path.lineTo(bx, by);
        path.lineTo(cx, cy);
        path.lineTo(dx, dy);
        path.close();
        smooth(c);
        p.setColor(color);
        c.drawPath(path, p);
    }

    void triangle(Canvas c, float ax, float ay, float bx, float by, float cx, float cy, int color) {
        path.reset();
        path.moveTo(ax, ay);
        path.lineTo(bx, by);
        path.lineTo(cx, cy);
        path.close();
        smooth(c);
        p.setColor(color);
        c.drawPath(path, p);
    }

    void roundRect(Canvas c, float x, float y, float w, float h, float r, int color) {
        smooth(c);
        p.setColor(color);
        rf.set(x, y, x + w, y + h);
        c.drawRoundRect(rf, r, r, p);
    }

    void sprite(Canvas c, Bitmap b, float x, float y) {
        c.drawBitmap(b, Math.round(x), Math.round(y), bmp);
    }

    /** Draws b into the box, with a paint (filters for darkness and fog). */
    void sprite(Canvas c, Bitmap b, float left, float top, float right, float bottom, Paint paint) {
        dst.set(Math.round(left), Math.round(top), Math.round(right), Math.round(bottom));
        c.drawBitmap(b, null, dst, paint);
    }

    void text(Canvas c, String s, float cx, float y, int scale, int color) {
        font.drawCentered(c, s, cx, y, scale, color, OUTLINE);
    }

    void textLeft(Canvas c, String s, float x, float y, int scale, int color) {
        font.draw(c, s, x, y, scale, color, OUTLINE);
    }

    /** Three stars turning above a dizzy driver. */
    void dizzy(Canvas c, Bitmap star, float time, float cx, float cy) {
        for (int i = 0; i < 3; i++) {
            double a = time * 7 + i * 2.1;
            sprite(c, star, cx + (float) Math.cos(a) * 9 - 3, cy + (float) Math.sin(a) * 3 - 3);
        }
    }
}
