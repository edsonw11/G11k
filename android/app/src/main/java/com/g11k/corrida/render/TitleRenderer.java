package com.g11k.corrida.render;

import android.graphics.Canvas;
import com.g11k.corrida.game.Game;
import com.g11k.corrida.game.Layout;
import com.g11k.corrida.race.TimeFormat;

/** The title over the waiting race: name, first country, big JOGAR button, GARAGEM, the 16/32 BITS, sound and profile chips, the record, stars and coins. */
final class TitleRenderer {
    private final Kit k;
    private final Ui ui;

    TitleRenderer(Kit k, Ui ui) {
        this.k = k;
        this.ui = ui;
    }

    void draw(Canvas c, Game g) {
        int w = g.viewW, top = g.safeTop;
        ui.chip(c, Layout.hdChip(top), g.hd ? "32 BITS" : "16 BITS", g.hd ? 0xFF7E57C2 : 0xFF26A69A);
        ui.chip(c, Layout.profileChip(w, top), g.profile.labelPt, 0xFFFF8A3D);
        ui.chip(c, Layout.muteChip(w, top), g.muted ? "MUDO" : "SOM", g.muted ? 0xFF78909C : 0xFF43A047);
        float b = (float) Math.abs(Math.sin(g.time * 2.5f)) * 3;
        k.text(c, "VOLTA AO", w / 2f, top + 36 - b, 3, 0xFFFFD23A);
        k.text(c, "MUNDO", w / 2f, top + 62 - b, 3, 0xFFFF7043);
        k.text(c, g.progress().totalStars() == 0 ? "PRIMEIRA PARADA:" : "PRÓXIMA PARADA:", w / 2f, top + 92, 1, Kit.WHITE);
        k.text(c, g.trackSpec().name.pt, w / 2f, top + 102, 2, 0xFF7CF08A);
        float[] play = Layout.playButton(w, g.viewH);
        ui.button(c, play, "JOGAR", (float) Math.abs(Math.sin(g.time * 4)) * 3);
        if (g.best.exists()) k.text(c, "RECORDE " + TimeFormat.format(g.best.get()), w / 2f, play[1] + play[3] + 10, 1, Kit.WHITE);
        ui.chip(c, Layout.garageButton(w, g.viewH), "GARAGEM", 0xFF5C6BC0);
        k.text(c, "ESTRELAS " + g.progress().totalStars() + "  MOEDAS " + g.progress().wallet.coins(), w / 2f, g.viewH - 12, 1, Kit.WHITE);
    }
}
