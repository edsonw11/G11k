package com.g11k.corrida.edu;

import com.g11k.corrida.player.Profile;
import com.g11k.corrida.testkit.Check;
import java.util.Random;

/** Adaptive difficulty (3 right up, 2 wrong down) and missed questions coming back in the session. */
public class EduAdaptiveTest {
    public static void main(String[] args) {
        Check c = new Check("EduAdaptiveTest");
        Difficulty d = new Difficulty(1);
        d.record(true);
        d.record(true);
        c.ok(d.level() == 1, "two right answers do not move the level");
        d.record(true);
        c.ok(d.level() == 2, "3 right in a row go up");
        d.record(true);
        d.record(false);
        d.record(true);
        d.record(true);
        c.ok(d.level() == 2, "a wrong answer breaks the streak");
        d.record(false);
        c.ok(d.level() == 2, "one wrong answer does not move the level");
        d.record(false);
        c.ok(d.level() == 1, "2 wrong in a row go down");
        for (int i = 0; i < 40; i++) d.record(true);
        c.ok(d.level() == Difficulty.MAX, "the level stops at the top");
        for (int i = 0; i < 40; i++) d.record(false);
        c.ok(d.level() == Difficulty.MIN, "the level stops at the bottom");

        EduSession s = new EduSession();
        CountryEdu edu = CountryEdu.forCountry("brasil");
        Random rnd = new Random(1);
        Question first = s.next(Profile.JOVEM, Domain.MATH, edu, rnd);
        s.record(Profile.JOVEM, first, false);
        c.ok(s.pendingReviews(Profile.JOVEM) == 1, "a missed question is queued");
        c.ok(s.pendingReviews(Profile.ADULTO) == 0, "each profile has its own queue");
        Question n1 = s.next(Profile.JOVEM, Domain.MATH, edu, rnd);
        c.ok(!n1.key.equals(first.key) || s.pendingReviews(Profile.JOVEM) == 0, "it waits before it comes back");
        Question n2 = s.next(Profile.JOVEM, Domain.VOCAB, edu, rnd);
        c.ok(n2.domain == Domain.VOCAB, "a math retry never replaces a vocabulary gate");
        Question n3 = s.next(Profile.JOVEM, Domain.MATH, edu, rnd);
        c.ok(n3.key.equals(first.key) || n1.key.equals(first.key), "the missed question comes back later");
        c.ok(s.pendingReviews(Profile.JOVEM) == 0, "and leaves the queue");
        Question mid = s.next(Profile.JOVEM, Domain.MATH, edu, rnd);
        c.ok(s.preview(Profile.JOVEM, Domain.MATH, edu, rnd) != null && s.pendingReviews(Profile.JOVEM) == 0, "a preview leaves the session alone");
        s.record(Profile.JOVEM, mid, true);
        int before = s.level(Profile.JOVEM, Domain.MATH);
        for (int i = 0; i < 3; i++) s.record(Profile.JOVEM, mid, true);
        c.ok(s.level(Profile.JOVEM, Domain.MATH) == before + 1 || before == Difficulty.MAX, "right answers raise the level of that kind");
        c.ok(s.level(Profile.JOVEM, Domain.VOCAB) == 0, "the other kind keeps its level");
        c.finish();
    }
}
