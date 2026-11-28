package com.g11k.corrida.race;

import com.g11k.corrida.car.CarSpec;
import com.g11k.corrida.car.Crew;
import com.g11k.corrida.race.power.Power;
import com.g11k.corrida.race.power.Powers;
import com.g11k.corrida.testkit.Check;
import com.g11k.corrida.track.countries.Brasil;
import java.util.Random;

/** The item hook: a box gives TURBO, ESCUDO or ÍMÃ, one at a time, used at once. */
public class PowersTest {
    public static void main(String[] args) {
        Check c = new Check("PowersTest");
        Powers p = new Powers();
        p.activate(Power.SHIELD);
        c.ok(p.active() == Power.SHIELD && p.absorbBump() && p.active() == null, "the shield takes one bump");
        c.ok(!p.absorbBump(), "then it is gone");
        p.activate(Power.MAGNET);
        for (float t = 0; t < Powers.MAGNET_TIME - 0.1f; t += Check.DT) p.update(Check.DT);
        c.ok(p.magnet(), "the magnet lasts its time");
        for (int i = 0; i < 12; i++) p.update(Check.DT);
        c.ok(!p.magnet(), "then it ends");
        p.activate(Power.MAGNET);
        p.activate(Power.SHIELD);
        c.ok(p.active() == Power.SHIELD, "a new box replaces the active power");
        Random rnd = new Random(1);
        boolean repeats = false;
        Power last = null;
        for (int i = 0; i < 50; i++) {
            Power n = p.pick(rnd);
            p.activate(n);
            if (n == last && n != Power.TURBO) repeats = true;
            last = n;
        }
        c.ok(!repeats, "a box never gives the same timed power twice in a row");

        Race r = new Race(Brasil.SPEC, CarSpec.PICKUP, Crew.DAD_AND_SON, 5);
        for (int i = 0; i < 200; i++) r.update(Check.DT);
        int seg = r.track.segIndex(r.car.playerZ()) + 3;
        r.placeItem(seg, ItemKind.BOX, r.car.lane);
        for (int i = 0; i < 60; i++) r.update(Check.DT);
        c.ok(r.car.boosting() || r.powers.active() != null, "driving over a box gives a power");
        r.powers.activate(Power.SHIELD);
        int hits = r.stats.hits;
        r.onBump(1, false);
        c.ok(r.stats.hits == hits && !r.car.spinning(), "with the shield a bump costs nothing");
        c.finish();
    }
}
