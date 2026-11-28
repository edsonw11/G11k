package com.g11k.corrida.progress;

/**
 * The best run of a country as lane positions sampled every STEP seconds (x on the road, -1 to 1: the same unit as the
 * car's x). Immutable; serializes to a short string of base 36 digits.
 */
public final class Ghost {
    public static final float STEP = 0.25f;
    private static final int LEVELS = 36;

    private final byte[] samples;

    Ghost(byte[] samples) {
        this.samples = samples.clone();
    }

    public int size() {
        return samples.length;
    }

    public float duration() {
        return samples.length * STEP;
    }

    /** Where the ghost is at this race time (held at the last sample after the end), or 0 when empty. */
    public float xAt(float t) {
        if (samples.length == 0) return 0;
        float f = Math.max(0f, t) / STEP;
        int i = (int) f;
        if (i >= samples.length - 1) return value(samples.length - 1);
        float k = f - i;
        return value(i) * (1 - k) + value(i + 1) * k;
    }

    private float value(int i) {
        return samples[i] / (LEVELS - 1f) * 2f - 1f;
    }

    static byte quantize(float x) {
        float c = Math.max(-1f, Math.min(1f, Float.isNaN(x) ? 0 : x));
        return (byte) Math.round((c + 1f) / 2f * (LEVELS - 1));
    }

    public String encode() {
        StringBuilder sb = new StringBuilder(samples.length);
        for (byte b : samples) sb.append(Character.forDigit(b, LEVELS));
        return sb.toString();
    }

    /** Null when the text is empty or has a character that is not a base 36 digit. */
    public static Ghost decode(String text) {
        if (text == null || text.isEmpty()) return null;
        byte[] b = new byte[text.length()];
        for (int i = 0; i < b.length; i++) {
            int d = Character.digit(text.charAt(i), LEVELS);
            if (d < 0) return null;
            b[i] = (byte) d;
        }
        return new Ghost(b);
    }
}
