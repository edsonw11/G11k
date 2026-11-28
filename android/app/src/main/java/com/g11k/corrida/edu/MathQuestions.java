package com.g11k.corrida.edu;

import com.g11k.corrida.player.Profile;
import java.util.List;
import java.util.Random;

/**
 * Math questions by profile and level (0 to 3). CRIANÇA: count 1 to 10 pictures and sums up to 10. JOVEM: + and - up to 100,
 * then easy times tables. ADULTO: times, exact division, two step sums. The sign shows the sum with ":" for division and
 * "x" for times (the pixel font has no other signs). The voice says the result in Portuguese.
 */
final class MathQuestions {
    private static final String[] COUNT_ICONS = {"star", "apple", "ball", "flower", "car"};

    private MathQuestions() {
    }

    static Question make(Profile profile, int level, Random rnd) {
        int l = Math.max(Difficulty.MIN, Math.min(Difficulty.MAX, level));
        switch (profile) {
            case CRIANCA: return kid(l, rnd);
            case JOVEM: return young(l, rnd);
            default: return adult(l, rnd);
        }
    }

    // ---- CRIANÇA

    private static Question kid(int level, Random rnd) {
        boolean count = level == 0 || level == 1 || (level == 2 && rnd.nextBoolean()) || (level == 3 && rnd.nextInt(3) == 0);
        if (count) return count(level == 0 ? 5 : 10, rnd);
        int max = level == 2 ? 6 : 10;
        int total = 2 + rnd.nextInt(max - 1);
        int a = 1 + rnd.nextInt(total - 1);
        return sum(a, total - a, 1, 10, rnd);
    }

    private static Question count(int max, Random rnd) {
        int n = 1 + rnd.nextInt(max);
        String icon = COUNT_ICONS[rnd.nextInt(COUNT_ICONS.length)];
        List<Integer> nums = Distractors.numbers(n, 2, 1, 10, rnd);
        return build("m:count:" + icon + ":" + n, "QUANTOS?", icon, n, nums, n);
    }

    private static Question sum(int a, int b, int min, int max, Random rnd) {
        int r = a + b;
        return build("m:" + a + "+" + b, a + " + " + b, null, 1, Distractors.numbers(r, 2, min, max, rnd), r);
    }

    // ---- JOVEM

    private static Question young(int level, Random rnd) {
        if (level == 3 && rnd.nextInt(3) > 0) return times(new int[]{2, 3, 4, 5, 10}, 10, rnd);
        int cap = level == 0 ? 20 : level == 1 ? 50 : 100;
        return rnd.nextBoolean() ? add(cap, rnd) : subtract(cap, rnd);
    }

    private static Question add(int cap, Random rnd) {
        int total = 5 + rnd.nextInt(cap - 4);
        int a = 1 + rnd.nextInt(total - 1);
        int b = total - a;
        return build("m:" + a + "+" + b, a + " + " + b, null, 1, Distractors.numbers(total, 2, 0, 200, rnd, a + b + 10, a + b - 10), total);
    }

    private static Question subtract(int cap, Random rnd) {
        int a = 5 + rnd.nextInt(cap - 4);
        int b = 1 + rnd.nextInt(a - 1);
        int r = a - b;
        return build("m:" + a + "-" + b, a + " - " + b, null, 1, Distractors.numbers(r, 2, 0, 200, rnd, a + b > 200 ? r + 1 : a + b), r);
    }

    // ---- ADULTO

    private static Question adult(int level, Random rnd) {
        switch (level) {
            case 0: return times(new int[]{2, 3, 4, 5, 6, 7, 8, 9}, 9, rnd);
            case 1: return rnd.nextBoolean() ? times(new int[]{6, 7, 8, 9, 11, 12}, 12, rnd) : divide(rnd);
            case 2: return twoStep(rnd, false);
            default: return rnd.nextBoolean() ? twoStep(rnd, true) : divide(rnd);
        }
    }

    private static Question times(int[] tables, int maxOther, Random rnd) {
        int a = tables[rnd.nextInt(tables.length)];
        int b = 2 + rnd.nextInt(maxOther - 1);
        int r = a * b;
        return build("m:" + a + "x" + b, a + " x " + b, null, 1, Distractors.numbers(r, 2, 0, 400, rnd, a * (b + 1), a * (b - 1)), r);
    }

    private static Question divide(Random rnd) {
        int d = 2 + rnd.nextInt(11);
        int q = 2 + rnd.nextInt(11);
        return build("m:" + d * q + ":" + d, d * q + " : " + d, null, 1, Distractors.numbers(q, 2, 0, 200, rnd, q + 1, q - 1), q);
    }

    /** a + b - c, or a x b + c / a x b - c when withTimes. */
    private static Question twoStep(Random rnd, boolean withTimes) {
        String prompt;
        int r;
        if (withTimes) {
            int a = 3 + rnd.nextInt(7), b = 3 + rnd.nextInt(7), c = 2 + rnd.nextInt(Math.min(30, a * b - 2));
            boolean plus = rnd.nextBoolean();
            r = plus ? a * b + c : a * b - c;
            prompt = a + " x " + b + (plus ? " + " : " - ") + c;
        } else {
            int a = 10 + rnd.nextInt(60), b = 10 + rnd.nextInt(60), c = 5 + rnd.nextInt(a + b - 5);
            r = a + b - c;
            prompt = a + " + " + b + " - " + c;
        }
        return build("m:" + prompt.replace(" ", ""), prompt, null, 1, Distractors.numbers(r, 2, 0, 400, rnd, r + 10, r - 10), r);
    }

    // ---- shared

    private static Question build(String key, String prompt, String icon, int iconCount, List<Integer> nums, int result) {
        String[] options = new String[nums.size()];
        for (int i = 0; i < options.length; i++) options[i] = String.valueOf(nums.get(i));
        return new Question(key, Domain.MATH, prompt, icon, iconCount, options, 0, "pt", "o resultado é " + PortugueseNumbers.say(result));
    }
}
