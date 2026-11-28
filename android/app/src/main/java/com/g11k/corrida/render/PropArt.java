package com.g11k.corrida.render;

import android.graphics.Bitmap;
import com.g11k.corrida.track.LandmarkKind;
import com.g11k.corrida.track.Prop;

/** The sprite and the world width of each roadside prop and landmark. Add a case here with every new Prop or LandmarkKind. */
final class PropArt {
    private final Sprites s;

    PropArt(Sprites s) {
        this.s = s;
    }

    Bitmap bitmap(Prop p, int variant) {
        switch (p) {
            case PALM: return s.palm;
            case BUSH: return s.bush;
            case HOUSE: return s.houses[variant & 1];
            case BUILDING: return s.buildings[variant & 1];
            case LAMP: return s.lamp;
            case TREE: return s.tree;
            default: return s.named(p.spriteName(variant));
        }
    }

    static float worldWidth(Prop p) {
        switch (p) {
            case PALM: return 820;
            case BUSH: return 500;
            case HOUSE: return 1300;
            case BUILDING: return 1000;
            case LAMP: return 230;
            case TREE: return 760;
            case CACTUS: return 700;
            case PINE: case SNOW_PINE: return 780;
            case VINEYARD: return 1300;
            case OLIVE: return 840;
            case CHERRY: return 980;
            case DUNE: return 1500;
            case ICE: return 880;
            case PHONE_BOX: return 380;
            case NEON: return 560;
            case ROO_SIGN: return 520;
            case TOTEM: return 420;
            case ADOBE: return 1300;
            case TORII: return 1200;
            case OBELISK: return 330;
            case ROCK: return 960;
            case HEDGE: return 1350;
            case WATER_TOWER: return 760;
            case CYPRESS: return 440;
            case MUDHOUSE: return 1250;
            default: return 760;
        }
    }

    Bitmap landmark(LandmarkKind k) {
        switch (k) {
            case TWIN_HILLS: return s.twinHills;
            case WATERFALL: return s.waterfall;
            default: return s.named(k.spriteName());
        }
    }
}
