package com.g11k.corrida.race;

import com.g11k.corrida.track.Weather;

/** A stretch of road [start, end) with one weather. */
public final class Section {
    public final int start, end;
    public final Weather weather;

    Section(int start, int end, Weather weather) {
        this.start = start;
        this.end = end;
        this.weather = weather;
    }
}
