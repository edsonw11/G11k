package com.g11k.corrida.car;

/**
 * How a car drives and where its rear window is. Speeds are in world units per second (the speedometer shows speed / 40).
 * The window box and the seats are in pixels of the rear sprite, so the crew's heads show through the glass.
 */
public final class CarSpec {
    /** The original angular electric pickup of G12k: the default car. */
    public static final CarSpec PICKUP = new CarSpec("picape", "car_picape_rear", 5200f, 7600f, 2600f, 9000f, 4.5f, 1f, 1.1f,
            7, 38, 3, 10, new float[]{14f, 31f});

    /** Paint jobs per car: color 0 is the base sprite, 1 to 5 are the palette swaps. */
    public static final int COLORS = 6;

    public final String id;
    /** Name of the rear view sprite of color 0 (res/drawable-nodpi). */
    public final String sprite;
    public final float maxSpeed, boostSpeed, accel, brake, steerRate;
    /** Traction on snow and rain: 1 = the pickup; 2 loses half as much grip; 0.5 twice as much. */
    public final float grip;
    /** Drawn this many times the sprite size (render only). */
    public final float rearScale;
    public final int windowLeft, windowRight, windowTop, windowBottom;
    /** Center x of each seat (sprite pixels), driver first. */
    private final float[] seats;

    public CarSpec(String id, String sprite, float maxSpeed, float boostSpeed, float accel, float brake, float steerRate,
                   float grip, float rearScale, int windowLeft, int windowRight, int windowTop, int windowBottom, float[] seats) {
        if (boostSpeed < maxSpeed) throw new IllegalArgumentException("boost must be faster than the top speed");
        if (grip <= 0) throw new IllegalArgumentException("grip must be positive");
        if (seats.length == 0) throw new IllegalArgumentException("a car needs a seat for the driver");
        this.id = id;
        this.sprite = sprite;
        this.maxSpeed = maxSpeed;
        this.boostSpeed = boostSpeed;
        this.accel = accel;
        this.brake = brake;
        this.steerRate = steerRate;
        this.grip = grip;
        this.rearScale = rearScale;
        this.windowLeft = windowLeft;
        this.windowRight = windowRight;
        this.windowTop = windowTop;
        this.windowBottom = windowBottom;
        this.seats = seats.clone();
    }

    /** Rear sprite of a paint job: car_fusca_rear, car_fusca_rear_c1 ... _c5. */
    public String rearName(int color) {
        return variant(sprite, color);
    }

    /** Side sprite for the garage: car_fusca_side, car_fusca_side_c1 ... _c5. */
    public String sideName(int color) {
        return variant(sprite.replaceAll("_rear$", "_side"), color);
    }

    private static String variant(String base, int color) {
        if (color < 0 || color >= COLORS) throw new IllegalArgumentException("color out of range: " + color);
        return color == 0 ? base : base + "_c" + color;
    }

    public int seatCount() {
        return seats.length;
    }

    public float seatX(int i) {
        return seats[i];
    }
}
