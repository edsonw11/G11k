package com.g11k.corrida.edu;

import com.g11k.corrida.race.gate.Gate;
import com.g11k.corrida.race.gate.GateSource;
import java.util.Random;

/** Puts the options of a question on the lanes: 2 options use the outer lanes, 3 use all of them; the order is shuffled. */
final class LaneLayout {
    private LaneLayout() {
    }

    /** Lanes with an answer for this many options. */
    static int[] lanesFor(int options) {
        return options == 2 ? new int[]{0, 2} : new int[]{0, 1, 2};
    }

    static Gate gate(float at, Question q, int answerLanes, Random rnd, GateSource source) {
        Question fit = q.withOptions(Math.max(2, Math.min(3, answerLanes)), rnd);
        int[] lanes = lanesFor(fit.optionCount());
        int[] slot = new int[lanes.length];
        for (int i = 0; i < slot.length; i++) slot[i] = i;
        for (int i = slot.length - 1; i > 0; i--) {
            int j = rnd.nextInt(i + 1);
            int t = slot[i];
            slot[i] = slot[j];
            slot[j] = t;
        }
        String[] answers = new String[3];
        int right = -1;
        for (int opt = 0; opt < slot.length; opt++) {
            answers[lanes[slot[opt]]] = fit.option(opt);
            if (opt == fit.correct) right = lanes[slot[opt]];
        }
        return new Gate(at, fit.prompt, answers, right, fit.sayLang, fit.sayText, fit.icon, fit.iconCount, source);
    }
}
