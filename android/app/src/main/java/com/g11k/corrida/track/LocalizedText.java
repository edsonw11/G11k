package com.g11k.corrida.track;

/** A short text in the three languages of the game: pt (UI), en and es (spoken or shown in teaching moments). */
public final class LocalizedText {
    public final String pt, en, es;

    public LocalizedText(String pt, String en, String es) {
        if (pt == null || en == null || es == null || pt.isEmpty() || en.isEmpty() || es.isEmpty()) {
            throw new IllegalArgumentException("every language needs a text");
        }
        this.pt = pt;
        this.en = en;
        this.es = es;
    }

    /** lang is "pt", "en" or "es"; anything else falls back to Portuguese. */
    public String get(String lang) {
        return "en".equals(lang) ? en : "es".equals(lang) ? es : pt;
    }
}
