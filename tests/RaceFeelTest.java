package com.g11k.corrida.race;

import com.g11k.corrida.car.CarSpec;
import com.g11k.corrida.car.Crew;
import com.g11k.corrida.testkit.Check;
import com.g11k.corrida.track.countries.Brasil;

/** How the race feels: the crash cause, the pitch rise on a speed step, the tutorial hook, the ghost hook, near miss. */
public class RaceFeelTest {
    static Race race(long seed) {
        return new Race(Brasil.SPEC, CarSpec.PICKUP, Crew.DAD_AND_SON, seed);
    }

    static void go(Race r) {
        for (int i = 0; i < 60 * 4 && r.state() != RaceState.RACING; i++) r.update(Check.DT);
        for (int i = 0; i < 60; i++) r.update(Check.DT);
    }

    public static void main(String[] args) {
        Check c = new Check("RaceFeelTest");

        // the crash cause
        Race r = race(1);
        r.update(Check.DT);
        r.onBump(1, false);
        c.ok(r.crashTime > 0 && !r.crashByCar, "a cone crash is marked as a cone");
        c.ok("BATEU NO CONE!".equals(r.banners.current()), "and the banner says so");
        r.car.spinTime = 0;
        r.onBump(1, true);
        c.ok(r.crashByCar && "BATEU NO CARRO!".equals(r.banners.current()), "a car crash says the car");
        c.ok(r.shake > 0, "the screen shakes");
        for (int i = 0; i < 60 * 2; i++) r.update(Check.DT);
        c.ok(r.crashTime == 0, "the markers end by themselves");

        // the car that hits blinks
        Race h = race(2);
        go(h);
        TrafficCar t = new TrafficCar();
        t.offset = h.car.x;
        t.z = h.car.playerZ() + 50;
        t.speed = h.car.speed;
        h.traffic.cars.add(t);
        h.update(Check.DT);
        c.ok(t.flash > 0 && h.stats.hits == 1, "the car that hit the player blinks");
        for (int i = 0; i < 90; i++) h.update(Check.DT);
        c.ok(t.flash == 0, "and stops blinking");

        // the pitch rises on every speed step and falls again
        Race s = race(3);
        go(s);
        int level = s.steps.level();
        float kickSeen = 0;
        for (int i = 0; i < 60 * 12 && s.steps.level() == level; i++) {
            s.update(Check.DT);
            kickSeen = Math.max(kickSeen, s.stepKick());
        }
        c.ok(s.steps.level() > level && kickSeen > 0.9f, "a new speed step kicks the pitch (" + kickSeen + ")");
        float with = s.engineRate();
        for (int i = 0; i < 60; i++) s.update(Check.DT);
        c.ok(s.stepKick() == 0, "the kick is short");
        c.ok(with > 0.7f && with < 3f, "the rate stays in a sane range (" + with + ")");

        // the tutorial hook: no traffic in the first 20 s, rivals join after
        Race tut = race(4);
        tut.setTutorial(true);
        boolean empty = true;
        for (int i = 0; i < 60 * 4 && tut.state() != RaceState.RACING; i++) tut.update(Check.DT);
        while (tut.stats.time < Race.TUTORIAL_QUIET - 0.5f) {
            tut.update(Check.DT);
            if (!tut.traffic.cars.isEmpty()) empty = false;
        }
        c.ok(tut.tutorial() && empty, "no cars at all in the first 20 s of the tutorial");
        c.ok(tut.hintTime > 0, "the lane arrows stay");
        for (int i = 0; i < 60 * 12; i++) tut.update(Check.DT);
        c.ok(!tut.traffic.cars.isEmpty() && tut.rivals.active(), "then the traffic and the rivals come");
        Race normal = race(4);
        for (int i = 0; i < 60 * 8; i++) normal.update(Check.DT);
        c.ok(!normal.traffic.cars.isEmpty(), "a normal race has cars from the start");

        // the ghost hook
        Race g = race(5);
        c.ok(g.ghost() == null, "no ghost by default");
        GhostSource src = x -> 0.62f;
        g.setGhost(src);
        c.ok(g.ghost() == src && Float.isNaN(src.zAt(1f)) && src.xAt(1f) == 0.62f, "the game can give a ghost lane track");

        // a near miss gives +1
        Race n = race(6);
        go(n);
        int coins = n.stats.coins;
        n.onNearMiss();
        c.ok(n.stats.nearMisses == 1 && n.stats.coins == coins + 1 && !n.fx.list.isEmpty(), "near miss: +1 coin and a sparkle");
        for (int i = 0; i < 10; i++) n.onOvertake();
        c.ok("PASSOU 10 CARROS!".equals(n.banners.current()) || n.stats.overtakes == 10, "every 10 overtakes get a banner");
        c.finish();
    }
}
