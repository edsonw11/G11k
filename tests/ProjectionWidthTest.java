package com.g11k.corrida.look;

import com.g11k.corrida.race.Road;
import com.g11k.corrida.race.Track;
import com.g11k.corrida.race.TrackBuilder;
import com.g11k.corrida.testkit.Check;
import com.g11k.corrida.track.countries.Brasil;

/** The near road fills 75 to 85% of the screen width and the three lanes stay clear. */
public class ProjectionWidthTest {
    public static void main(String[] args) {
        Check c = new Check("ProjectionWidthTest");
        Track t = TrackBuilder.build(Brasil.SPEC);
        Projection p = new Projection();
        for (int h : new int[]{320, 360, 400}) {
            int w = 180;
            p.compute(t, 0, 0, t.yAt(Road.PLAYER_Z), w, h);
            // the row under the car is the bottom of the screen: interpolate the road half width there
            float half = -1;
            for (int i = 0; i < Projection.N && half < 0; i++) {
                if (p.ground[i] && p.sy[i] >= h - 1 && p.fy[i] <= h) half = p.sw[i] + (p.fw[i] - p.sw[i]) * ((p.sy[i] - h) / (p.sy[i] - p.fy[i]));
            }
            float frac = 2 * half / w;
            c.ok(frac >= 0.75f && frac <= 0.85f, "the near road is 75 to 85% of the width (h" + h + ": " + Math.round(frac * 100) + "%)");
            float lanePx = Road.LANES[2] * Road.ROAD_W * Math.max(0.0001f, Road.CAM_DEPTH / Road.PLAYER_Z) * (w / 2f);
            c.ok(lanePx > 40f, "lanes are far enough apart for the car and traffic (" + Math.round(lanePx) + " px)");
        }
        c.ok(Math.abs(Road.LANES[1] - 0f) < 1e-6 && Road.LANES[2] == -Road.LANES[0], "three centered lanes");
        c.ok(Road.SIDE_SCALE > 1f, "the scenery keeps its distance from the road");
        c.finish();
    }
}
