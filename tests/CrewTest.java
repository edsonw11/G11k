package com.g11k.corrida.car;

import com.g11k.corrida.testkit.Check;

public class CrewTest {
    public static void main(String[] args) {
        Check c = new Check("CrewTest");
        Crew crew = Crew.DAD_AND_SON;
        c.ok(crew.riders.size() == 2 && crew.driver() == Driver.DAD && crew.riders.get(1) == Driver.SON, "dad drives, his son rides along");
        c.ok(crew.fits(CarSpec.PICKUP), "both fit in the pickup");
        CarSpec p = CarSpec.PICKUP;
        boolean inWindow = true;
        for (int i = 0; i < crew.riders.size(); i++) {
            float x = p.seatX(i), r = crew.riders.get(i).headRadius;
            inWindow &= x - r >= p.windowLeft && x + r <= p.windowRight;
        }
        c.ok(inWindow, "both heads show through the rear window");
        c.ok(Driver.DAD.headRadius > Driver.SON.headRadius, "the son is smaller");
        c.ok(p.maxSpeed == 5200f && p.boostSpeed == 7600f && p.accel == 2600f, "the pickup drives like in G12k");
        c.throwsOn(() -> new CarSpec("x", "x", 100, 50, 1, 1, 1, 1, 1, 0, 1, 0, 1, new float[]{0}), "boost must be faster");
        c.throwsOn(() -> new Crew(), "someone must drive");
        c.throwsOn(() -> new CarSpec("x", "x", 100, 150, 1, 1, 1, 0, 1, 0, 1, 0, 1, new float[]{0}), "grip must be positive");
        c.ok(p.grip == 1f && p.steerRate == 4.5f, "the pickup has the reference grip and steering");
        c.finish();
    }
}
