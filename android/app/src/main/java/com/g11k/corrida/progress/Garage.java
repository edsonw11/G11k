package com.g11k.corrida.progress;

import java.util.HashMap;
import java.util.Map;

/** What the player owns and has selected: the car and one color per car. Cars come from stars, colors from coins. */
public final class Garage {
    /** What a tap on a color did. */
    public enum ColorTap { SELECTED, BOUGHT, TOO_POOR }

    private final Map<String, Integer> owned = new HashMap<>();
    private final Map<String, Integer> chosen = new HashMap<>();
    private String car = CarUnlocks.DEFAULT;

    public String car() {
        return car;
    }

    /** Selects a car when its stars are there. Returns true when it changed or already was the one. */
    public boolean selectCar(String id, int totalStars) {
        if (!CarUnlocks.known(id) || !CarUnlocks.unlocked(id, totalStars)) return false;
        car = id;
        return true;
    }

    /** Back to the default car when the saved one is not unlocked (a broken save never locks the player out). */
    void forceCar(String id) {
        car = CarUnlocks.known(id) ? id : CarUnlocks.DEFAULT;
    }

    public boolean owns(String carId, int color) {
        return color == 0 || (CarColors.valid(color) && (owned.getOrDefault(carId, 0) & (1 << color)) != 0);
    }

    public int ownedMask(String carId) {
        return owned.getOrDefault(carId, 0) | 1;
    }

    void setOwnedMask(String carId, int mask) {
        owned.put(carId, (mask & ((1 << CarColors.COUNT) - 1)) | 1);
    }

    /** The selected palette index of a car (0 when none). */
    public int color(String carId) {
        return chosen.getOrDefault(carId, 0);
    }

    public int color() {
        return color(car);
    }

    void setColor(String carId, int color) {
        chosen.put(carId, CarColors.valid(color) ? color : 0);
    }

    /** Selects an owned color, or buys it when the coins are there. */
    public ColorTap tapColor(String carId, int color, Wallet wallet) {
        if (!CarColors.valid(color)) return ColorTap.TOO_POOR;
        if (owns(carId, color)) {
            chosen.put(carId, color);
            return ColorTap.SELECTED;
        }
        if (!wallet.spend(CarColors.price(color))) return ColorTap.TOO_POOR;
        owned.put(carId, ownedMask(carId) | (1 << color));
        chosen.put(carId, color);
        return ColorTap.BOUGHT;
    }
}
