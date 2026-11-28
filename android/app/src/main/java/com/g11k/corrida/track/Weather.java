package com.g11k.corrida.track;

/** Time of day and weather of a stretch of road. The look tables (look.EnvLook) are indexed by ordinal(): keep the order. */
public enum Weather {
    MORNING("MANHÃ!"), NOON("SOL!"), SUNSET("PÔR DO SOL!"), NIGHT("NOITE!"), SNOW("NEVE!"), RAIN("CHUVA!"), FOG("NEBLINA!");

    /** The big word shown when this section starts (UI text, Portuguese). */
    public final String bannerPt;

    Weather(String bannerPt) {
        this.bannerPt = bannerPt;
    }

    /** Dark sections need the headlights, like tunnels. */
    public boolean dark() {
        return this == NIGHT;
    }
}
