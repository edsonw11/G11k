package com.g11k.corrida.progress;

/** What a finished race gives to the progress: plain numbers (no race classes). */
public final class RaceOutcome {
    public final float time;
    public final int overtakes, nearMisses, rightAnswers, gateCount, coins;

    public RaceOutcome(float time, int overtakes, int nearMisses, int rightAnswers, int gateCount, int coins) {
        this.time = time;
        this.overtakes = overtakes;
        this.nearMisses = nearMisses;
        this.rightAnswers = rightAnswers;
        this.gateCount = gateCount;
        this.coins = coins;
    }
}
