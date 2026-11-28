package com.g11k.corrida.edu;

import com.g11k.corrida.player.Profile;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Vocabulary questions: the sign shows a picture (CRIANÇA) or the Portuguese word, the lanes show the English or Spanish
 * words. The country gives the languages and themes. The level widens the word pool (easiest words first) and, from level
 * 1, takes the wrong answers from the same theme so they are harder to tell apart. The voice says the right word.
 */
final class VocabQuestions {
    private static final int[] POOL_BY_LEVEL = {8, 12, 16, 99};

    private VocabQuestions() {
    }

    static Question make(Profile profile, int level, CountryEdu edu, Random rnd) {
        int l = Math.max(Difficulty.MIN, Math.min(Difficulty.MAX, level));
        String lang = edu.langs.get(rnd.nextInt(edu.langs.size()));
        Theme theme = edu.themes.get(rnd.nextInt(edu.themes.size()));
        boolean kid = profile == Profile.CRIANCA;
        Word word = pick(theme, l, kid, rnd);
        List<String> texts = distractors(word, lang, l, rnd);
        String[] options = new String[texts.size() + 1];
        options[0] = word.text(lang);
        for (int i = 0; i < texts.size(); i++) options[i + 1] = texts.get(i);
        String prompt = kid && word.digit != null ? word.digit : word.pt;
        String icon = kid ? word.icon : null;
        return new Question("v:" + lang + ":" + theme + ":" + word.pt, Domain.VOCAB, prompt, icon, 1, options, 0, lang, word.text(lang));
    }

    private static Word pick(Theme theme, int level, boolean kid, Random rnd) {
        List<Word> pool = new ArrayList<>();
        for (Word w : WordBank.words(theme)) if (!kid || w.kidFriendly()) pool.add(w);
        int size = Math.max(4, Math.min(pool.size(), POOL_BY_LEVEL[level]));
        return pool.get(rnd.nextInt(Math.min(size, pool.size())));
    }

    private static List<String> distractors(Word word, String lang, int level, Random rnd) {
        List<Word> source = new ArrayList<>(level == 0 ? WordBank.all() : WordBank.words(word.theme));
        if (level == 0) source.removeIf(w -> w.theme == word.theme);
        Collections.shuffle(source, rnd);
        List<String> out = new ArrayList<>();
        String right = word.text(lang);
        for (Word w : source) {
            String t = w.text(lang);
            if (t.equals(right) || out.contains(t)) continue;
            out.add(t);
            if (out.size() == 2) break;
        }
        return out;
    }
}
