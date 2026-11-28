package com.g11k.corrida.progress;

import com.g11k.corrida.car.CarSpec;

/** Looks a car up by its id ("picape", "fusca", "jipe", "buggy", "van", "super_picape"). The car package supplies the real one. */
public interface CarCatalog {
    /** The spec for this id, or null when unknown (the caller falls back to the default pickup). */
    CarSpec byId(String id);

    /** A catalog that answers the same spec for every id (tests and the bootstrap). */
    static CarCatalog fixed(CarSpec spec) {
        return id -> spec;
    }

    /** Only the default pickup. */
    CarCatalog PICKUP_ONLY = fixed(CarSpec.PICKUP);
}
