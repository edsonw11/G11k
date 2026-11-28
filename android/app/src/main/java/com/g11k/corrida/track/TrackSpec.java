package com.g11k.corrida.track;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Everything that makes one country's race: plain data, no logic beyond validation. race.TrackBuilder turns it into a Track.
 * Create one with the Builder (see countries.Brasil). Lengths are in road segments (200 world units each; about 30 per second
 * at full speed).
 */
public final class TrackSpec {
    public static final int MIN_LENGTH = 600, MAX_LENGTH = 8000;

    public final String id;
    public final LocalizedText name;
    public final Scenery scenery;
    public final Palette palette;
    public final List<WeatherStep> weather;
    public final List<Landmark> landmarks;
    /** 1 = the G12k city road; 0 = empty road; up to 3. */
    public final float trafficDensity;
    /** Segments from the start line to the finish line. */
    public final int length;
    /** 1 = G12k curves and hills; 0 = flat and straight. */
    public final float curviness, hilliness;
    /** The same seed always builds the same road. */
    public final long seed;

    private TrackSpec(Builder b) {
        this.id = b.id;
        this.name = b.name;
        this.scenery = b.scenery;
        this.palette = b.palette;
        this.weather = Collections.unmodifiableList(new ArrayList<>(b.weather));
        this.landmarks = Collections.unmodifiableList(new ArrayList<>(b.landmarks));
        this.trafficDensity = b.trafficDensity;
        this.length = b.length;
        this.curviness = b.curviness;
        this.hilliness = b.hilliness;
        this.seed = b.seed;
    }

    /** True when the weather step at this fraction of the race (0..1) is a storm (blizzard). */
    public boolean stormAt(float progress) {
        for (WeatherStep s : weather) {
            if (progress <= s.end) return s.storm;
        }
        return false;
    }

    /** Total tunnels on the track: the sum of the tunnels of every weather step. */
    public int tunnelCount() {
        int n = 0;
        for (WeatherStep s : weather) n += s.tunnels;
        return n;
    }

    public static Builder builder(String id) {
        return new Builder(id);
    }

    /** Fluent builder; build() checks the spec so a broken country fails in the tests, not on the phone. */
    public static final class Builder {
        private final String id;
        private LocalizedText name;
        private Scenery scenery = Scenery.COUNTRYSIDE;
        private Palette palette = Palette.CLASSIC;
        private final List<WeatherStep> weather = new ArrayList<>();
        private final List<Landmark> landmarks = new ArrayList<>();
        private float trafficDensity = 1f, curviness = 1f, hilliness = 1f;
        private int length = 3600;
        private long seed = 1;

        private Builder(String id) {
            this.id = id;
        }

        public Builder name(String pt, String en, String es) {
            this.name = new LocalizedText(pt, en, es);
            return this;
        }

        public Builder scenery(Scenery s) {
            this.scenery = s;
            return this;
        }

        public Builder palette(Palette p) {
            this.palette = p;
            return this;
        }

        /** Adds the next weather section: it lasts until the fraction end of the race. */
        public Builder weather(Weather w, float end) {
            return weather(w, end, 0);
        }

        /** Adds a snow section that is a blizzard. */
        public Builder blizzard(float end) {
            weather.add(new WeatherStep(Weather.SNOW, end, 0, true));
            return this;
        }

        /** Same, with tunnels inside that section. */
        public Builder weather(Weather w, float end, int tunnels) {
            weather.add(new WeatherStep(w, end, tunnels));
            return this;
        }

        public Builder landmark(LandmarkKind kind, float at, float side, String pt, String en, String es) {
            landmarks.add(new Landmark(kind, at, side, new LocalizedText(pt, en, es)));
            return this;
        }

        public Builder traffic(float density) {
            this.trafficDensity = density;
            return this;
        }

        public Builder length(int segments) {
            this.length = segments;
            return this;
        }

        public Builder shape(float curviness, float hilliness) {
            this.curviness = curviness;
            this.hilliness = hilliness;
            return this;
        }

        public Builder seed(long seed) {
            this.seed = seed;
            return this;
        }

        public TrackSpec build() {
            if (id == null || !id.matches("[a-z_]+")) throw new IllegalArgumentException("id must be lower case letters: " + id);
            if (name == null) throw new IllegalArgumentException(id + ": name is required");
            if (scenery == null || palette == null) throw new IllegalArgumentException(id + ": scenery and palette are required");
            if (weather.isEmpty()) throw new IllegalArgumentException(id + ": the weather schedule is empty");
            float last = 0;
            for (WeatherStep s : weather) {
                if (s.end <= last) throw new IllegalArgumentException(id + ": weather ends must grow");
                if (s.end - last < 0.08f) throw new IllegalArgumentException(id + ": a weather section is too short");
                last = s.end;
            }
            if (last != 1f) throw new IllegalArgumentException(id + ": the last weather section must end at 1");
            if (length < MIN_LENGTH || length > MAX_LENGTH) throw new IllegalArgumentException(id + ": length out of range: " + length);
            if (trafficDensity < 0 || trafficDensity > 3) throw new IllegalArgumentException(id + ": traffic density in 0..3");
            if (curviness < 0 || curviness > 2 || hilliness < 0 || hilliness > 2) throw new IllegalArgumentException(id + ": shape in 0..2");
            return new TrackSpec(this);
        }
    }
}
