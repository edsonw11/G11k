package com.g11k.corrida.input;

/**
 * One thumb controls. A touch on the left half moves one lane left, on the right half one lane right. Holding the finger
 * down keeps moving, one lane every REPEAT seconds after HOLD_DELAY. Dragging sideways moves one lane per DRAG_STEP
 * pixels in the drag direction (and stops the hold repeat). The newest touch wins; lifting it stops everything.
 */
public final class LaneInput {
    public static final float HOLD_DELAY = 0.35f, REPEAT = 0.28f;
    /** Screen units (the screen is 180 wide). */
    public static final float DRAG_STEP = 22f;

    private int held;
    private float heldTime, nextRepeat, anchorX;
    private boolean dragging;

    /** A finger went down at x (screen units). Returns the lane move: -1 left, 1 right. */
    public int press(float x, float viewW) {
        held = x < viewW / 2f ? -1 : 1;
        heldTime = 0;
        nextRepeat = HOLD_DELAY;
        anchorX = x;
        dragging = false;
        return held;
    }

    /** The finger moved to x. Returns a lane move when it went DRAG_STEP sideways, otherwise 0. */
    public int move(float x) {
        if (held == 0) return 0;
        float dx = x - anchorX;
        if (Math.abs(dx) < DRAG_STEP) return 0;
        dragging = true;
        anchorX += Math.signum(dx) * DRAG_STEP;
        return dx > 0 ? 1 : -1;
    }

    /** Every finger is up. */
    public void release() {
        held = 0;
        dragging = false;
    }

    public boolean holding() {
        return held != 0;
    }

    /** Advances the hold timer. Returns a lane move when the hold repeats, otherwise 0. */
    public int update(float dt) {
        if (held == 0 || dragging) return 0;
        heldTime += dt;
        if (heldTime < nextRepeat) return 0;
        nextRepeat += REPEAT;
        return held;
    }
}
