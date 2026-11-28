package com.g11k.corrida.look;

import com.g11k.corrida.race.Road;
import com.g11k.corrida.race.Track;
import com.g11k.corrida.race.TrackBuilder;
import com.g11k.corrida.testkit.Check;
import com.g11k.corrida.track.Weather;
import com.g11k.corrida.track.countries.Brasil;

public class ProjectionTest {
    public static void main(String[] args) {
        Check c = new Check("ProjectionTest");
        Track t = TrackBuilder.build(Brasil.SPEC);
        Projection p = new Projection();
        for (int h : new int[]{320, 360, 400}) {
            int w = h;
            p.compute(t, 0, 0, t.yAt(Road.PLAYER_Z), 180, h);
            int drawn = 0;
            boolean upward = true, narrowing = true;
            float lastY = Float.MAX_VALUE, lastW = Float.MAX_VALUE;
            for (int i = 0; i < Projection.N; i++) {
                if (!p.ground[i]) continue;
                drawn++;
                if (p.fy[i] > lastY) upward = false;
                if (p.fw[i] > lastW) narrowing = false;
                lastY = p.fy[i];
                lastW = p.fw[i];
            }
            c.ok(drawn > 30, "the road is drawn far ahead (h" + h + ", " + drawn + " slots)");
            c.ok(upward && narrowing, "farther segments are higher and narrower (h" + h + ")");
            c.ok(p.horizon > h * 0.3f && p.horizon < h * 0.36f, "the horizon is about a third from the top (h" + h + ")");
            boolean above = true;
            for (int i = 0; i < Projection.N; i++) if (p.ground[i] && p.fy[i] < p.horizon - 40) above = false;
            c.ok(above, "the road stays below the sky (h" + h + ")");
        }
        EnvLook look = new EnvLook();
        look.blend(Weather.NOON, Weather.NOON, 0);
        c.ok(look.dark == 0 && look.sunA == 1, "noon is bright with a sun");
        look.blend(Weather.NIGHT, Weather.NIGHT, 0);
        c.ok(look.dark > 0.7f && look.sunA == 0, "night is dark without a sun");
        look.blend(Weather.SUNSET, Weather.NIGHT, 0.5f);
        c.ok(look.dark > 0.12f && look.dark < 0.8f && look.sunset, "the fade blends the two looks");
        look.blend(Weather.RAIN, Weather.RAIN, 0);
        c.ok(look.rain == 1 && look.snow == 0, "rain look");
        c.ok(Colors.mix(0xFF000000, 0xFFFFFFFF, 0.5f) == 0xFF808080, "color mix");
        c.finish();
    }
}
