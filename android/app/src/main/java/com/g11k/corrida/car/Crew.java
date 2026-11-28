package com.g11k.corrida.car;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Who rides in the car, driver first. Both are always visible in the cabin. */
public final class Crew {
    /** Dad drives, his son sits beside him. */
    public static final Crew DAD_AND_SON = new Crew(Driver.DAD, Driver.SON);

    /** The crew of a garage choice: PAI, FILHO or JUNTOS. */
    public static Crew of(WhoDrives who) {
        return who.crew();
    }

    public final List<Driver> riders;

    public Crew(Driver... riders) {
        if (riders.length == 0) throw new IllegalArgumentException("someone must drive");
        this.riders = Collections.unmodifiableList(Arrays.asList(riders.clone()));
    }

    public Driver driver() {
        return riders.get(0);
    }

    /** Can every rider sit in this car? */
    public boolean fits(CarSpec car) {
        return riders.size() <= car.seatCount();
    }
}
