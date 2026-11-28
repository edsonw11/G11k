package com.g11k.corrida.render;

import android.graphics.Canvas;
import com.g11k.corrida.game.DevMenu;
import com.g11k.corrida.game.Game;
import com.g11k.corrida.game.Layout;
import java.util.List;

/** The dev menu over the dim world: the page title, the stars and coins, big colored rows and VOLTAR. Dev build only. */
final class DevMenuRenderer {
    private static final int[] COLORS = {0xFF607D8B, 0xFF2E7BD5, 0xFF26A69A, 0xFF7E57C2, 0xFFFF8A3D, 0xFF43A047, 0xFF5C6BC0, 0xFFC2185B};
    private static final int BACK = 0xFFE8503A;
    private final Kit k;
    private final Ui ui;

    DevMenuRenderer(Kit k, Ui ui) {
        this.k = k;
        this.ui = ui;
    }

    /** The DEV chip of the title (bottom left). */
    void chip(Canvas c, Game g) {
        ui.chip(c, Layout.devChip(g.viewH), "DEV", BACK);
    }

    void draw(Canvas c, Game g) {
        DevMenu menu = g.devMenu();
        int w = g.viewW, top = g.safeTop;
        k.rect(c, 0, 0, w, g.viewH, 0xE0101828);
        k.text(c, menu.page().labelPt, w / 2f, top + 6, 2, 0xFFFFD23A);
        k.text(c, "ESTRELAS " + g.progress().totalStars() + "  MOEDAS " + g.progress().wallet.coins(), w / 2f, top + 21, 1, Kit.WHITE);
        List<DevMenu.Item> items = menu.items();
        int color = COLORS[menu.page().ordinal()];
        int scale = 2; // one text size per page, so the rows look even
        for (int i = 0; i < items.size(); i++) {
            float[] r = Layout.devRow(i, items.size(), w, top);
            String label = items.get(i).label;
            if (r[3] < 20 || !plain(label) || PixelFont.width(label, 2) > r[2] - 8) scale = 1;
        }
        for (int i = 0; i < items.size(); i++) row(c, Layout.devRow(i, items.size(), w, top), items.get(i).label, color, scale);
        row(c, Layout.devBack(w, g.viewH), DevMenu.BACK_LABEL, BACK, 2);
    }

    /** Accent marks sit one text height above the letters: only unaccented labels get the big text. */
    private static boolean plain(String label) {
        for (int i = 0; i < label.length(); i++) if (label.charAt(i) > 127) return false;
        return true;
    }

    private void row(Canvas c, float[] r, String label, int color, int scale) {
        k.roundRect(c, r[0] - 1, r[1] - 1, r[2] + 2, r[3] + 2, 6, Kit.OUTLINE);
        k.roundRect(c, r[0], r[1], r[2], r[3], 5, color);
        k.rect(c, r[0] + 3, r[1] + r[3] - 4, r[2] - 6, 2, 0x40000000);
        k.text(c, label, r[0] + r[2] / 2, r[1] + (r[3] - 7 * scale) / 2f - 1, scale, Kit.WHITE);
    }
}
