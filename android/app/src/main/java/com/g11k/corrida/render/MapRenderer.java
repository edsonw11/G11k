package com.g11k.corrida.render;

import android.graphics.Canvas;
import com.g11k.corrida.game.Game;
import com.g11k.corrida.game.Layout;
import com.g11k.corrida.progress.Progress;
import com.g11k.corrida.track.Countries;
import com.g11k.corrida.track.TrackSpec;

/** The world map: one cell per country in tour order with its stars, locked ones dimmed, the next one marked, and JOGAR. */
final class MapRenderer {
    private final Kit k;
    private final Ui ui;
    private final StarIcons stars;

    MapRenderer(Kit k, Ui ui, Sprites s) {
        this.k = k;
        this.ui = ui;
        this.stars = new StarIcons(k, s.star);
    }

    void draw(Canvas c, Game g) {
        int w = g.viewW, top = g.safeTop;
        Progress p = g.progress();
        k.rect(c, 0, 0, w, g.viewH, 0xB0101828);
        ui.chip(c, Layout.backChip(top), "VOLTAR", 0xFF607D8B);
        k.text(c, "MUNDO", w / 2f + 20, top + 8, 2, 0xFFFFD23A);
        int suggested = p.suggestedIndex();
        for (int i = 0; i < Countries.ALL.size(); i++) cell(c, g, p, i, i == g.selectedIndex(), i == suggested);
        ui.button(c, Layout.mapPlay(w, g.viewH), "JOGAR", (float) Math.abs(Math.sin(g.time * 4)) * 2);
        k.text(c, "ESTRELAS " + p.totalStars() + "  MOEDAS " + p.wallet.coins(), w / 2f, g.viewH - 8 - 0, 1, Kit.WHITE);
    }

    private void cell(Canvas c, Game g, Progress p, int i, boolean selected, boolean next) {
        float[] r = Layout.mapCell(i, g.viewW, g.safeTop);
        TrackSpec spec = Countries.ALL.get(i);
        boolean open = p.unlocked(i);
        int edge = selected ? 0xFFFFD23A : next && open ? 0xFF7CF08A : Kit.OUTLINE;
        k.roundRect(c, r[0] - 1, r[1] - 1, r[2] + 2, r[3] + 2, 6, edge);
        k.roundRect(c, r[0], r[1], r[2], r[3], 5, open ? 0xFF2E7BD5 : 0xFF455A64);
        k.text(c, String.valueOf(i + 1), r[0] + 8, r[1] + 3, 1, open ? Kit.WHITE : 0xFF90A4AE);
        if (!open) {
            k.text(c, "?", r[0] + r[2] / 2, r[1] + 15, 2, 0xFF90A4AE);
            return;
        }
        String name = spec.name.pt;
        int sp = name.indexOf(' ');
        if (sp > 0) name = name.substring(0, sp);
        k.text(c, name, r[0] + r[2] / 2, r[1] + 14, PixelFont.width(name, 1) <= r[2] - 4 ? 1 : 1, Kit.WHITE);
        stars.row(c, p.stars(spec.id), r[0] + (r[2] - 3 * 9 - 2 * 2) / 2f, r[1] + r[3] - 13, 9, 2);
    }
}
