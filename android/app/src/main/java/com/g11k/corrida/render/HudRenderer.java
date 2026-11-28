package com.g11k.corrida.render;

import android.graphics.Canvas;
import com.g11k.corrida.look.FlagColors;
import com.g11k.corrida.race.Race;
import com.g11k.corrida.race.RaceState;
import com.g11k.corrida.race.Road;
import com.g11k.corrida.race.TimeFormat;
import com.g11k.corrida.race.TrafficCar;

/**
 * The HUD at the top of the portrait screen. One clean row: time, a progress bar in the flag colors of the country (with
 * the rivals as dots) and the coins. Below it, on the left a compact speed gauge with the overtakes, on the right the place
 * (1, 2, 3) and the power in use. The lane arrows show for the first seconds.
 */
final class HudRenderer {
    private static final float ROW = 3f, BAR_Y = 5f, BAR_H = 6f, BAR_MARGIN = 44f, GAUGE_R = 13f;
    private final Kit k;
    private final Sprites s;
    private final EnvIconRenderer envIcon;
    private final PowerIconRenderer power;

    HudRenderer(Kit k, Sprites s, EnvIconRenderer envIcon, PowerIconRenderer power) {
        this.k = k;
        this.s = s;
        this.envIcon = envIcon;
        this.power = power;
    }

    void draw(Canvas c, RaceFrame f) {
        Race r = f.race;
        int w = f.w;
        float top = f.top;
        k.textLeft(c, TimeFormat.format(r.stats.time), 4, top + ROW, 1, Kit.WHITE);
        String coins = String.valueOf(r.stats.coins);
        float cw = PixelFont.width(coins, 1);
        k.textLeft(c, coins, w - 4 - cw, top + ROW, 1, 0xFFFFD23A);
        k.sprite(c, s.coin, w - 4 - cw - 11, top + ROW - 0.5f);
        progress(c, f, top + BAR_Y);
        speedometer(c, f, 4 + GAUGE_R + 2, top + 32);
        float tx = 4 + 2 * GAUGE_R + 8;
        k.textLeft(c, "CARROS " + r.stats.overtakes, tx, top + 21, 1, Kit.WHITE);
        if (r.steps.level() > 0) k.textLeft(c, "VEL x" + r.steps.level(), tx, top + 32, 1, 0xFFFFD23A);
        place(c, f, w - 24, top + 17);
        power.draw(c, r, w - 16, top + 52);
        envIcon.draw(c, w / 2f + 18, top + 30, r.weather.shown(), r.weather.iconTime(), r.clock);
        if (r.state() == RaceState.RACING && r.hintTime > 0 && ((int) (r.clock * 4)) % 2 == 0) { // tap left or right
            arrow(c, 16, f.h * 0.62f, -1);
            arrow(c, w - 16, f.h * 0.62f, 1);
        }
    }

    /** The bar: three flag color stripes, dimmed after the car; a white dot for the car, orange dots for the rivals. */
    private void progress(Canvas c, RaceFrame f, float y) {
        float x0 = BAR_MARGIN, x1 = f.w - BAR_MARGIN;
        float done = (x1 - x0) * f.race.progress();
        int[] flag = FlagColors.of(f.track.spec);
        k.rect(c, x0 - 1, y - 1, x1 - x0 + 2, BAR_H + 2, Kit.OUTLINE);
        float stripe = BAR_H / 3f;
        for (int i = 0; i < 3; i++) {
            k.rect(c, x0, y + i * stripe, x1 - x0, stripe, dim(flag[i]));
            k.rect(c, x0, y + i * stripe, done, stripe, flag[i]);
        }
        float start = f.track.startSeg * Road.SEG, span = f.track.finishZ() - start;
        for (TrafficCar t : f.race.rivals.cars) {
            float p = Math.max(0f, Math.min(1f, (t.z - start) / span));
            k.circle(c, x0 + (x1 - x0) * p, y + BAR_H / 2f, 2.2f, 0xFFFF9A3A);
        }
        k.circle(c, x0 + done, y + BAR_H / 2f, 3.2f, Kit.OUTLINE);
        k.circle(c, x0 + done, y + BAR_H / 2f, 2.2f, Kit.WHITE);
        for (int i = 0; i < 2; i++) { // checkered flag at the end
            k.rect(c, x1 + 3, y - 1 + i * 3, 3, 3, i == 0 ? Kit.WHITE : Kit.OUTLINE);
            k.rect(c, x1 + 6, y - 1 + i * 3, 3, 3, i == 0 ? Kit.OUTLINE : Kit.WHITE);
        }
    }

    private static int dim(int color) {
        int r = ((color >> 16) & 0xFF) / 3, g = ((color >> 8) & 0xFF) / 3, b = (color & 0xFF) / 3;
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    /** The place as a big digit with a small raised ring (the font has no º), and LUGAR under it. */
    private void place(Canvas c, RaceFrame f, float cx, float y) {
        int p = f.race.position();
        int col = p == 1 ? 0xFF7CF08A : p == 2 ? 0xFFFFD23A : 0xFFFF9A3A;
        String d = String.valueOf(p);
        float x = cx - 5;
        k.textLeft(c, d, x, y, 2, col);
        float rx = x + 12, ry = y - 1;
        k.rect(c, rx - 1, ry - 1, 6, 6, Kit.OUTLINE);
        k.rect(c, rx, ry, 4, 4, col);
        k.rect(c, rx + 1, ry + 1, 2, 2, Kit.OUTLINE);
        k.textLeft(c, "LUGAR", cx - 14, y + 16, 1, Kit.WHITE);
    }

    private void speedometer(Canvas c, RaceFrame f, float cx, float cy) {
        Race r = f.race;
        float rad = GAUGE_R;
        k.circle(c, cx, cy, rad + 2, 0x99101820);
        float frac = Math.max(0f, Math.min(1f, r.car.speed / (r.car.spec.maxSpeed * 1.5f)));
        int ticks = 8;
        for (int i = 0; i < ticks; i++) {
            float a = (float) Math.PI * (1 + (i + 0.5f) / ticks);
            boolean on = (i + 0.5f) / ticks <= frac + 0.05f;
            int color = i < 4 ? 0xFF35C759 : i < 6 ? 0xFFFFD23A : 0xFFFF4A3A;
            float px = cx + (float) Math.cos(a) * (rad - 2), py = cy + (float) Math.sin(a) * (rad - 2);
            k.rect(c, px - 1.5f, py - 1.5f, 3, 3, on ? color : 0xFF3A4450);
        }
        float na = (float) Math.PI * (1 + frac);
        k.line(c, cx, cy, cx + (float) Math.cos(na) * (rad - 5), cy + (float) Math.sin(na) * (rad - 5), 1.5f, Kit.WHITE);
        k.text(c, String.valueOf(Math.round(r.car.speed / 40f)), cx, cy + 2, 1, Kit.WHITE);
    }

    private void arrow(Canvas c, float x, float y, int dir) {
        k.triangle(c, x + dir * 10, y, x - dir * 6, y - 13, x - dir * 6, y + 13, 0xCC2B1D1A);
        k.triangle(c, x + dir * 7, y, x - dir * 4, y - 9, x - dir * 4, y + 9, 0xEEFFD23A);
    }
}
