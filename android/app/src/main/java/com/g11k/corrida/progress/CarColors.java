package com.g11k.corrida.progress;

/** The paint jobs of every car: a palette index per car. Index 0 is the original color and is free; the rest cost coins. */
public final class CarColors {
    public static final int COUNT = 6;
    private static final int[] PRICE = {0, 25, 25, 40, 40, 60};
    private static final int[] ARGB = {0xFFE8E8E8, 0xFFE53935, 0xFF1E88E5, 0xFF43A047, 0xFFEC407A, 0xFFFFB300};

    private CarColors() {
    }

    public static boolean valid(int index) {
        return index >= 0 && index < COUNT;
    }

    public static int price(int index) {
        return valid(index) ? PRICE[index] : 0;
    }

    /** The swatch color (also a good tint for the car sprite). */
    public static int argb(int index) {
        return valid(index) ? ARGB[index] : ARGB[0];
    }
}
