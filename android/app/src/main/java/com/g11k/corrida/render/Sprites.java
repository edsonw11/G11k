package com.g11k.corrida.render;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import com.g11k.corrida.R;
import com.g11k.corrida.car.CarSpec;
import com.g11k.corrida.track.LandmarkKind;
import com.g11k.corrida.track.Prop;
import java.util.HashMap;
import java.util.Map;

/** Every bitmap of the game (made by tools/gen_assets.py), each with its 32 bit twin registered in HdCanvas. */
final class Sprites {
    final Bitmap font, smoothFont, coin, star, cone, ramp, tree, palm, bush, lamp, twinHills, waterfall, finishArch;
    final Bitmap[] cars = new Bitmap[3];
    final Bitmap[] houses = new Bitmap[2];
    final Bitmap[] buildings = new Bitmap[2];
    private final Resources res;
    /** Country art found by drawable name: prop_* and landmark_* (Prop.spriteName, LandmarkKind.spriteName). */
    private final Map<String, Bitmap> named = new HashMap<>();

    Sprites(Resources res) {
        this.res = res;
        font = load(R.drawable.font);
        BitmapFactory.Options o = new BitmapFactory.Options();
        o.inScaled = false;
        smoothFont = BitmapFactory.decodeResource(res, R.drawable.font_x4, o); // the 4x rounded letters of the 32 bit look
        coin = load(R.drawable.coin);
        star = load(R.drawable.star);
        cone = load(R.drawable.cone);
        ramp = load(R.drawable.ramp);
        tree = load(R.drawable.tree_d);
        palm = load(R.drawable.palm);
        bush = load(R.drawable.bush_d);
        lamp = load(R.drawable.lamp_d);
        twinHills = load(R.drawable.landmark_twin_hills);
        waterfall = load(R.drawable.landmark_waterfall);
        finishArch = load(R.drawable.finish_arch);
        cars[0] = load(R.drawable.car_0);
        cars[1] = load(R.drawable.car_1);
        cars[2] = load(R.drawable.car_2);
        houses[0] = load(R.drawable.house_d0);
        houses[1] = load(R.drawable.house_d1);
        buildings[0] = load(R.drawable.building_d0);
        buildings[1] = load(R.drawable.building_d1);
        for (LandmarkKind k : LandmarkKind.values()) loadNamed(k.spriteName());
        for (Prop p : Prop.values()) {
            for (int v = 0; v < p.variants; v++) loadNamed(p.spriteName(v));
        }
    }

    /** A country sprite by drawable name; the tree sprite when the art is missing, so a country never crashes the game. */
    Bitmap named(String name) {
        Bitmap b = named.get(name);
        return b != null ? b : tree;
    }

    private void loadNamed(String name) {
        int id = res.getIdentifier(name, "drawable", res.getResourcePackageName(R.drawable.font));
        if (id != 0) named.put(name, load(id));
    }

    /** The rear view of a car, by the sprite name in its CarSpec. */
    Bitmap rear(CarSpec spec) {
        int id = res.getIdentifier(spec.sprite, "drawable", res.getResourcePackageName(R.drawable.font));
        return load(id == 0 ? R.drawable.truck_rear : id);
    }

    private Bitmap load(int id) {
        return HdCanvas.load(res, id);
    }
}
