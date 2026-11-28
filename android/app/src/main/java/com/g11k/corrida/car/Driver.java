package com.g11k.corrida.car;

/** Someone in the car, seen from behind through the rear window: hair color and head size (sprite pixels). */
public final class Driver {
    public static final Driver DAD = new Driver("PAPAI", 0xFF28201C, 3.8f, false);
    public static final Driver SON = new Driver("FILHO", 0xFF7A4A26, 3.3f, false);

    public final String namePt;
    public final int hair;
    public final float headRadius;
    /** A red bow on the hair. */
    public final boolean bow;

    public Driver(String namePt, int hair, float headRadius, boolean bow) {
        this.namePt = namePt;
        this.hair = hair;
        this.headRadius = headRadius;
        this.bow = bow;
    }
}
