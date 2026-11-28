package com.g11k.corrida.progress;

/** The goals of a race and how a result turns into stars. Pure rules. */
public final class StarRules {
    /** Near misses for the third star when there are no questions (SÓ CORRER). */
    public static final int NEAR_MISS_GOAL = 6;
    private static final int OVERTAKE_BASE = 20, OVERTAKE_PER_COUNTRY = 1, OVERTAKE_MAX = 30, TUTORIAL_OVERTAKES = 14;

    private StarRules() {
    }

    /** Cars to overtake for the second star: a little more in each country (the first race has a quiet start). */
    public static int overtakeGoal(int countryIndex) {
        if (countryIndex <= 0) return TUTORIAL_OVERTAKES;
        return Math.min(OVERTAKE_MAX, OVERTAKE_BASE + OVERTAKE_PER_COUNTRY * countryIndex);
    }

    /** Right answers for the third star: two thirds of the gates, at least 1. */
    public static int answerGoal(int gateCount) {
        return Math.max(1, (gateCount * 2 + 2) / 3);
    }

    public static StarReport evaluate(int countryIndex, RaceOutcome o) {
        boolean learning = o.gateCount > 0;
        int goal = learning ? answerGoal(o.gateCount) : NEAR_MISS_GOAL;
        int value = learning ? o.rightAnswers : o.nearMisses;
        return new StarReport(true, overtakeGoal(countryIndex), o.overtakes, learning, goal, value);
    }
}
