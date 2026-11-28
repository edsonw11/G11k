package com.g11k.corrida.render;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import com.g11k.corrida.car.CarSpec;
import com.g11k.corrida.look.Colors;
import com.g11k.corrida.race.Headlights;
import com.g11k.corrida.race.PlayerCar;
import com.g11k.corrida.race.Race;
import com.g11k.corrida.race.Road;
import com.g11k.corrida.track.Weather;

/** The player's car seen from behind at the bottom of the screen, with the crew in the cabin, flames, spray and smoke. */
final class PlayerCarRenderer {
    private final Kit k;
    private final Shading sh;
    private final Sprites s;
    private final CrewRenderer crew;
    private Bitmap rear;
    private CarSpec rearOf;
    private int rearColor;
    private CarSprites carSprites;
    private int color;

    PlayerCarRenderer(Kit k, Shading sh, Sprites s, CrewRenderer crew) {
        this.k = k;
        this.sh = sh;
        this.s = s;
        this.crew = crew;
    }

    /** Uses the paint job sprites; without it the base sprite of each car is drawn. */
    PlayerCarRenderer(Kit k, Shading sh, Sprites s, CrewRenderer crew, CarSprites carSprites) {
        this(k, sh, s, crew);
        this.carSprites = carSprites;
    }

    /** The paint job (0 to CarSpec.COLORS - 1) to draw. */
    void setColor(int color) {
        this.color = Math.max(0, Math.min(CarSpec.COLORS - 1, color));
    }

    private Bitmap rear(CarSpec spec) {
        if (rearOf != spec || rearColor != color) {
            rear = carSprites != null ? carSprites.rear(spec, color) : s.rear(spec);
            rearOf = spec;
            rearColor = color;
        }
        return rear;
    }

    void draw(Canvas c, RaceFrame f) {
        Race r = f.race;
        PlayerCar car = r.car;
        Bitmap b = rear(car.spec);
        float sc = car.spec.rearScale;
        float tw = b.getWidth() * sc, th = b.getHeight() * sc;
        float curve = f.track.get(f.track.segIndex(car.z)).curve;
        float steer = (Road.LANES[car.lane] - car.x) * 50 - curve * 3;
        float bounce = car.speed > 100 && ((int) (r.clock * 18)) % 2 == 0 ? 1 : 0;
        float cx = f.half + steer, bottom = f.h - 3 - car.jumpY + bounce;
        k.oval(c, f.half + steer, f.h - 3, tw / 2 - car.jumpY / 6, 3, 0x66000000);
        if (car.boosting()) { // exhaust flames
            float fl = ((int) (r.clock * 20)) % 2 == 0 ? 6 : 3;
            k.rect(c, cx - tw * 0.3f, bottom - 2, 5, fl, 0xFFFF9C2A);
            k.rect(c, cx + tw * 0.3f - 5, bottom - 2, 5, fl, 0xFFFF9C2A);
        }
        Weather w = r.weather.current();
        if (car.speed > 800 && (w == Weather.RAIN || w == Weather.SNOW)) { // spray from the wet road
            for (int q = 0; q < 2; q++) {
                float t = (r.clock * 4 + q * 0.5f) % 1f;
                int col = Colors.alpha((int) ((1 - t) * 110), w == Weather.SNOW ? 0xFFFFFF : 0xB8D8F0);
                k.circle(c, cx - tw / 2 - t * 5, bottom - 2 - t * 5, 1.5f + t * 3, col);
                k.circle(c, cx + tw / 2 + t * 5, bottom - 2 - t * 5, 1.5f + t * 3, col);
            }
        }
        c.save();
        if (car.spinning()) c.rotate((float) Math.sin(r.clock * 30) * 14, cx, bottom - th / 2);
        k.sprite(c, b, cx - tw / 2, bottom - th, cx + tw / 2, bottom, sh.filter(Math.max(f.look.dark, f.inTunnel ? 0.8f : 0f) * 0.3f, 0));
        crew.draw(c, r.crew, car.spec, cx - tw / 2, bottom - th, sc, r.clock, car.speed);
        if (f.look.dark > 0.25f || f.inTunnel || r.lights.on()) { // red tail lights, brighter with the lights on
            int level = r.lights.level();
            float a = level == Headlights.BRIGHT ? 1f : level == Headlights.DIM ? 0.7f : 0.35f;
            for (int sd = -1; sd <= 1; sd += 2) {
                float lx = cx + sd * tw * 0.36f, ly = bottom - th * 0.32f;
                k.circle(c, lx, ly, 3.5f * sc / 1.5f + 2, Colors.alpha((int) (a * 110), 0xFF3030));
                k.circle(c, lx, ly, 1.8f, 0xFFFF4040);
            }
        }
        c.restore();
        if (car.spinning()) { // skid smoke
            float t = (r.clock * 9) % 1f;
            k.circle(c, cx - tw / 2 - 2, bottom - 4 - t * 6, 3 + t * 3, 0xCCFFFFFF);
            k.circle(c, cx + tw / 2 + 2, bottom - 4 - t * 6, 3 + t * 3, 0xCCFFFFFF);
            k.dizzy(c, s.star, r.clock, cx, bottom - th - 4);
        }
    }
}
