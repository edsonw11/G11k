package com.g11k.corrida.race;

/** A slower car on the road. color picks one of the traffic sprites. A rival has a name and drives its own schedule. */
public final class TrafficCar {
    public float z, offset, speed;
    public int color;
    /** The rival's name (letters only), or null for ordinary traffic. */
    public String name;
    /** Seconds left of the blink on the car that just hit the player (0 when not blinking). */
    public float flash;
    boolean hit, passed, gone;

    public boolean rival() {
        return name != null;
    }
}
