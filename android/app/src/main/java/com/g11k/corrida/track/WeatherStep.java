package com.g11k.corrida.track;

/** One entry of a weather schedule: this weather lasts until the fraction end (0..1 of the race) and holds this many tunnels. */
public final class WeatherStep {
    public final Weather weather;
    public final float end;
    public final int tunnels;
    /** A storm: the snow of this step comes down hard and slanted (a blizzard). */
    public final boolean storm;

    public WeatherStep(Weather weather, float end, int tunnels) {
        this(weather, end, tunnels, false);
    }

    public WeatherStep(Weather weather, float end, int tunnels, boolean storm) {
        if (weather == null) throw new IllegalArgumentException("weather is required");
        if (end <= 0 || end > 1) throw new IllegalArgumentException("end must be in (0, 1]: " + end);
        if (tunnels < 0 || tunnels > 3) throw new IllegalArgumentException("0 to 3 tunnels per section: " + tunnels);
        if (storm && weather != Weather.SNOW) throw new IllegalArgumentException("only snow can be a storm");
        this.weather = weather;
        this.end = end;
        this.tunnels = tunnels;
        this.storm = storm;
    }
}
