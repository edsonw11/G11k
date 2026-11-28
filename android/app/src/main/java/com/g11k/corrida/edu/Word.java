package com.g11k.corrida.edu;

/**
 * One vocabulary entry: the word in Portuguese, English and Spanish, and optionally a picture name (art in
 * tools/edu_art.py) or, for numbers, the digit that a kid sees instead of a picture.
 */
public final class Word {
    public final Theme theme;
    public final String pt, en, es;
    /** Picture name or null. */
    public final String icon;
    /** The digit to show kids for a number word, or null. */
    public final String digit;

    Word(Theme theme, String pt, String en, String es, String icon, String digit) {
        this.theme = theme;
        this.pt = pt;
        this.en = en;
        this.es = es;
        this.icon = icon;
        this.digit = digit;
    }

    /** lang is "en" or "es"; anything else is Portuguese. */
    public String text(String lang) {
        return "en".equals(lang) ? en : "es".equals(lang) ? es : pt;
    }

    /** CRIANÇA reads no words: it needs a picture or a digit on the sign. */
    public boolean kidFriendly() {
        return icon != null || digit != null;
    }
}
