package com.g11k.corrida.game;

/**
 * The "leave the race?" question. HIDDEN while driving, ASKING while the two big buttons show, then GRACE for one second
 * after CONTINUAR so the player can put the finger back on the screen. The race is frozen in ASKING and GRACE and runs
 * the moment the grace ends. Pure state: Game does the leaving.
 */
public final class ExitConfirm {
    /** Seconds the race waits after CONTINUAR. */
    public static final float GRACE_SECONDS = 1f;

    /** What a tap on the question means. */
    public enum Choice { NONE, LEAVE, CONTINUE }

    private enum Phase { HIDDEN, ASKING, GRACE }

    private Phase phase = Phase.HIDDEN;
    private float graceLeft;

    /** Shows the question (a tap on the house chip or the back key). */
    public void open() {
        phase = Phase.ASKING;
        graceLeft = 0;
    }

    public void close() {
        phase = Phase.HIDDEN;
        graceLeft = 0;
    }

    /** CONTINUAR: the race goes on after the grace. */
    public void continueRace() {
        if (phase != Phase.ASKING) return;
        phase = Phase.GRACE;
        graceLeft = GRACE_SECONDS;
    }

    public boolean asking() {
        return phase == Phase.ASKING;
    }

    public boolean inGrace() {
        return phase == Phase.GRACE;
    }

    /** True while the race must stand still (the question and the grace). */
    public boolean frozen() {
        return phase != Phase.HIDDEN;
    }

    public float graceLeft() {
        return graceLeft;
    }

    /** Counts the grace down; the race runs again when it reaches zero. */
    public void update(float dt) {
        if (phase != Phase.GRACE) return;
        graceLeft -= dt;
        if (graceLeft <= 0) close();
    }

    /** What a touch at (x, y) chooses while the question shows. */
    public Choice tap(float x, float y, int viewW, int viewH) {
        if (phase != Phase.ASKING) return Choice.NONE;
        if (Layout.inside(Layout.exitLeave(viewW, viewH), x, y)) return Choice.LEAVE;
        if (Layout.inside(Layout.exitStay(viewW, viewH), x, y)) return Choice.CONTINUE;
        return Choice.NONE;
    }
}
