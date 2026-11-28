package com.g11k.corrida.race;

import com.g11k.corrida.car.CarSpec;
import com.g11k.corrida.car.Crew;
import com.g11k.corrida.testkit.Check;
import com.g11k.corrida.track.countries.Brasil;

/** Fair traffic: there is never a wall (an obstacle in every lane within a few segments), in the track and in the race. */
public class TrafficFairTest {
    static int laneOf(float offset) {
        int best = 0;
        for (int l = 1; l < 3; l++) if (Math.abs(offset - Road.LANES[l]) < Math.abs(offset - Road.LANES[best])) best = l;
        return best;
    }

    /** First z (in segments) where every lane has an obstacle inside a window of Road.WALL_WINDOW segments, or -1. */
    static float wall(Race r, boolean checkCars) {
        int here = r.track.segIndex(r.car.playerZ());
        int from = Math.max(0, here - 6), to = Math.min(r.track.size() - 1, here + LOOK);
        java.util.List<float[]> obs = new java.util.ArrayList<>();
        for (int sg = from; sg <= to; sg++) {
            for (Item it : r.track.get(sg).items) if (!it.gone && it.kind.obstacle()) obs.add(new float[]{sg, laneOf(it.offset)});
        }
        if (checkCars) for (TrafficCar t : r.traffic.cars) obs.add(new float[]{t.z / Road.SEG, laneOf(t.offset)});
        for (float[] o : obs) {
            boolean[] seen = new boolean[3];
            for (float[] q : obs) if (Math.abs(q[0] - o[0]) <= Road.WALL_WINDOW / 2f) seen[(int) q[1]] = true;
            if (seen[0] && seen[1] && seen[2]) return o[0];
        }
        return -1;
    }

    static final int LOOK = 110;

    static void drive(Race r) {
        BotTest.drive(r);
    }

    public static void main(String[] args) {
        Check c = new Check("TrafficFairTest");
        // the track alone: cones of different lanes are never close
        Race plain = new Race(Brasil.SPEC, CarSpec.PICKUP, Crew.DAD_AND_SON, 1);
        int coneWalls = 0, cones = 0;
        for (int sg = 0; sg < plain.track.size(); sg++) {
            for (Item it : plain.track.get(sg).items) {
                if (!it.kind.obstacle()) continue;
                cones++;
                for (int d = -Road.SAME_KIND_GAP + 1; d < Road.SAME_KIND_GAP; d++) {
                    if (sg + d < 0 || sg + d >= plain.track.size() || d == 0) continue;
                    for (Item o : plain.track.get(sg + d).items) {
                        if (o.kind.obstacle() && laneOf(o.offset) != laneOf(it.offset)) coneWalls++;
                    }
                }
            }
        }
        c.ok(cones > 20, "the track has cones (" + cones + ")");
        c.ok(coneWalls == 0, "cones of different lanes stay " + Road.SAME_KIND_GAP + " segments apart (" + coneWalls + " too close)");

        // the whole race: one lane is always free, for a driver who does nothing and for the bot
        for (long seed = 1; seed <= 4; seed++) {
            for (int mode = 0; mode < 2; mode++) {
                Race r = new Race(Brasil.SPEC, CarSpec.PICKUP, Crew.DAD_AND_SON, seed);
                float bad = -1;
                int maxCars = 0;
                for (int i = 0; i < 60 * 400 && r.state() != RaceState.FINISHED && bad < 0; i++) {
                    if (mode == 1 && r.state() == RaceState.RACING) drive(r);
                    r.update(Check.DT);
                    if (i % 2 == 0) bad = wall(r, true);
                    maxCars = Math.max(maxCars, r.traffic.cars.size());
                }
                c.ok(bad < 0, "seed " + seed + (mode == 1 ? " bot" : " idle") + ": always one free lane (wall at segment " + bad + ")");
                c.ok(maxCars >= 3, "there is traffic (" + maxCars + " cars at most)");
            }
        }

        // stress: a dense country still keeps one lane free
        com.g11k.corrida.track.TrackSpec dense = com.g11k.corrida.track.TrackSpec.builder("dense").name("D", "D", "D")
                .weather(com.g11k.corrida.track.Weather.NOON, 1f).traffic(3f).length(2400).seed(5).build();
        Race r = new Race(dense, CarSpec.PICKUP, Crew.DAD_AND_SON, 3);
        float bad = -1;
        int cars = 0;
        for (int i = 0; i < 60 * 300 && r.state() != RaceState.FINISHED && bad < 0; i++) {
            if (r.state() == RaceState.RACING) drive(r);
            r.update(Check.DT);
            bad = wall(r, true);
            cars = Math.max(cars, r.traffic.cars.size());
        }
        c.ok(bad < 0, "density 3: always one free lane (wall at segment " + bad + ", up to " + cars + " cars)");

        // two cars in different lanes never end up side by side
        Traffic t = plain.traffic;
        t.cars.clear();
        c.ok(t.roomFor(100 * Road.SEG, 1), "an empty road has room");
        TrafficCar a = t.addRival(100 * Road.SEG, 1, "X", 0);
        c.ok(!t.roomFor(110 * Road.SEG, 0), "no car in another lane right next to a car");
        c.ok(t.roomFor(100 * Road.SEG + (Traffic.SPAWN_GAP + 2) * Road.SEG, 0), "but one far enough ahead is fine");
        c.ok(!t.roomFor(105 * Road.SEG, 1), "nor close behind it in the same lane");
        c.ok(a.rival(), "the car made by addRival is a rival");
        c.finish();
    }
}
