package com.g11k.corrida.render;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * The 32 bit look: the frame is drawn at twice the resolution and every sprite is swapped for its smoother
 * twin (made by tools/hd_upscale.py) at the same place and size. The game code does not know about it.
 */
public final class HdCanvas extends Canvas {
    /** Low resolution sprite: its 2x twin. Filled when the sprites are loaded. */
    static final Map<Bitmap, Bitmap> TWINS = new IdentityHashMap<>();

    /** Loads a sprite at its real size and registers its 32 bit twin (<name>_hd) when the drawable exists. */
    static Bitmap load(Resources res, int id) {
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inScaled = false;
        Bitmap b = BitmapFactory.decodeResource(res, id, o);
        int hd = res.getIdentifier(res.getResourceEntryName(id) + "_hd", "drawable", res.getResourcePackageName(id));
        if (hd != 0) TWINS.put(b, BitmapFactory.decodeResource(res, hd, o));
        return b;
    }

    private final Rect src2 = new Rect();
    private final RectF at = new RectF();

    public HdCanvas(Bitmap target) {
        super(target);
    }

    @Override
    public void drawBitmap(Bitmap b, Rect src, Rect dst, Paint p) {
        Bitmap twin = TWINS.get(b);
        if (twin == null) {
            super.drawBitmap(b, src, dst, p);
            return;
        }
        super.drawBitmap(twin, twice(src), dst, p);
    }

    @Override
    public void drawBitmap(Bitmap b, Rect src, RectF dst, Paint p) {
        Bitmap twin = TWINS.get(b);
        if (twin == null) {
            super.drawBitmap(b, src, dst, p);
            return;
        }
        super.drawBitmap(twin, twice(src), dst, p);
    }

    @Override
    public void drawBitmap(Bitmap b, float left, float top, Paint p) {
        Bitmap twin = TWINS.get(b);
        if (twin == null) {
            super.drawBitmap(b, left, top, p);
            return;
        }
        at.set(left, top, left + b.getWidth(), top + b.getHeight());
        super.drawBitmap(twin, null, at, p);
    }

    private Rect twice(Rect src) {
        if (src == null) return null;
        src2.set(src.left * 2, src.top * 2, src.right * 2, src.bottom * 2);
        return src2;
    }
}
