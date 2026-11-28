package com.g11k.corrida.edu;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Wrong numbers that look plausible: close to the right one (off by a little, by ten, or the given near misses). */
final class Distractors {
    private static final int[] OFFSETS = {-1, 1, -2, 2, -3, 3, -10, 10, -5, 5};

    private Distractors() {
    }

    /** Builds options for a right number: [correct, wrong...] as text, all different, within [min, max]; then shuffled by the caller. */
    static List<Integer> numbers(int correct, int wrongCount, int min, int max, Random rnd, int... nearMisses) {
        List<Integer> pool = new ArrayList<>();
        for (int m : nearMisses) add(pool, m, correct, min, max);
        List<Integer> offsets = new ArrayList<>();
        for (int o : OFFSETS) offsets.add(o);
        Collections.shuffle(offsets.subList(0, 6), rnd);
        for (int o : offsets) add(pool, correct + o, correct, min, max);
        for (int v = min; v <= max && pool.size() < wrongCount * 3; v++) add(pool, v, correct, min, max);
        List<Integer> wrong = new ArrayList<>(pool.subList(0, Math.min(pool.size(), Math.max(wrongCount, 0) + nearMisses.length)));
        Collections.shuffle(wrong, rnd);
        List<Integer> out = new ArrayList<>();
        out.add(correct);
        for (int i = 0; i < wrongCount && i < wrong.size(); i++) out.add(wrong.get(i));
        return out;
    }

    private static void add(List<Integer> pool, int v, int correct, int min, int max) {
        if (v < min || v > max || v == correct || pool.contains(v)) return;
        pool.add(v);
    }
}
