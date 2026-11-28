package com.g11k.corrida.race;

import com.g11k.corrida.testkit.Check;

public class SpeedStepsTest {
    public static void main(String[] args) {
        Check c = new Check("SpeedStepsTest");
        SpeedSteps s = new SpeedSteps();
        c.ok(s.level() == 0 && s.multiplier() == 1f, "starts at x1.0");
        float t = 0;
        while (t < 4.4f) {
            s.update(Check.DT, true);
            t += Check.DT;
        }
        c.ok(s.level() == 0, "no step before 4.5 s of clean driving");
        boolean stepped = false;
        for (int i = 0; i < 12; i++) stepped |= s.update(Check.DT, true);
        c.ok(stepped && s.level() == 1, "one step after 4.5 s");
        c.ok(Math.abs(s.multiplier() - 1.1f) < 1e-4, "a step is +10%");
        for (int i = 0; i < 60 * 60; i++) s.update(Check.DT, true);
        c.ok(s.level() == SpeedSteps.MAX_LEVEL && Math.abs(s.multiplier() - 1.5f) < 1e-4, "at most +50%");
        s.bump();
        c.ok(s.level() == 3, "a bump costs two steps");
        c.ok(s.maxLevel() == 5, "the best level is remembered");
        s.bump();
        s.bump();
        c.ok(s.level() == 0, "never below zero");
        for (int i = 0; i < 60 * 10; i++) s.update(Check.DT, false);
        c.ok(s.level() == 0, "no steps while not eligible (slow or spinning)");
        for (int i = 0; i < 60 * 3; i++) s.update(Check.DT, true);
        s.bump();
        for (int i = 0; i < 60 * 3; i++) s.update(Check.DT, true);
        c.ok(s.level() == 0, "a bump restarts the clean time");
        c.finish();
    }
}
