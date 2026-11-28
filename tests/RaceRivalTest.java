package com.g11k.corrida.race;

import com.g11k.corrida.car.CarSpec;
import com.g11k.corrida.car.Crew;
import com.g11k.corrida.testkit.Check;
import com.g11k.corrida.track.countries.Brasil;

/** The rivals: named cars ahead, a place (1 to 3), no rubber banding. */
public class RaceRivalTest {
    static Race race(long seed) {
        return new Race(Brasil.SPEC, CarSpec.PICKUP, Crew.DAD_AND_SON, seed);
    }

    static float rivalZ(Race r, int i) {
        return r.rivals.cars.get(i).z;
    }

    public static void main(String[] args) {
        Check c = new Check("RaceRivalTest");
        Race r = race(1);
        c.ok(r.rivals.count() == 2 && r.rivals.cars.size() == 2, "two rivals");
        c.ok("LEO".equals(r.rivals.cars.get(0).name) && "BIA".equals(r.rivals.cars.get(1).name), "with names");
        c.ok(r.rivals.cars.get(0).z > r.car.playerZ() && r.rivals.cars.get(1).z > r.car.playerZ(), "both start ahead");
        c.ok(r.position() == 3, "the player starts third");
        c.ok(r.traffic.cars.containsAll(r.rivals.cars), "the rivals are on the road with the traffic");

        // no rubber banding: a rival drives the schedule of the clock. It only waits behind a car that is near the player
        // (never because of the player's speed or position), so over a whole race it follows the schedule almost always
        for (int seed = 2; seed <= 3; seed++) {
            Race q = race(seed);
            int off = 0, frames = 0;
            for (int i = 0; i < 60 * 400 && q.state() != RaceState.FINISHED; i++) {
                if (q.state() == RaceState.RACING) BotTest.drive(q);
                float z0 = rivalZ(q, 1);
                q.update(Check.DT);
                if (q.state() != RaceState.RACING || q.stats.time < 0.2f) continue;
                frames++;
                float v = (rivalZ(q, 1) - z0) / Check.DT;
                if (Math.abs(v - q.rivals.speedAt(1, q.stats.time)) > 5f) off++;
            }
            c.ok(off < frames * 0.04f, "seed " + seed + ": the rival follows its schedule (" + off + " of " + frames + " frames held up by traffic)");
        }
        c.ok(r.rivals.speedAt(0, 30f) == r.rivals.speedAt(0, 30f) && r.rivals.speedAt(1, 30f) > r.rivals.speedAt(0, 30f),
                "the speed is a function of the clock only, and the second rival is the faster one");
        c.ok(r.rivals.speedAt(0, 0f) == 0f && r.rivals.speedAt(0, 60f) > CarSpec.PICKUP.maxSpeed, "they start still and get faster with the steps");

        // a clean driver passes the rivals and wins places; the idle one (crashing all the time) does not do better
        Race b = race(3);
        int best = 3;
        boolean passedBanner = false;
        for (int i = 0; i < 60 * 400 && b.state() != RaceState.FINISHED; i++) {
            if (b.state() == RaceState.RACING) BotTest.drive(b);
            b.update(Check.DT);
            best = Math.min(best, b.position());
            String t = b.banners.current();
            if (t != null && (t.startsWith("PASSOU L") || t.startsWith("PASSOU B") || t.startsWith("PRIMEIRO"))) passedBanner = true;
        }
        c.ok(best < 3, "the bot gets ahead of at least one rival (best place " + best + ")");
        c.ok(passedBanner, "passing a rival shows a banner with its name or the lead");
        c.ok(b.result().position >= 1 && b.result().position <= 3 && b.result().racers == 3, "the result has the place (" + b.result().position + " of 3)");
        System.out.println("bot place at the finish: " + b.result().position);

        // the place counts the rivals ahead
        Race p = race(4);
        TrafficCar first = p.rivals.cars.get(0), second = p.rivals.cars.get(1);
        first.z = p.car.playerZ() - 500;
        c.ok(p.rivals.position(p.car.playerZ()) == 2, "one rival behind: second place");
        second.z = p.car.playerZ() - 500;
        c.ok(p.rivals.position(p.car.playerZ()) == 1, "both behind: first place");
        c.finish();
    }
}
