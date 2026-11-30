package com.g11k.corrida.game;

/**
 * Where the buttons are on the portrait screen (180 wide, 320 to 400 tall), {x, y, w, h} in screen units. The renderers
 * draw them here and Game hit tests them here. top is the cutout inset (status bar notch) in screen units.
 */
public final class Layout {
    public static final int VIEW_W = 180, MIN_H = 320, MAX_H = 400;
    /** The light bulb button: center y, radius, tap reach. */
    public static final float BULB_Y = 70f, BULB_R = 20f, BULB_HIT = 30f;

    private Layout() {
    }

    /** The virtual height for a phone screen of this aspect (portrait). */
    public static int viewHeight(int screenW, int screenH) {
        if (screenW <= 0 || screenH <= 0) return 360;
        return Math.max(MIN_H, Math.min(MAX_H, Math.round(VIEW_W * (float) screenH / screenW)));
    }

    public static float[] hdChip(int top) {
        return new float[]{4, top + 4, 56, 18};
    }

    public static float[] profileChip(int viewW, int top) {
        return new float[]{viewW - 4 - 66, top + 4, 66, 18};
    }

    public static float[] playButton(int viewW, int viewH) {
        return new float[]{viewW / 2f - 60, viewH * 0.5f, 120, 34};
    }

    /** DE NOVO on the result panel (left). */
    public static float[] againButton(int viewW, int viewH) {
        return new float[]{4, viewH - 46, 86, 34};
    }

    /** PRÓXIMO PAÍS on the result panel (right). */
    public static float[] nextButton(int viewW, int viewH) {
        return new float[]{92, viewH - 46, 84, 34};
    }

    /** The sound chip on the title, between the 16/32 BITS and the profile chips. */
    public static float[] muteChip(int viewW, int top) {
        return new float[]{viewW / 2f - 28, top + 4, 44, 18};
    }

    /** GARAGEM on the title, under JOGAR and the record. */
    public static float[] garageButton(int viewW, int viewH) {
        float[] p = playButton(viewW, viewH);
        return new float[]{viewW / 2f - 50, p[1] + p[3] + 24, 100, 22};
    }

    /** The back chip of the map and the garage (the system back key does the same). */
    public static float[] backChip(int top) {
        return new float[]{4, top + 4, 50, 18};
    }

    public static final int MAP_COLS = 3;
    public static final float MAP_W = 54, MAP_H = 40, MAP_GAP = 4;

    /** The cell of country i on the world map (3 columns). */
    public static float[] mapCell(int i, int viewW, int top) {
        float x0 = (viewW - (MAP_COLS * MAP_W + (MAP_COLS - 1) * MAP_GAP)) / 2f;
        return new float[]{x0 + (i % MAP_COLS) * (MAP_W + MAP_GAP), top + 28 + (i / MAP_COLS) * (MAP_H + MAP_GAP), MAP_W, MAP_H};
    }

    /** JOGAR on the world map. */
    public static float[] mapPlay(int viewW, int viewH) {
        return new float[]{viewW / 2f - 60, viewH - 46, 120, 34};
    }

    /** The big car on the garage screen. */
    public static float[] garagePreview(int viewW, int top) {
        return new float[]{viewW / 2f - 40, top + 26, 80, 60};
    }

    /** The cell of car i in the garage (3 columns, 2 rows). */
    public static float[] garageCar(int i, int viewW, int top) {
        float x0 = (viewW - (3 * 54 + 2 * 4)) / 2f;
        return new float[]{x0 + (i % 3) * 58, top + 94 + (i / 3) * 38, 54, 34};
    }

    /** The swatch of paint color i in the garage. */
    public static float[] garageColor(int i, int viewW, int top) {
        float x0 = (viewW - (6 * 24 + 5 * 4)) / 2f;
        return new float[]{x0 + i * 28, top + 186, 24, 26};
    }

    /** The house chip during the race (18x18, under the HUD row, left of the speed texts). */
    public static float[] exitChip(int top) {
        return new float[]{4, top + 50, 18, 18};
    }

    /** The touch area of the house chip: a little bigger than what is drawn. */
    public static float[] exitChipHit(int top) {
        return new float[]{1, top + 47, 24, 24};
    }

    /** SAIR in the leave question (left). */
    public static float[] exitLeave(int viewW, int viewH) {
        return new float[]{10, viewH * 0.5f - 10, 74, 56};
    }

    /** CONTINUAR in the leave question (right). */
    public static float[] exitStay(int viewW, int viewH) {
        return new float[]{viewW - 84, viewH * 0.5f - 10, 74, 56};
    }

    /** Dev build only: a tap here during the race jumps close to the finish. */
    public static float[] devSkip(int viewW, int top) {
        return new float[]{viewW - 30, top, 30, 30};
    }

    /** Dev build only: the DEV chip on the title (bottom left, clear of JOGAR and GARAGEM). */
    public static float[] devChip(int viewH) {
        return new float[]{4, viewH - 36, 36, 20};
    }

    public static final float DEV_ROW_H = 22, DEV_ROW_GAP = 3, DEV_ROWS_TOP = 30;
    /** Pages with more rows than this use two columns. */
    public static final int DEV_ONE_COLUMN_MAX = 8;

    /** Dev menu row i of count: one column up to 8 rows, two columns above. */
    public static float[] devRow(int i, int count, int viewW, int top) {
        int cols = count > DEV_ONE_COLUMN_MAX ? 2 : 1;
        int rows = (count + cols - 1) / cols;
        float w = (viewW - 8 - (cols - 1) * 4) / cols;
        return new float[]{4 + (i / rows) * (w + 4), top + DEV_ROWS_TOP + (i % rows) * (DEV_ROW_H + DEV_ROW_GAP), w, DEV_ROW_H};
    }

    /** VOLTAR at the bottom of the dev menu. */
    public static float[] devBack(int viewW, int viewH) {
        return new float[]{4, viewH - 30, viewW - 8, 24};
    }

    /** Width of a text in the 5x7 pixel font at this scale: 6 pixels per letter, minus the last gap. */
    public static int pixelTextWidth(String text, int scale) {
        return text.length() * 6 * scale - scale;
    }

    public static boolean inside(float[] r, float x, float y) {
        return x >= r[0] && x <= r[0] + r[2] && y >= r[1] && y <= r[1] + r[3];
    }

    public static boolean onBulb(float x, float y, int viewW, int top) {
        return Math.abs(x - viewW / 2f) <= BULB_HIT && Math.abs(y - (top + BULB_Y)) <= BULB_HIT;
    }
}
