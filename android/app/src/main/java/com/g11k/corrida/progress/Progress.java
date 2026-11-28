package com.g11k.corrida.progress;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Everything that is saved: stars and best time and ghost per country, the coins, the garage and the tutorial flag.
 * Countries are known by id, in tour order. Finishing a country gives at least 1 star and unlocks the next one.
 */
public final class Progress {
    private final List<String> order;
    private final Map<String, Integer> stars = new HashMap<>();
    private final Map<String, Float> best = new HashMap<>();
    private final Map<String, Ghost> ghosts = new HashMap<>();
    private boolean tutorialDone;
    public final Wallet wallet = new Wallet();
    public final Garage garage = new Garage();

    public Progress(List<String> countryIds) {
        this.order = new ArrayList<>(countryIds);
    }

    public int countryCount() {
        return order.size();
    }

    public int stars(String id) {
        return stars.getOrDefault(id, 0);
    }

    public int totalStars() {
        int t = 0;
        for (int s : stars.values()) t += s;
        return t;
    }

    public boolean finished(String id) {
        return stars(id) >= 1;
    }

    /** The first country is open; each other one opens when the one before was finished. */
    public boolean unlocked(int index) {
        return index == 0 || (index > 0 && index < order.size() && finished(order.get(index - 1)));
    }

    /** The country to preselect: the first one not finished yet, or the last one after the whole tour. */
    public int suggestedIndex() {
        for (int i = 0; i < order.size(); i++) if (!finished(order.get(i))) return i;
        return Math.max(0, order.size() - 1);
    }

    /** 0 when there is no time yet. */
    public float bestTime(String id) {
        return best.getOrDefault(id, 0f);
    }

    public Ghost ghost(String id) {
        return ghosts.get(id);
    }

    public boolean tutorialDone() {
        return tutorialDone;
    }

    /** Offers a time without a ghost (an older save). Returns true on a record. */
    public boolean offerBestTime(String id, float seconds) {
        if (!(seconds > 0) || (bestTime(id) > 0 && seconds >= bestTime(id))) return false;
        best.put(id, seconds);
        return true;
    }

    /** The selected car, safe: falls back to the default pickup if the stars are not there. */
    public String selectedCar() {
        String c = garage.car();
        return CarUnlocks.unlocked(c, totalStars()) ? c : CarUnlocks.DEFAULT;
    }

    /**
     * Records a finished race: stars (never lowered), coins, record and its ghost, the tutorial flag. Returns what
     * changed. An unknown country id is still stored, it just opens nothing.
     */
    public RaceReward record(String id, RaceOutcome o, Ghost run) {
        int index = order.indexOf(id);
        StarReport report = StarRules.evaluate(index, o);
        int before = totalStars();
        boolean firstFinish = !finished(id);
        stars.put(id, Math.max(stars(id), report.stars()));
        boolean record = offerBestTime(id, o.time);
        if (record && run != null) ghosts.put(id, run);
        wallet.add(o.coins);
        tutorialDone = true;
        int after = totalStars();
        boolean opensNext = firstFinish && index >= 0 && index + 1 < order.size();
        return new RaceReward(report, o.coins, after - before, record, opensNext, CarUnlocks.newlyUnlocked(before, after));
    }

    // ---- used by the codec (package private)

    void setStars(String id, int value) {
        stars.put(id, Math.max(0, Math.min(3, value)));
    }

    void setBest(String id, float value) {
        if (value > 0 && value < 36000f) best.put(id, value);
    }

    void setGhost(String id, Ghost g) {
        if (g != null) ghosts.put(id, g);
    }

    void setTutorialDone(boolean value) {
        tutorialDone = value;
    }

    List<String> knownCountryKeys() {
        List<String> keys = new ArrayList<>(order);
        for (String k : stars.keySet()) if (!keys.contains(k)) keys.add(k);
        for (String k : best.keySet()) if (!keys.contains(k)) keys.add(k);
        for (String k : ghosts.keySet()) if (!keys.contains(k)) keys.add(k);
        return keys;
    }
}
