package com.g11k.corrida.progress;

/**
 * The invisible tutorial: the very first race of the first country has no traffic for its first seconds and shows lane
 * arrows. It stays on until a race was finished.
 */
public final class Tutorial {
    /** Seconds of racing without traffic. */
    public static final float TRAFFIC_FREE_SECONDS = 20f;

    private Tutorial() {
    }

    public static boolean active(Progress p, int countryIndex) {
        return countryIndex == 0 && !p.tutorialDone();
    }

    /** True while the road must be empty and the arrows shown (race time in seconds since GO). */
    public static boolean quiet(boolean tutorial, float raceTime) {
        return tutorial && raceTime < TRAFFIC_FREE_SECONDS;
    }
}
