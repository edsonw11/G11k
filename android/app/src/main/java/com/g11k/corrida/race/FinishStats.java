package com.g11k.corrida.race;

/** What the finish screen shows: frozen when the car crosses the finish line. */
public final class FinishStats {
    public final float time;
    public final int coins, overtakes, nearMisses, hits, maxLevel, rightAnswers;
    /** The place at the finish line (1 is first) among rivals + 1 racers. */
    public final int position, racers;

    FinishStats(RaceStats s, int maxLevel, int rightAnswers, int position, int rivals) {
        this.time = s.time;
        this.coins = s.coins;
        this.overtakes = s.overtakes;
        this.nearMisses = s.nearMisses;
        this.hits = s.hits;
        this.maxLevel = maxLevel;
        this.rightAnswers = rightAnswers;
        this.position = position;
        this.racers = rivals + 1;
    }
}
