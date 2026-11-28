package com.g11k.corrida.edu;

/** The adaptive level of one kind of question: 3 right answers in a row go up a level, 2 wrong ones in a row go down. */
public final class Difficulty {
    public static final int MIN = 0, MAX = 3, UP_AFTER = 3, DOWN_AFTER = 2;
    private int level, rights, wrongs;

    public Difficulty(int start) {
        level = Math.max(MIN, Math.min(MAX, start));
    }

    public int level() {
        return level;
    }

    public void record(boolean right) {
        if (right) {
            rights++;
            wrongs = 0;
            if (rights >= UP_AFTER) change(+1);
        } else {
            wrongs++;
            rights = 0;
            if (wrongs >= DOWN_AFTER) change(-1);
        }
    }

    private void change(int d) {
        level = Math.max(MIN, Math.min(MAX, level + d));
        rights = 0;
        wrongs = 0;
    }
}
