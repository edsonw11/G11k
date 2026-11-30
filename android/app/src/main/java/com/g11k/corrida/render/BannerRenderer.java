package com.g11k.corrida.render;

import android.graphics.Canvas;
import com.g11k.corrida.game.BannerPlacement;
import com.g11k.corrida.game.Layout;
import com.g11k.corrida.look.EnvLook;
import com.g11k.corrida.race.Banners;
import com.g11k.corrida.track.Weather;

/** The big word in the middle of the sky: NOITE!, MAIS RÁPIDO!, PASSOU 10 CARROS!, CHEGADA! */
final class BannerRenderer {
    private final Kit k;

    BannerRenderer(Kit k) {
        this.k = k;
    }

    void draw(Canvas c, RaceFrame f) {
        String text = f.race.banners.current();
        if (text == null) return;
        float pop = Math.min(1f, (Banners.SHOW_TIME - f.race.banners.timeLeft()) * 6);
        int scale = pop < 1 ? 2 : 3;
        float y = f.top + (f.race.lights.bulbShowing() ? 116 : 52) - (float) Math.abs(Math.sin(f.race.clock * 5)) * 3;
        float[] spot = BannerPlacement.place(text, scale, f.w, y, Layout.exitChip(f.top));
        k.textLeft(c, text, spot[0], spot[1], (int) spot[2], color(text));
    }

    static int color(String text) {
        for (Weather w : Weather.values()) if (w.bannerPt.equals(text)) return EnvLook.bannerColor(w);
        if (text.startsWith("BATEU")) return 0xFFFF5A4A;
        if (text.startsWith("PASSOU") || text.startsWith("PRIMEIRO")) return 0xFF7CF08A;
        if (text.startsWith("MAIS")) return 0xFFFF8A3A;
        if (text.startsWith("CHEGADA") || text.startsWith("JÁ")) return 0xFF7CF08A;
        return 0xFFFFD23A;
    }
}
