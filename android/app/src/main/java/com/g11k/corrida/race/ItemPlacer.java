package com.g11k.corrida.race;

import com.g11k.corrida.track.Landmark;
import com.g11k.corrida.track.Prop;
import com.g11k.corrida.track.Scenery;
import java.util.List;
import java.util.Random;

/** Puts the scenery, the landmarks, the finish arch and the coin and obstacle patterns on the road. */
final class ItemPlacer {
    /** Patterns start this far after the start line and stop this far before the finish. */
    static final int FIRST_PATTERN = 40, LAST_GAP = 40, PATTERN_STEP = 24;
    /** One item box every BOX_EVERY patterns (about 8 s apart), placed in the free gap after the pattern. */
    static final int BOX_EVERY = 12, BOX_FIRST = 5, BOX_OFFSET = 17;

    private final List<Segment> segs;
    private final Random rnd;

    ItemPlacer(List<Segment> segs, Random rnd) {
        this.segs = segs;
        this.rnd = rnd;
    }

    private Item add(int seg, ItemKind kind, float offset, Prop prop, Landmark landmark) {
        Item it = new Item(kind, offset, rnd.nextInt(2), prop, landmark);
        segs.get(seg).items.add(it);
        return it;
    }

    void item(int seg, ItemKind kind, float offset) {
        add(seg, kind, offset, null, null);
    }

    private float side(int i) {
        return (i / 5) % 2 == 0 ? -1.5f - rnd.nextFloat() * 0.4f : 1.5f + rnd.nextFloat() * 0.4f;
    }

    void scenery(Scenery scenery, int finishSeg, List<Landmark> landmarks) {
        int n = segs.size();
        for (int i = 6; i < n - 8; i += 5) {
            if (Math.abs(i - finishSeg) < 6 || nearLandmark(i, finishSeg, landmarks)) continue;
            boolean town = scenery.inTown(i);
            add(i, ItemKind.PROP, side(i), scenery.pick(i / 5, town), null);
            if (i % 10 == 0) add(i, ItemKind.PROP, -2.3f, scenery.pick(i / 10 + 1, town), null);
            if (i % 15 == 0) add(i, ItemKind.PROP, 2.3f, scenery.pick(i / 15 + 2, town), null);
        }
    }

    private static boolean nearLandmark(int i, int finishSeg, List<Landmark> landmarks) {
        for (Landmark l : landmarks) if (Math.abs(i - landmarkSeg(l, finishSeg)) < 10) return true;
        return false;
    }

    static int landmarkSeg(Landmark l, int finishSeg) {
        return Math.round(l.at * finishSeg);
    }

    void landmarks(List<Landmark> landmarks, int finishSeg) {
        for (Landmark l : landmarks) add(landmarkSeg(l, finishSeg), ItemKind.LANDMARK, l.side, null, l);
    }

    void finish(int finishSeg) {
        item(finishSeg, ItemKind.FINISH, 0);
    }

    /** Coins to catch and cones to dodge, one pattern every PATTERN_STEP segments. */
    void patterns(int startSeg, int finishSeg) {
        int n = 0;
        for (int i = startSeg + FIRST_PATTERN; i < finishSeg - LAST_GAP; i += PATTERN_STEP, n++) {
            pattern(i, (i / PATTERN_STEP) % 6);
            if (n % BOX_EVERY == BOX_FIRST && i + BOX_OFFSET < finishSeg - LAST_GAP) item(i + BOX_OFFSET, ItemKind.BOX, lane());
        }
    }

    private float lane() {
        return Road.LANES[rnd.nextInt(3)];
    }

    /** One of six patterns at segment i (the G12k city road ones, coins instead of fruit). */
    private void pattern(int i, int roll) {
        float[] lanes = Road.LANES;
        int l = rnd.nextInt(3);
        if (roll == 0 || roll == 3) {
            for (int k = 0; k < 5; k++) item(i + k * 2, ItemKind.COIN, lanes[l]);
        } else if (roll == 1) {
            item(i, ItemKind.CONE, lanes[l]);
            item(i + 4, ItemKind.COIN, lanes[(l + 1) % 3]);
            item(i + 6, ItemKind.COIN, lanes[(l + 1) % 3]);
        } else if (roll == 2) {
            item(i, ItemKind.RAMP, lanes[l]);
            for (int k = 2; k < 7; k++) item(i + k * 2, ItemKind.COIN, lanes[l]);
        } else if (roll == 4) {
            item(i, ItemKind.BOOST, lanes[l]);
            item(i + 6, ItemKind.COIN, lanes[l]);
            item(i + 9, ItemKind.CONE, lanes[(l + 2) % 3]);
        } else {
            // two cones in different lanes are never side by side: SAME_KIND_GAP segments apart, so a lane is always free
            item(i, ItemKind.CONE, lanes[l]);
            item(i + Road.SAME_KIND_GAP, ItemKind.CONE, lanes[(l + 1) % 3]);
            item(i + 3, ItemKind.COIN, lanes[(l + 2) % 3]);
            item(i + 5, ItemKind.COIN, lanes[(l + 2) % 3]);
        }
    }
}
