package com.g11k.corrida.progress;

import com.g11k.corrida.testkit.Check;
import java.util.Arrays;
import java.util.List;

public class ProgressRulesTest {
    static final List<String> IDS = Arrays.asList("a", "b", "c");

    static RaceOutcome out(float time, int overtakes, int near, int right, int gates, int coins) {
        return new RaceOutcome(time, overtakes, near, right, gates, coins);
    }

    public static void main(String[] args) {
        Check c = new Check("ProgressRulesTest");
        StarReport none = StarRules.evaluate(2, out(90, 0, 0, 0, 5, 0));
        c.ok(none.finished && none.stars() == 1, "finishing alone is one star");
        StarReport all = StarRules.evaluate(2, out(90, StarRules.overtakeGoal(2), 0, StarRules.answerGoal(5), 5, 0));
        c.ok(all.stars() == 3 && all.learning, "overtake goal and right answers give three stars");
        StarReport fast = StarRules.evaluate(2, out(90, 40, 0, 0, 5, 0));
        c.ok(fast.stars() == 2 && fast.overtakeStar && !fast.thirdStar, "the stars are independent");
        StarReport run = StarRules.evaluate(2, out(90, 0, StarRules.NEAR_MISS_GOAL, 0, 0, 0));
        c.ok(!run.learning && run.thirdStar && run.stars() == 2, "SO CORRER: the third star is a near miss goal");
        c.ok(StarRules.answerGoal(4) == 3 && StarRules.answerGoal(6) == 4 && StarRules.answerGoal(1) == 1, "two thirds of the gates, at least one");
        c.ok(StarRules.overtakeGoal(0) < StarRules.overtakeGoal(5) && StarRules.overtakeGoal(11) <= 30, "goals grow a little with the country");

        Progress p = new Progress(IDS);
        c.ok(p.unlocked(0) && !p.unlocked(1) && !p.unlocked(2) && !p.unlocked(9), "only the first country is open at the start");
        c.ok(!p.tutorialDone() && Tutorial.active(p, 0) && !Tutorial.active(p, 1), "the tutorial is the first race of the first country");
        c.ok(Tutorial.quiet(true, 19f) && !Tutorial.quiet(true, 21f) && !Tutorial.quiet(false, 1f), "20 s without traffic");
        RaceReward r = p.record("a", out(100, 0, 0, 0, 0, 12), new GhostRecorder().build());
        c.ok(p.unlocked(1) && !p.unlocked(2) && r.nextCountryUnlocked, "finishing a country unlocks the next");
        c.ok(p.stars("a") == 1 && p.totalStars() == 1 && p.wallet.coins() == 12 && r.newRecord, "stars, coins and the record are kept");
        c.ok(p.tutorialDone() && !Tutorial.active(p, 0), "the tutorial ends with the first finish");
        r = p.record("a", out(120, 0, 0, 0, 0, 5), null);
        c.ok(!r.newRecord && p.bestTime("a") == 100 && !r.nextCountryUnlocked && p.wallet.coins() == 17, "a slower run keeps the record");
        p.record("a", out(110, 0, 0, 0, 0, 0), null);
        c.ok(p.stars("a") == 1, "stars never go down");
        p.record("a", out(95, 99, 0, 0, 0, 0), null);
        c.ok(p.stars("a") == 2 && p.bestTime("a") == 95, "better runs add stars and move the best time");
        c.ok(p.suggestedIndex() == 1, "the next country is preselected");
        p.record("b", out(100, 0, 0, 0, 0, 0), null);
        p.record("c", out(100, 0, 0, 0, 0, 0), null);
        c.ok(p.suggestedIndex() == 2, "after the whole tour the last one is preselected");

        c.ok(CarUnlocks.starsNeeded("picape") == 0 && CarUnlocks.IDS.size() == 6, "six cars, the pickup is free");
        int prev = -1;
        for (String id : CarUnlocks.IDS) {
            c.ok(CarUnlocks.starsNeeded(id) > prev || id.equals("picape"), "thresholds grow: " + id);
            prev = CarUnlocks.starsNeeded(id);
        }
        c.ok(CarUnlocks.starsNeeded("super_picape") <= 36, "every car can unlock within 36 stars");
        c.ok(CarUnlocks.newlyUnlocked(3, 4).equals(Arrays.asList("fusca")) && CarUnlocks.newlyUnlocked(4, 4).isEmpty(), "a car shows up when its star arrives");

        Progress g = new Progress(IDS);
        c.ok(!g.garage.selectCar("fusca", g.totalStars()) && g.garage.car().equals("picape"), "a locked car cannot be selected");
        c.ok(g.garage.selectCar("fusca", 4) && g.garage.car().equals("fusca"), "an unlocked car can");
        c.ok(g.garage.tapColor("fusca", 1, g.wallet) == Garage.ColorTap.TOO_POOR && g.garage.color("fusca") == 0, "no coins, no color");
        g.wallet.add(100);
        c.ok(g.garage.tapColor("fusca", 1, g.wallet) == Garage.ColorTap.BOUGHT && g.wallet.coins() == 75 && g.garage.color("fusca") == 1, "coins buy a color");
        c.ok(g.garage.tapColor("fusca", 0, g.wallet) == Garage.ColorTap.SELECTED && g.garage.tapColor("fusca", 1, g.wallet) == Garage.ColorTap.SELECTED
                && g.wallet.coins() == 75, "an owned color is free to pick again");
        c.ok(g.garage.color("jipe") == 0 && !g.garage.owns("jipe", 1), "colors are per car");
        c.ok(!g.wallet.spend(1000) && g.wallet.coins() == 75, "the wallet never goes negative");

        c.ok(Ghost.decode("") == null && Ghost.decode("ab!") == null, "a broken ghost string is refused");
        GhostRecorder rec = new GhostRecorder();
        for (float t = 0; t < 10; t += Check.DT) rec.sample(t, t < 5 ? -0.62f : 0.62f);
        Ghost gh = rec.build();
        c.ok(gh.size() >= 40 && Math.abs(gh.duration() - 10) < 0.5f, "the ghost keeps a lane position per time step");
        c.ok(Math.abs(gh.xAt(1) + 0.62f) < 0.06f && Math.abs(gh.xAt(8) - 0.62f) < 0.06f && Math.abs(gh.xAt(99) - 0.62f) < 0.06f, "and replays it by time (held after the end)");
        Ghost back = Ghost.decode(gh.encode());
        c.ok(back.size() == gh.size() && back.xAt(3) == gh.xAt(3), "it survives encode and decode");
        c.finish();
    }
}
