package com.g11k.corrida.race.gate;

/**
 * A question gate: a sign over the road at a fraction of the race, and answers painted on the lanes. The player answers
 * by steering into a lane. answers[lane] is null for a lane without an answer. A gate may carry a picture (icon name and
 * how many copies) that the renderer draws on the sign; the prompt stays as the text fallback.
 */
public final class Gate {
    public final float at;
    public final String prompt;
    private final String[] answers;
    public final int correctLane;
    /** What the voice says after the gate (the right answer), in its language ("en", "es" or "pt"). */
    public final String sayLang, sayText;
    /** Picture on the sign (a name such as "dog"), or null; iconCount copies of it (counting questions). */
    public final String icon;
    public final int iconCount;
    private final GateSource source;

    public Gate(float at, String prompt, String[] answers, int correctLane, String sayLang, String sayText) {
        this(at, prompt, answers, correctLane, sayLang, sayText, null, 1, null);
    }

    public Gate(float at, String prompt, String[] answers, int correctLane, String sayLang, String sayText,
                String icon, int iconCount, GateSource source) {
        if (at <= 0.05f || at >= 0.95f) throw new IllegalArgumentException("a gate stands between 5% and 95%: " + at);
        if (answers.length != 3) throw new IllegalArgumentException("one answer slot per lane (3)");
        if (correctLane < 0 || correctLane > 2 || answers[correctLane] == null) throw new IllegalArgumentException("the right lane needs an answer");
        if (iconCount < 1 || iconCount > 10) throw new IllegalArgumentException("1 to 10 pictures");
        this.at = at;
        this.prompt = prompt;
        this.answers = answers.clone();
        this.correctLane = correctLane;
        this.sayLang = sayLang;
        this.sayText = sayText;
        this.icon = icon;
        this.iconCount = iconCount;
        this.source = source;
    }

    public String answer(int lane) {
        return answers[lane];
    }

    /** A fresh gate from the source (same place), or this one when it has no source. */
    Gate refreshed() {
        if (source == null) return this;
        Gate g = source.rebuild(this);
        return g == null ? this : g;
    }

    void answered(boolean right) {
        if (source != null) source.answered(this, right);
    }
}
