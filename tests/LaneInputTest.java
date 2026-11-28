package com.g11k.corrida.input;

import com.g11k.corrida.testkit.Check;

public class LaneInputTest {
    public static void main(String[] args) {
        Check c = new Check("LaneInputTest");
        LaneInput in = new LaneInput();
        c.ok(in.press(10, 320) == -1, "a touch on the left half moves left");
        c.ok(in.press(300, 320) == 1, "a touch on the right half moves right");
        c.ok(in.press(160, 320) == 1, "the middle counts as right");
        in.release();
        c.ok(in.update(1f) == 0 && !in.holding(), "nothing repeats after release");
        in.press(20, 320);
        int moves = 0;
        for (float t = 0; t < LaneInput.HOLD_DELAY - 0.02f; t += Check.DT) moves += Math.abs(in.update(Check.DT));
        c.ok(moves == 0, "a short tap moves one lane only");
        int dir = 0;
        for (int i = 0; i < 6; i++) dir += in.update(Check.DT);
        c.ok(dir == -1, "holding repeats the move after the hold delay");
        int more = 0;
        for (float t = 0; t < 1f; t += Check.DT) more += Math.abs(in.update(Check.DT));
        c.ok(more >= 3 && more <= 4, "then one more lane every " + LaneInput.REPEAT + " s (" + more + " in 1 s)");
        in.press(310, 320);
        c.ok(in.update(Check.DT) == 0, "a new touch restarts the hold delay");
        in.press(90, 180);
        c.ok(in.move(90 + LaneInput.DRAG_STEP - 1) == 0, "a small wiggle is not a drag");
        c.ok(in.move(90 + LaneInput.DRAG_STEP + 1) == 1, "a drag to the right moves right");
        c.ok(in.move(90 + 2 * LaneInput.DRAG_STEP + 2) == 1, "one lane per drag step");
        c.ok(in.move(90) == -1, "dragging back moves left");
        int rep = 0;
        for (float t = 0; t < 1f; t += Check.DT) rep += Math.abs(in.update(Check.DT));
        c.ok(rep == 0, "a drag stops the hold repeat");
        in.release();
        c.ok(in.move(10) == 0, "no drag without a finger");
        c.finish();
    }
}
