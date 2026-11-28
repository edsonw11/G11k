package com.g11k.corrida.render;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import com.g11k.corrida.game.Game;
import com.g11k.corrida.game.Layout;
import com.g11k.corrida.progress.CarUnlocks;
import com.g11k.corrida.progress.RaceReward;
import com.g11k.corrida.progress.StarReport;
import com.g11k.corrida.race.FinishStats;
import com.g11k.corrida.race.TimeFormat;

/** The finish panel: three stars with their goals, time, coins, the record, a new car, and DE NOVO / PRÓXIMO PAÍS. */
final class ResultRenderer {
    private final Kit k;
    private final Ui ui;
    private final Bitmap coin;
    private final StarIcons stars;

    ResultRenderer(Kit k, Ui ui, Sprites s) {
        this.k = k;
        this.ui = ui;
        this.coin = s.coin;
        this.stars = new StarIcons(k, s.star);
    }

    void draw(Canvas c, Game g) {
        FinishStats r = g.race().result();
        RaceReward rw = g.reward();
        if (r == null || rw == null) return;
        StarReport sr = rw.report;
        int w = g.viewW;
        float px = 8, pw = w - 16, top = g.safeTop + 6;
        float t = Math.min(1f, g.screenTime * 4);
        float y0 = top - (1 - t) * 40, ph = g.viewH - 58 - top;
        ui.panel(c, px, y0, pw, ph);
        k.font.drawCentered(c, "CHEGADA!", w / 2f, y0 + 7, 2, 0xFF2E9B4E, 0);
        k.font.drawCentered(c, g.trackSpec().name.pt, w / 2f, y0 + 25, 1, Kit.OUTLINE, 0);
        int earned = sr.stars();
        float sx = (w - 3 * 22 - 2 * 4) / 2f;
        for (int i = 0; i < 3; i++) {
            float pop = g.screenTime > 0.25f * (i + 1) ? 22 : 14;
            stars.one(c, i < earned, sx + i * 26 + (22 - pop) / 2f, y0 + 37 + (22 - pop) / 2f, pop);
        }
        float left = px + 8, right = px + pw - 8, y = y0 + 64;
        goal(c, "CHEGAR", "OK", true, left, right, y);
        goal(c, "PASSAR " + sr.overtakeGoal, String.valueOf(sr.overtakes), sr.overtakeStar, left, right, y + 12);
        String third = sr.learning ? "ACERTAR " + sr.thirdGoal : "RASPAR " + sr.thirdGoal;
        String value = sr.learning ? sr.thirdValue + " DE " + g.race().gates.count() : String.valueOf(sr.thirdValue);
        goal(c, third, value, sr.thirdStar, left, right, y + 24);
        y += 40;
        ui.row(c, "TEMPO", TimeFormat.format(r.time), left, right, y, 0xFF2E7BD5);
        ui.row(c, "MOEDAS", "+" + rw.coins, left, right - 11, y + 12, 0xFFD08A10);
        k.sprite(c, coin, right - 8, y + 11.5f);
        float ry = y + 26;
        if (g.newRecord) {
            if (((int) (g.screenTime * 4)) % 2 == 0) k.font.drawCentered(c, "NOVO RECORDE!", w / 2f, ry, 1, 0xFFE53935, 0);
        } else if (g.best.exists()) {
            ui.row(c, "RECORDE", TimeFormat.format(g.best.get()), left, right, ry, Kit.OUTLINE);
        }
        if (!rw.newCars.isEmpty() && ry + 24 < y0 + ph) {
            k.font.drawCentered(c, "CARRO NOVO!", w / 2f, ry + 14, 1, 0xFF5C6BC0, 0);
            k.font.drawCentered(c, CarUnlocks.label(rw.newCars.get(0)), w / 2f, ry + 24, 1, Kit.OUTLINE, 0);
        } else if (rw.nextCountryUnlocked && ry + 24 < y0 + ph) {
            k.font.drawCentered(c, "PAIS NOVO ABERTO!".replace("PAIS", "PAÍS"), w / 2f, ry + 14, 1, 0xFF2E9B4E, 0);
        }
        float bump = (float) Math.abs(Math.sin(g.time * 3)) * 1.5f;
        ui.button(c, Layout.againButton(w, g.viewH), "DE NOVO", bump);
        ui.button(c, Layout.nextButton(w, g.viewH), g.hasNextCountry() ? "PRÓXIMO PAÍS" : "MAPA", bump);
    }

    private void goal(Canvas c, String label, String value, boolean done, float left, float right, float y) {
        stars.one(c, done, left, y - 1, 9);
        k.font.draw(c, label, left + 12, y, 1, done ? 0xFF2E9B4E : Kit.OUTLINE, 0);
        k.font.draw(c, value, right - PixelFont.width(value, 1), y, 1, done ? 0xFF2E9B4E : 0xFF78909C, 0);
    }
}
