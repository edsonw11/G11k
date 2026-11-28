package com.g11k.corrida.edu;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** The vocabulary by theme, parsed once from WordLists. */
public final class WordBank {
    private static final Map<Theme, List<Word>> BY_THEME = new EnumMap<>(Theme.class);
    private static final List<Word> ALL = new ArrayList<>();

    static {
        for (Theme t : Theme.values()) {
            List<Word> list = new ArrayList<>();
            for (String row : WordLists.rows(t)) list.add(parse(t, row));
            BY_THEME.put(t, Collections.unmodifiableList(list));
            ALL.addAll(list);
        }
    }

    private WordBank() {
    }

    private static Word parse(Theme t, String row) {
        String[] f = row.split("\\|");
        String pic = f.length > 3 ? f[3] : null;
        boolean digit = pic != null && pic.startsWith("#");
        return new Word(t, f[0], f[1], f[2], digit ? null : pic, digit ? pic.substring(1) : null);
    }

    public static List<Word> words(Theme t) {
        return BY_THEME.get(t);
    }

    public static List<Word> all() {
        return Collections.unmodifiableList(ALL);
    }
}
