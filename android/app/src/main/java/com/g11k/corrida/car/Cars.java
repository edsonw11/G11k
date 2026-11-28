package com.g11k.corrida.car;

/**
 * The garage catalog. Every car stays within 10 percent of the pickup in every stat and trades one thing for another
 * (top speed against acceleration, grip against steering): cosmetic first, never pay to win.
 * Window boxes and seats match the glass of tools/car_art.py.
 */
public final class Cars {
    private static final float[] SEATS_22 = {15.5f, 26.5f};

    public static final CarSpec PICAPE = CarSpec.PICKUP;
    /** Round little car: nimble and grippy, a bit slow at the top. */
    public static final CarSpec FUSCA = new CarSpec("fusca", "car_fusca_rear", 4900f, 7400f, 2850f, 9200f, 4.8f, 1.06f, 1.2f,
            10, 32, 5, 13, SEATS_22);
    /** Boxy off roader: sure footed on snow and rain, slower on the straight. */
    public static final CarSpec JIPE = new CarSpec("jipe", "car_jipe_rear", 4850f, 7300f, 2600f, 9000f, 4.4f, 1.09f, 1.15f,
            8, 36, 5, 13, new float[]{14.5f, 29.5f});
    /** Light and quick off the line, loose on slippery roads. */
    public static final CarSpec BUGGY = new CarSpec("buggy", "car_buggy_rear", 5200f, 7600f, 2800f, 8800f, 4.8f, 0.92f, 1.2f,
            11, 31, 5, 13, new float[]{15f, 27f});
    /** Heavy: a high top speed but a slow start and wide turns. */
    public static final CarSpec VAN = new CarSpec("van", "car_van_rear", 5450f, 7800f, 2400f, 8500f, 4.15f, 1f, 1.1f,
            7, 39, 4, 12, new float[]{14f, 32f});
    /** Original futuristic pickup: balanced, only a hair better than the pickup. */
    public static final CarSpec SUPER_PICAPE = new CarSpec("super_picape", "car_super_picape_rear", 5350f, 7750f, 2700f, 9200f,
            4.65f, 1.04f, 1.05f, 10, 38, 3, 11, new float[]{16f, 32f});

    private static final CarSpec[] ALL = {PICAPE, FUSCA, JIPE, BUGGY, VAN, SUPER_PICAPE};

    private Cars() {
    }

    /** Every car id in garage order, the default first. */
    public static String[] ids() {
        String[] ids = new String[ALL.length];
        for (int i = 0; i < ALL.length; i++) ids[i] = ALL[i].id;
        return ids;
    }

    /** The car with this id; the pickup for null, an unknown id or the old id "pickup" (saved games never break). */
    public static CarSpec byId(String id) {
        for (CarSpec c : ALL) if (c.id.equals(id)) return c;
        return PICAPE;
    }
}
