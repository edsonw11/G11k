package com.g11k.corrida.progress;

/**
 * The 3 stars of a race: finished, overtake goal, and the third goal (right answers; with no questions it is a near
 * miss goal). Knows its goals and what was reached, so the result screen can show both.
 */
public final class StarReport {
    public final boolean finished, overtakeStar, thirdStar;
    /** True when the third star is about right answers; false when it is the near miss goal. */
    public final boolean learning;
    public final int overtakeGoal, overtakes, thirdGoal, thirdValue;

    StarReport(boolean finished, int overtakeGoal, int overtakes, boolean learning, int thirdGoal, int thirdValue) {
        this.finished = finished;
        this.overtakeGoal = overtakeGoal;
        this.overtakes = overtakes;
        this.overtakeStar = finished && overtakes >= overtakeGoal;
        this.learning = learning;
        this.thirdGoal = thirdGoal;
        this.thirdValue = thirdValue;
        this.thirdStar = finished && thirdValue >= thirdGoal;
    }

    public int stars() {
        return (finished ? 1 : 0) + (overtakeStar ? 1 : 0) + (thirdStar ? 1 : 0);
    }
}
