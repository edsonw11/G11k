package com.g11k.corrida.car;

/** The garage choice of who drives. Both are always visible in the cabin; the driver sits on the left. */
public enum WhoDrives {
    PAI("PAI"),
    FILHO("FILHO"),
    /** Dad steers and the son reads the questions aloud: a story touch, no extra control. */
    JUNTOS("JUNTOS");

    public final String labelPt;

    WhoDrives(String labelPt) {
        this.labelPt = labelPt;
    }

    /** Who sits on the left (the driver seat) and who beside. */
    public Crew crew() {
        return this == FILHO ? new Crew(Driver.SON, Driver.DAD) : Crew.DAD_AND_SON;
    }

    /** The son reads the question aloud (only when they drive together). */
    public boolean sonReadsAloud() {
        return this == JUNTOS;
    }

    /** The next choice in the garage button. */
    public WhoDrives next() {
        return values()[(ordinal() + 1) % values().length];
    }

    public static WhoDrives byName(String name) {
        for (WhoDrives w : values()) if (w.name().equals(name)) return w;
        return PAI;
    }
}
