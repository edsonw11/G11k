package com.g11k.corrida.race;

import com.g11k.corrida.car.CarSpec;
import com.g11k.corrida.car.Crew;
import com.g11k.corrida.testkit.Check;
import com.g11k.corrida.track.Countries;
import com.g11k.corrida.track.TrackSpec;

/** A good driver (the BotTest bot) finishes every country in 60 to 120 s. */
public class CountriesBotTest {
    static float run(TrackSpec spec, long seed) {
        Race r = new Race(spec, CarSpec.PICKUP, Crew.DAD_AND_SON, seed);
        for (int i = 0; i < 60 * 300 && r.state() != RaceState.FINISHED; i++) {
            if (r.state() == RaceState.RACING) BotTest.drive(r);
            r.update(Check.DT);
        }
        return r.result() == null ? -1 : r.result().time;
    }

    public static void main(String[] args) {
        Check c = new Check("CountriesBotTest");
        for (TrackSpec spec : Countries.ALL) {
            for (long seed = 1; seed <= 2; seed++) {
                float t = run(spec, seed);
                System.out.println(spec.id + " seed " + seed + ": " + t + " s");
                c.ok(t >= 60 && t <= 120, spec.id + " takes 60-120 s for a good driver (seed " + seed + ": " + t + " s)");
            }
        }
        c.finish();
    }
}
