package com.g11k.corrida.edu;

import com.g11k.corrida.player.Profile;
import java.util.EnumMap;
import java.util.Map;
import java.util.Random;

/**
 * What the player has learned so far in this session (the app run): an adaptive level for math and for vocabulary per
 * profile, and the questions that were missed and must come back. Lives as long as the plan that owns it.
 */
public final class EduSession {
    private final Map<Profile, Difficulty[]> levels = new EnumMap<>(Profile.class);
    private final Map<Profile, ReviewQueue> reviews = new EnumMap<>(Profile.class);

    public int level(Profile profile, Domain domain) {
        return difficulty(profile, domain).level();
    }

    public int pendingReviews(Profile profile) {
        return queue(profile).size();
    }

    /** The next question to ask: a missed one that is due, or a new one at the current level. */
    public Question next(Profile profile, Domain domain, CountryEdu edu, Random rnd) {
        ReviewQueue q = queue(profile);
        q.tick();
        Question due = q.takeDue(domain);
        return due != null ? due : fresh(profile, domain, edu, rnd);
    }

    /** A question for a gate that is planned early: the review queue and the levels stay as they are. */
    public Question preview(Profile profile, Domain domain, CountryEdu edu, Random rnd) {
        return fresh(profile, domain, edu, rnd);
    }

    /** The answer of the player: moves the level, queues a missed question (a retry answered right is simply not queued again). */
    public void record(Profile profile, Question question, boolean right) {
        difficulty(profile, question.domain).record(right);
        if (!right) queue(profile).miss(question);
    }

    private Question fresh(Profile profile, Domain domain, CountryEdu edu, Random rnd) {
        int level = level(profile, domain);
        return domain == Domain.MATH ? MathQuestions.make(profile, level, rnd) : VocabQuestions.make(profile, level, edu, rnd);
    }

    private Difficulty difficulty(Profile p, Domain d) {
        return levels.computeIfAbsent(p, k -> new Difficulty[]{new Difficulty(0), new Difficulty(0)})[d.ordinal()];
    }

    private ReviewQueue queue(Profile p) {
        return reviews.computeIfAbsent(p, k -> new ReviewQueue());
    }
}
