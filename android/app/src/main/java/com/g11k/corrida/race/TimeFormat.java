package com.g11k.corrida.race;

/** Race times as the screen shows them: 1:52.3 */
public final class TimeFormat {
    private TimeFormat() {
    }

    public static String format(float seconds) {
        int tenths = Math.max(0, Math.round(seconds * 10));
        int min = tenths / 600, sec = (tenths / 10) % 60, t = tenths % 10;
        return min + ":" + (sec < 10 ? "0" : "") + sec + "." + t;
    }
}
