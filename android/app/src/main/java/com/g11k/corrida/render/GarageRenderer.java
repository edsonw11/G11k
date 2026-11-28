package com.g11k.corrida.render;

import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.LightingColorFilter;
import android.graphics.Paint;
import com.g11k.corrida.game.Game;
import com.g11k.corrida.game.Layout;
import com.g11k.corrida.progress.CarColors;
import com.g11k.corrida.progress.CarUnlocks;
import com.g11k.corrida.progress.Garage;
import com.g11k.corrida.progress.Progress;
import java.util.HashMap;
import java.util.Map;

/** The garage: the selected car big, the six cars (locked ones show the stars they need) and the paint colors (coins). */
final class GarageRenderer {
    private final Kit k;
    private final Ui ui;
    private final Sprites sprites;
    private final Bitmap coin;
    private final Map<String, Bitmap> rears = new HashMap<>();
    private final Paint[] tint = new Paint[CarColors.COUNT];

    GarageRenderer(Kit k, Ui ui, Sprites s) {
        this.k = k;
        this.ui = ui;
        this.sprites = s;
        this.coin = s.coin;
        for (int i = 1; i < CarColors.COUNT; i++) {
            tint[i] = new Paint();
            tint[i].setFilterBitmap(false);
            tint[i].setColorFilter(new LightingColorFilter(CarColors.argb(i), 0));
        }
        tint[0] = k.bmp;
    }

    private Bitmap rear(Game g, String id) {
        Bitmap b = rears.get(id);
        if (b == null) {
            b = sprites.rear(g.carSpec(id));
            rears.put(id, b);
        }
        return b;
    }

    void draw(Canvas c, Game g) {
        int w = g.viewW, top = g.safeTop;
        Progress p = g.progress();
        Garage garage = p.garage;
        k.rect(c, 0, 0, w, g.viewH, 0xC0101828);
        ui.chip(c, Layout.backChip(top), "VOLTAR", 0xFF607D8B);
        k.text(c, "GARAGEM", w / 2f + 20, top + 8, 2, 0xFFFFD23A);
        String id = p.selectedCar();
        float[] pr = Layout.garagePreview(w, top);
        k.roundRect(c, pr[0] - 1, pr[1] - 1, pr[2] + 2, pr[3] + 2, 7, Kit.OUTLINE);
        k.roundRect(c, pr[0], pr[1], pr[2], pr[3], 6, 0xFF37474F);
        drawCar(c, g, id, garage.color(id), pr, 1f);
        k.text(c, CarUnlocks.label(id), w / 2f, pr[1] + pr[3] + 4, 1, Kit.WHITE);
        for (int i = 0; i < CarUnlocks.IDS.size(); i++) carCell(c, g, p, CarUnlocks.IDS.get(i), Layout.garageCar(i, w, top));
        k.text(c, "TINTAS", w / 2f, top + 176, 1, Kit.WHITE);
        for (int i = 0; i < CarColors.COUNT; i++) colorCell(c, garage, id, i, Layout.garageColor(i, w, top));
        k.text(c, "ESTRELAS " + p.totalStars(), w / 2f - 40, g.viewH - 22, 1, Kit.WHITE);
        k.text(c, String.valueOf(p.wallet.coins()), w / 2f + 38, g.viewH - 22, 1, 0xFFFFD23A);
        k.sprite(c, coin, w / 2f + 44 + PixelFont.width(String.valueOf(p.wallet.coins()), 1) / 2f, g.viewH - 24);
    }

    private void drawCar(Canvas c, Game g, String id, int color, float[] box, float scale) {
        Bitmap b = rear(g, id);
        float s = Math.min((box[2] - 8) / b.getWidth(), (box[3] - 8) / b.getHeight()) * scale;
        float bw = b.getWidth() * s, bh = b.getHeight() * s;
        float x = box[0] + (box[2] - bw) / 2, y = box[1] + (box[3] - bh) / 2;
        k.sprite(c, b, x, y, x + bw, y + bh, tint[Math.max(0, Math.min(CarColors.COUNT - 1, color))]);
    }

    private void carCell(Canvas c, Game g, Progress p, String id, float[] r) {
        boolean open = CarUnlocks.unlocked(id, p.totalStars());
        boolean chosen = id.equals(p.selectedCar());
        k.roundRect(c, r[0] - 1, r[1] - 1, r[2] + 2, r[3] + 2, 6, chosen ? 0xFFFFD23A : Kit.OUTLINE);
        k.roundRect(c, r[0], r[1], r[2], r[3], 5, open ? 0xFF2E7BD5 : 0xFF455A64);
        if (open) {
            drawCar(c, g, id, p.garage.color(id), new float[]{r[0], r[1] - 2, r[2], r[3] - 8}, 1f);
            k.text(c, CarUnlocks.label(id), r[0] + r[2] / 2, r[1] + r[3] - 9, 1, Kit.WHITE);
        } else {
            k.text(c, "?", r[0] + r[2] / 2, r[1] + 5, 2, 0xFF90A4AE);
            k.text(c, CarUnlocks.starsNeeded(id) + " ESTR.", r[0] + r[2] / 2, r[1] + r[3] - 11, 1, 0xFFFFD23A);
        }
    }

    private void colorCell(Canvas c, Garage garage, String carId, int i, float[] r) {
        boolean owned = garage.owns(carId, i), chosen = garage.color(carId) == i;
        k.roundRect(c, r[0] - 1, r[1] - 1, r[2] + 2, r[3] + 2, 5, chosen ? 0xFFFFFFFF : Kit.OUTLINE);
        k.roundRect(c, r[0], r[1], r[2], r[3], 4, CarColors.argb(i));
        if (!owned) k.text(c, String.valueOf(CarColors.price(i)), r[0] + r[2] / 2, r[1] + r[3] - 9, 1, Kit.WHITE);
    }
}
