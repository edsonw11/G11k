package com.g11k.corrida.player;

/**
 * Who is playing, chosen with one tap on the title. It sets the level of the questions (edu package, later); SÓ CORRER
 * turns the questions off. Saved by the activity by name().
 */
public enum Profile {
    CRIANCA("CRIANÇA", true, 2), JOVEM("JOVEM", true, 3), ADULTO("ADULTO", true, 3), SO_CORRER("SÓ CORRER", false, 0);

    /** The chip text (UI, Portuguese). */
    public final String labelPt;
    public final boolean questions;
    /** How many lanes carry an answer at a question gate. */
    public final int answerLanes;

    Profile(String labelPt, boolean questions, int answerLanes) {
        this.labelPt = labelPt;
        this.questions = questions;
        this.answerLanes = answerLanes;
    }

    /** The next profile when the chip is tapped. */
    public Profile next() {
        return values()[(ordinal() + 1) % values().length];
    }

    public static Profile byName(String name) {
        for (Profile p : values()) if (p.name().equals(name)) return p;
        return CRIANCA;
    }
}
