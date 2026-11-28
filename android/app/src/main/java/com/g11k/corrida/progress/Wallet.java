package com.g11k.corrida.progress;

/** The coins of the player. Earned in races, spent on colors. Never negative. */
public final class Wallet {
    private int coins;

    public int coins() {
        return coins;
    }

    public void set(int value) {
        coins = Math.max(0, value);
    }

    public void add(int amount) {
        if (amount > 0) coins = (int) Math.min(Integer.MAX_VALUE, (long) coins + amount);
    }

    /** Takes the price when there is enough. Returns false and keeps the coins otherwise. */
    public boolean spend(int price) {
        if (price < 0 || price > coins) return false;
        coins -= price;
        return true;
    }
}
