package com.g11k.corrida.race;

import com.g11k.corrida.car.CarSpec;
import com.g11k.corrida.car.Crew;
import com.g11k.corrida.player.Profile;
import com.g11k.corrida.race.gate.Gate;
import com.g11k.corrida.race.gate.GatePlan;
import com.g11k.corrida.testkit.Check;
import com.g11k.corrida.track.countries.Brasil;
import java.util.Arrays;

/** The question gate hook: a plan gives gates, the race resolves them by lane; questions never stop the race. */
public class GateTest {
    static final GatePlan TWO = (spec, profile, seed) -> Arrays.asList(
            new Gate(0.2f, "CACHORRO", new String[]{"DOG", "CAT", null}, 0, "en", "dog"),
            new Gate(0.4f, "2 + 3", new String[]{"4", "5", "6"}, 1, "pt", "cinco"));

    static Race race(Profile p) {
        return new Race(new RaceSetup(Brasil.SPEC, CarSpec.PICKUP, Crew.DAD_AND_SON, p, TWO, 3));
    }

    static void driveTo(Race r, float fraction, int lane) {
        r.devSkipTo(fraction);
        while (r.car.lane != lane) r.steer(lane > r.car.lane ? 1 : -1);
        float target = fraction + 0.02f;
        for (int i = 0; i < 60 * 10 && r.progress() < target; i++) r.update(Check.DT);
    }

    public static void main(String[] args) {
        Check c = new Check("GateTest");
        Race none = race(Profile.SO_CORRER);
        c.ok(none.gates.count() == 0, "SÓ CORRER has no questions");
        Race r = race(Profile.CRIANCA);
        c.ok(r.gates.count() == 2, "the plan's gates are on the road");
        for (int i = 0; i < 200; i++) r.update(Check.DT);
        driveTo(r, 0.19f, 0);
        c.ok(r.gates.resolved(0) && r.gates.rightAnswers() == 1, "steering into the right lane answers right");
        c.ok(r.car.boosting() || r.stats.coins >= Race.RIGHT_ANSWER_COINS, "a right answer gives turbo and coins");
        String[] v = r.takeVoice();
        while (v != null && !"en".equals(v[0])) v = r.takeVoice();
        c.ok(v != null && v[1].equals("dog"), "the voice says the word in English");
        driveTo(r, 0.39f, 2);
        c.ok(r.gates.resolved(1) && r.gates.wrongAnswers() == 1, "another lane is a wrong answer");
        c.ok(r.state() == RaceState.RACING, "a wrong answer never stops the race");
        c.throwsOn(() -> new Gate(0.5f, "X", new String[]{"A", null, null}, 1, "en", "a"), "the right lane needs an answer");
        c.throwsOn(() -> new Gate(0.99f, "X", new String[]{"A", "B", "C"}, 1, "en", "a"), "gates stand before the finish");
        c.finish();
    }
}
