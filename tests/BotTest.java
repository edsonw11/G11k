package com.g11k.corrida.race;

import com.g11k.corrida.car.CarSpec;
import com.g11k.corrida.car.Crew;
import com.g11k.corrida.testkit.Check;
import com.g11k.corrida.track.countries.Brasil;

/** A simple driver that dodges cones and cars, takes coins and taps the light bulb. It must finish in 60 to 150 s. */
public class BotTest {
    static final int LOOK = 18;

    static boolean inLane(float offset, int lane) {
        return Math.abs(offset - Road.LANES[lane]) < 0.1f;
    }

    /** Segments ahead to the first danger in a lane (cone or car), or LOOK + 1. */
    static int danger(Race r, int lane) {
        float pz = r.car.playerZ();
        int here = r.track.segIndex(pz);
        for (int k = 0; k <= LOOK && here + k < r.track.size(); k++) {
            for (Item it : r.track.get(here + k).items) if (!it.gone && it.kind.obstacle() && inLane(it.offset, lane)) return k;
        }
        int best = LOOK + 1;
        for (TrafficCar t : r.traffic.cars) {
            float dz = t.z - pz;
            if (dz > -150 && dz < LOOK * Road.SEG && inLane(t.offset, lane)) best = Math.min(best, Math.max(0, (int) (dz / Road.SEG)));
        }
        return best;
    }

    static int coins(Race r, int lane) {
        int here = r.track.segIndex(r.car.playerZ()), n = 0;
        for (int k = 1; k <= LOOK && here + k < r.track.size(); k++) {
            for (Item it : r.track.get(here + k).items) if (!it.gone && it.kind == ItemKind.COIN && inLane(it.offset, lane)) n++;
        }
        return n;
    }

    static void drive(Race r) {
        if (r.lights.bulbShowing()) r.tapBulb();
        if (Math.abs(r.car.x - Road.LANES[r.car.lane]) > 0.05f) return; // still moving to the lane
        int cur = r.car.lane, best = cur;
        float bestScore = Float.NEGATIVE_INFINITY;
        for (int l = Math.max(0, cur - 1); l <= Math.min(2, cur + 1); l++) {
            float score = danger(r, l) * 10 + coins(r, l) * 3 - (l == cur ? 0 : 4);
            if (danger(r, l) > LOOK) score += 100;
            if (score > bestScore) {
                bestScore = score;
                best = l;
            }
        }
        if (best != cur) r.steer(best - cur);
    }

    static float run(boolean bot, long seed, Check c) {
        Race r = new Race(Brasil.SPEC, CarSpec.PICKUP, Crew.DAD_AND_SON, seed);
        for (int i = 0; i < 60 * 400 && r.state() != RaceState.FINISHED; i++) {
            if (bot && r.state() == RaceState.RACING) drive(r);
            r.update(Check.DT);
        }
        if (r.result() == null) return -1;
        FinishStats s = r.result();
        System.out.println((bot ? "bot" : "idle") + " seed " + seed + ": " + TimeFormat.format(s.time) + " overtakes " + s.overtakes
                + " coins " + s.coins + " hits " + s.hits + " near " + s.nearMisses + " max x" + s.maxLevel);
        if (bot) c.ok(s.overtakes > 5 && s.coins > 50, "the bot overtakes and collects coins (seed " + seed + ")");
        return s.time;
    }

    public static void main(String[] args) {
        Check c = new Check("BotTest");
        for (long seed = 1; seed <= 3; seed++) {
            float t = run(true, seed, c);
            c.ok(t >= 60 && t <= 150, "the bot finishes in 60-150 s (seed " + seed + ": " + t + " s)");
        }
        float idle = run(false, 1, c);
        c.ok(idle > 0, "a player who never touches the screen still finishes (" + idle + " s): no game over");
        c.finish();
    }
}
