package com.g11k.corrida.look;

import com.g11k.corrida.track.Weather;

/**
 * The look of the moment, blended between two weathers (the G12k tables): tint, darkness, snow, rain, fog, sky and sun.
 * Indexed by Weather.ordinal().
 */
public final class EnvLook {
    private static final int[] TINT = {0xFFFFD9A0, 0xFFFFFFFF, 0xFFFF7A30, 0xFF101840, 0xFFDDE8F5, 0xFF56606E, 0xFFCFD6DC};
    private static final float[] TINT_AMT = {0.10f, 0f, 0.30f, 0f, 0.12f, 0.28f, 0.30f};
    private static final float[] DARK = {0f, 0f, 0.12f, 0.80f, 0.05f, 0.22f, 0.08f};
    private static final float[] SNOW = {0, 0, 0, 0, 1, 0, 0}, RAIN = {0, 0, 0, 0, 0, 1, 0}, FOG = {0, 0, 0, 0, 0, 0, 1};
    private static final int[] SKY_TOP = {0xFF7FC8F0, 0xFF5EC3F0, 0xFF6A5ACD, 0xFF050920, 0xFFB8C6D6, 0xFF6F7C8C, 0xFFC8D0D8};
    private static final int[] SKY_BOT = {0xFFFFE3C0, 0xFFBDE9FF, 0xFFFF8A3C, 0xFF1C2A5A, 0xFFE8EFF5, 0xFFA3AEBA, 0xFFE2E7EB};
    private static final float[] SUN_Y = {56, 20, 76, 120, 40, 40, 40}, SUN_A = {1, 1, 1, 0, 0, 0, 0};
    private static final int[] BANNER = {0xFFFFD23A, 0xFFFFD23A, 0xFFFF9A3A, 0xFF9FB4FF, 0xFFFFFFFF, 0xFF8FD0FF, 0xFFE0E6EA};
    public static final int NIGHT_C = 0xFF070A1A, FOG_C = 0xFFD3D9DE;

    public float dark, snow, rain, fog, tintAmt, sunY, sunA;
    public int tint, skyTop, skyBot;
    public boolean sunset;

    public void blend(Weather wa, Weather wb, float f) {
        int a = wa.ordinal(), b = wb.ordinal();
        dark = Colors.lerp(DARK[a], DARK[b], f);
        snow = Colors.lerp(SNOW[a], SNOW[b], f);
        rain = Colors.lerp(RAIN[a], RAIN[b], f);
        fog = Colors.lerp(FOG[a], FOG[b], f);
        tintAmt = Colors.lerp(TINT_AMT[a], TINT_AMT[b], f);
        tint = Colors.mix(TINT[a], TINT[b], f);
        skyTop = Colors.mix(SKY_TOP[a], SKY_TOP[b], f);
        skyBot = Colors.mix(SKY_BOT[a], SKY_BOT[b], f);
        sunY = Colors.lerp(SUN_Y[a], SUN_Y[b], f);
        sunA = Colors.lerp(SUN_A[a], SUN_A[b], f);
        sunset = wa == Weather.SUNSET || wb == Weather.SUNSET;
    }

    /** A color under the tint and a darkness k (0..1). */
    public int shade(int col, float k) {
        if (tintAmt > 0) col = Colors.mix(col, tint, tintAmt);
        return k > 0 ? Colors.mix(col, NIGHT_C, Math.min(1f, k) * 0.92f) : col;
    }

    /** Fog grows with the distance: i is the segment slot ahead of the camera. */
    public float fogAt(int i) {
        return fog * (0.15f + 0.85f * Math.min(1f, i / 60f));
    }

    public static int bannerColor(Weather w) {
        return BANNER[w.ordinal()];
    }
}
