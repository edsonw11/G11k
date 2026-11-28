package com.g11k.corrida.progress;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Cars unlock by the total of stars (36 in the whole tour), never with money. */
public final class CarUnlocks {
    public static final String DEFAULT = "picape";
    public static final List<String> IDS = Collections.unmodifiableList(
            Arrays.asList("picape", "fusca", "jipe", "buggy", "van", "super_picape"));
    private static final int[] STARS = {0, 4, 10, 18, 26, 32};
    private static final String[] LABELS = {"PICAPE", "FUSCA", "JIPE", "BUGGY", "VAN", "SUPER PICAPE"};

    private CarUnlocks() {
    }

    public static boolean known(String id) {
        return IDS.contains(id);
    }

    /** Total stars needed for this car (0 for an unknown id: it is never locked out). */
    public static int starsNeeded(String id) {
        int i = IDS.indexOf(id);
        return i < 0 ? 0 : STARS[i];
    }

    public static boolean unlocked(String id, int totalStars) {
        return totalStars >= starsNeeded(id);
    }

    /** The label for the garage (UI, Portuguese). */
    public static String label(String id) {
        int i = IDS.indexOf(id);
        return i < 0 ? id.toUpperCase() : LABELS[i];
    }

    /** The cars that unlock when the total goes from before to after. */
    public static List<String> newlyUnlocked(int before, int after) {
        java.util.ArrayList<String> out = new java.util.ArrayList<>();
        for (String id : IDS) if (starsNeeded(id) > before && starsNeeded(id) <= after) out.add(id);
        return out;
    }
}
