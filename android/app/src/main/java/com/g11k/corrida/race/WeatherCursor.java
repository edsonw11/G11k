package com.g11k.corrida.race;

import com.g11k.corrida.track.Weather;
import java.util.List;

/** Where the car is in the weather schedule: this section, the next one, and the smooth fade between them. */
public final class WeatherCursor {
    public static final float ICON_TIME = 3f;

    private final List<Section> sections;
    private Weather a, b, shown;
    private float fade, iconTime;

    WeatherCursor(List<Section> sections) {
        this.sections = sections;
        a = b = shown = sections.get(0).weather;
    }

    /** Moves to the segment position pseg. Returns the weather to announce when a new one shows up, otherwise null. */
    Weather update(float dt, float pseg) {
        int at = 0;
        for (int i = 0; i < sections.size(); i++) if (pseg >= sections.get(i).start) at = i;
        Section s = sections.get(at);
        a = s.weather;
        if (at + 1 < sections.size() && pseg > s.end - Road.FADE_SEGS) {
            float p = Math.max(0f, Math.min(1f, (pseg - (s.end - Road.FADE_SEGS)) / Road.FADE_SEGS));
            fade = p * p * (3 - 2 * p);
            b = sections.get(at + 1).weather;
        } else {
            fade = 0;
            b = a;
        }
        iconTime -= dt;
        Weather upcoming = fade > 0.4f ? b : a;
        if (upcoming == shown) return null;
        shown = upcoming;
        iconTime = ICON_TIME;
        return upcoming;
    }

    public Weather current() {
        return a;
    }

    public Weather next() {
        return b;
    }

    /** 0 = all current, 1 = all next. */
    public float fade() {
        return fade;
    }

    /** The last weather announced (its icon pops up for ICON_TIME seconds). */
    public Weather shown() {
        return shown;
    }

    public float iconTime() {
        return iconTime;
    }

    /** How much of this weather is on screen now, 0..1. */
    public float amount(Weather w) {
        return (a == w ? 1 - fade : 0) + (b == w ? fade : 0);
    }

    /** Traction: snow and rain make the steering softer. */
    public float grip() {
        return 1f - 0.3f * amount(Weather.SNOW) - 0.12f * amount(Weather.RAIN);
    }
}
