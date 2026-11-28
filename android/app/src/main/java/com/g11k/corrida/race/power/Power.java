package com.g11k.corrida.race.power;

/** What an item box gives. One at a time, used at once (no extra button). */
public enum Power {
    TURBO("TURBO!"), SHIELD("ESCUDO!"), MAGNET("ÍMÃ!");

    public final String bannerPt;

    Power(String bannerPt) {
        this.bannerPt = bannerPt;
    }
}
