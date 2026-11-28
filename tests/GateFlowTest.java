package com.g11k.corrida.race;

import com.g11k.corrida.car.CarSpec;
import com.g11k.corrida.car.Crew;
import com.g11k.corrida.edu.EduGatePlan;
import com.g11k.corrida.edu.Domain;
import com.g11k.corrida.player.Profile;
import com.g11k.corrida.race.gate.Gate;
import com.g11k.corrida.race.gate.GateRunner;
import com.g11k.corrida.testkit.Check;
import com.g11k.corrida.track.countries.Brasil;
import java.util.Arrays;

/** The runner with the edu plan: gates are refreshed before they come up, answers feed the session, and the flash decays. */
public class GateFlowTest {
    public static void main(String[] args) {
        Check c = new Check("GateFlowTest");
        EduGatePlan plan = new EduGatePlan();
        Race r = new Race(new RaceSetup(Brasil.SPEC, CarSpec.PICKUP, Crew.DAD_AND_SON, Profile.JOVEM, plan, 21));
        GateRunner g = r.gates;
        c.ok(g.count() >= 3, "the race keeps most gates (the Race drops tunnels)");
        Gate before = g.gate(0);
        c.ok(before.prompt != null && before.answer(before.correctLane) != null, "gates have a prompt and a right answer");
        c.ok(g.flash() == 0f, "no flash before an answer");

        // answer every gate wrong on purpose: the session queues the missed questions and the level never goes below 0
        boolean allResolved = true;
        for (int n = 0; n < g.count(); n++) {
            int wrongLane = (g.gate(n).correctLane + 1) % 3;
            if (g.gate(n).answer(wrongLane) == null) wrongLane = (wrongLane + 1) % 3;
            float pseg = g.segment(n) + 0.5f;
            Object out = g.update(pseg, wrongLane);
            allResolved &= out != null && g.resolved(n);
            if (n == 0) c.ok(g.flash() > 0.9f && !g.flashRight(), "a wrong answer starts a red flash");
        }
        c.ok(allResolved, "every gate resolves when crossed");
        c.ok(g.wrongAnswers() == g.count(), "wrong answers are counted");
        c.ok(plan.session().pendingReviews(Profile.JOVEM) > 0 || g.count() <= 2, "missed questions wait in the session");
        for (int i = 0; i < GateRunner.FLASH_FRAMES + 2; i++) g.update(0f, 1);
        c.ok(g.flash() == 0f, "the flash fades");

        // a second race in the same session: the missed ones come back
        Race r2 = new Race(new RaceSetup(Brasil.SPEC, CarSpec.PICKUP, Crew.DAD_AND_SON, Profile.JOVEM, plan, 22));
        GateRunner g2 = r2.gates;
        int pendingBefore = plan.session().pendingReviews(Profile.JOVEM);
        for (int n = 0; n < g2.count(); n++) g2.update(g2.segment(n) + 0.5f, g2.gate(n).correctLane);
        c.ok(g2.rightAnswers() == g2.count() && g2.flashRight(), "right answers flash green");
        c.ok(plan.session().pendingReviews(Profile.JOVEM) < pendingBefore || pendingBefore == 0, "missed questions came back and left the queue");
        c.ok(plan.session().level(Profile.JOVEM, Domain.MATH) >= 0, "the level stays in range");

        // the voice line
        Race r3 = new Race(new RaceSetup(Brasil.SPEC, CarSpec.PICKUP, Crew.DAD_AND_SON, Profile.ADULTO, new EduGatePlan(), 5));
        boolean voices = true;
        for (int n = 0; n < r3.gates.count(); n++) {
            Gate x = r3.gates.gate(n);
            voices &= Arrays.asList("en", "es", "pt").contains(x.sayLang) && !x.sayText.isEmpty();
        }
        c.ok(voices, "every gate has a voice line in en, es or pt");
        c.finish();
    }
}
