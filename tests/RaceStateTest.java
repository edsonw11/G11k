package com.g11k.corrida.race;

import com.g11k.corrida.car.CarSpec;
import com.g11k.corrida.car.Crew;
import com.g11k.corrida.testkit.Check;
import com.g11k.corrida.track.countries.Brasil;
import java.util.ArrayList;
import java.util.List;

public class RaceStateTest {
    static Race race() {
        return new Race(Brasil.SPEC, CarSpec.PICKUP, Crew.DAD_AND_SON, 7);
    }

    public static void main(String[] args) {
        Check c = new Check("RaceStateTest");
        Race r = race();
        List<Integer> sounds = new ArrayList<>();
        c.ok(r.state() == RaceState.COUNTDOWN && r.result() == null, "starts with the countdown");
        r.update(Check.DT);
        r.sounds.drainTo(sounds);
        c.ok(r.countdown.number() == 3 && sounds.contains(Sfx.BEEP), "3 with a beep");
        for (float t = 0; t < 0.75f; t += Check.DT) r.update(Check.DT);
        c.ok(r.countdown.number() == 2 && r.state() == RaceState.COUNTDOWN, "then 2");
        c.ok(r.car.speed == 0 && r.stats.time == 0, "the car waits and the clock does not run");
        sounds.clear();
        for (float t = 0; t < 1.4f; t += Check.DT) {
            r.update(Check.DT);
            r.sounds.drainTo(sounds);
        }
        c.ok(r.state() == RaceState.RACING && sounds.contains(Sfx.GO), "GO in under 3 s (" + Countdown.LENGTH + " s)");
        c.ok("JÁ!".equals(r.banners.current()), "JÁ! on screen");
        for (int i = 0; i < 60; i++) r.update(Check.DT);
        c.ok(r.car.speed > 1000 && r.stats.time > 0.9f, "drives and the clock runs");
        int lane = r.car.lane;
        r.steer(-1);
        c.ok(r.car.lane == lane - 1, "steers one lane");
        r.steer(-1);
        r.steer(-1);
        c.ok(r.car.lane == 0, "never off the road");

        float before = r.car.speed;
        r.onBump(1, false);
        for (int i = 0; i < 30; i++) r.update(Check.DT);
        c.ok(r.state() == RaceState.RACING && r.car.speed < before, "a bump costs speed, not the race");
        c.ok(r.stats.hits == 1, "the bump is counted");

        r.devSkipTo(0.99f);
        for (int i = 0; i < 60 * 8 && r.state() == RaceState.RACING; i++) r.update(Check.DT);
        c.ok(r.state() == RaceState.FINISHED && r.result() != null, "crossing the finish line ends the race");
        float time = r.result().time;
        for (int i = 0; i < 60 * 10; i++) r.update(Check.DT);
        c.ok(r.result().time == time && r.stats.time == time, "the time stops at the finish line");
        c.ok(r.car.speed < 1f, "the car rolls to a stop");
        c.ok(r.car.playerZ() <= r.track.stopSeg * Road.SEG + 1, "and stops before the end of the road");
        c.ok(r.finishedFor > 9f, "counts the time since the finish");
        int laneDone = r.car.lane;
        r.steer(laneDone == 0 ? 1 : -1);
        c.ok(r.car.lane == laneDone, "no steering after the finish");
        c.ok(r.progress() == 1f, "progress is 1 after the finish");
        c.finish();
    }
}
