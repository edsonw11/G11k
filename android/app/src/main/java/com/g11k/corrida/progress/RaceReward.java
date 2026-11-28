package com.g11k.corrida.progress;

import java.util.Collections;
import java.util.List;

/** What a finished race changed: the stars, the coins, the record and the cars it unlocked. */
public final class RaceReward {
    public final StarReport report;
    public final int coins, starsGained;
    public final boolean newRecord, nextCountryUnlocked;
    /** Car ids that unlocked with this race. */
    public final List<String> newCars;

    RaceReward(StarReport report, int coins, int starsGained, boolean newRecord, boolean nextCountryUnlocked, List<String> newCars) {
        this.report = report;
        this.coins = coins;
        this.starsGained = starsGained;
        this.newRecord = newRecord;
        this.nextCountryUnlocked = nextCountryUnlocked;
        this.newCars = Collections.unmodifiableList(newCars);
    }
}
