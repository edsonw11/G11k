package com.g11k.corrida.edu;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * One question, before it is laid out on the lanes: a prompt (and maybe a picture), the written options, the right one and
 * what the voice says afterwards. The key identifies it for the review queue.
 */
public final class Question {
    public final String key;
    public final Domain domain;
    public final String prompt;
    /** Picture name or null, and how many copies (counting). */
    public final String icon;
    public final int iconCount;
    private final String[] options;
    public final int correct;
    public final String sayLang, sayText;

    public Question(String key, Domain domain, String prompt, String icon, int iconCount, String[] options, int correct,
                    String sayLang, String sayText) {
        if (options.length < 2 || options.length > 3) throw new IllegalArgumentException("2 or 3 options");
        if (correct < 0 || correct >= options.length) throw new IllegalArgumentException("the right option must exist");
        this.key = key;
        this.domain = domain;
        this.prompt = prompt;
        this.icon = icon;
        this.iconCount = iconCount;
        this.options = options.clone();
        this.correct = correct;
        this.sayLang = sayLang;
        this.sayText = sayText;
    }

    public int optionCount() {
        return options.length;
    }

    public String option(int i) {
        return options[i];
    }

    public String rightAnswer() {
        return options[correct];
    }

    /** The same question with at most n options: the right one stays, wrong ones are dropped at random. */
    public Question withOptions(int n, Random rnd) {
        if (options.length <= n) return this;
        List<Integer> wrong = new ArrayList<>();
        for (int i = 0; i < options.length; i++) if (i != correct) wrong.add(i);
        while (wrong.size() > n - 1) wrong.remove(rnd.nextInt(wrong.size()));
        String[] kept = new String[n];
        int k = 0, right = 0;
        for (int i = 0; i < options.length; i++) {
            if (i != correct && !wrong.contains(i)) continue;
            if (i == correct) right = k;
            kept[k++] = options[i];
        }
        return new Question(key, domain, prompt, icon, iconCount, kept, right, sayLang, sayText);
    }
}
