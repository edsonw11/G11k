package com.g11k.corrida.render;

import android.content.res.Resources;
import android.graphics.Bitmap;
import com.g11k.corrida.R;
import com.g11k.corrida.car.CarSpec;
import java.util.HashMap;
import java.util.Map;

/** Loads the rear and side sprites of the cars by name (tools/car_art.py), each with its 32 bit twin, and keeps them. */
public final class CarSprites {
    private final Resources res;
    private final String pkg;
    private final Map<String, Bitmap> cache = new HashMap<>();

    public CarSprites(Resources res) {
        this.res = res;
        this.pkg = res.getResourcePackageName(R.drawable.font);
    }

    /** What you see while driving; falls back to the pickup rear when a sprite is missing. */
    public Bitmap rear(CarSpec car, int color) {
        return named(car.rearName(color), R.drawable.truck_rear);
    }

    /** The garage view of the car in a paint job. */
    public Bitmap side(CarSpec car, int color) {
        return named(car.sideName(color), R.drawable.truck_rear);
    }

    private Bitmap named(String name, int fallback) {
        Bitmap b = cache.get(name);
        if (b == null) {
            int id = res.getIdentifier(name, "drawable", pkg);
            b = load(id == 0 ? fallback : id);
            cache.put(name, b);
        }
        return b;
    }

    private Bitmap load(int id) {
        return HdCanvas.load(res, id);
    }
}
