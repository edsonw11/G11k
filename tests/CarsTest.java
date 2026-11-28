package com.g11k.corrida.car;

import com.g11k.corrida.testkit.Check;
import java.util.HashSet;
import java.util.Set;

public class CarsTest {
    private static boolean near(float v, float ref) {
        return v >= ref * 0.9f - 0.001f && v <= ref * 1.1f + 0.001f;
    }

    public static void main(String[] args) {
        Check c = new Check("CarsTest");
        String[] ids = Cars.ids();
        c.ok(ids.length == 6 && ids[0].equals("picape"), "six cars, the picape first");
        String[] want = {"picape", "fusca", "jipe", "buggy", "van", "super_picape"};
        c.ok(java.util.Arrays.equals(ids, want), "ids in garage order");
        c.ok(new HashSet<>(java.util.Arrays.asList(ids)).size() == ids.length, "ids are unique");
        c.ok(Cars.byId("picape") == CarSpec.PICKUP, "the picape is the existing pickup");
        c.ok(Cars.byId(null) == CarSpec.PICKUP && Cars.byId("nope") == CarSpec.PICKUP && Cars.byId("pickup") == CarSpec.PICKUP,
                "unknown ids fall back to the picape");
        Set<String> sprites = new HashSet<>();
        boolean fair = true, windows = true, crews = true, avg = true;
        CarSpec p = CarSpec.PICKUP;
        for (String id : ids) {
            CarSpec s = Cars.byId(id);
            c.ok(s.id.equals(id), id + " is found by its id");
            fair &= near(s.maxSpeed, p.maxSpeed) && near(s.boostSpeed, p.boostSpeed) && near(s.accel, p.accel)
                    && near(s.brake, p.brake) && near(s.steerRate, p.steerRate) && near(s.grip, p.grip);
            float mean = (s.maxSpeed / p.maxSpeed + s.accel / p.accel + s.grip / p.grip + s.steerRate / p.steerRate) / 4f;
            avg &= mean <= 1.05f;
            windows &= s.windowRight - s.windowLeft >= 20 && s.windowBottom - s.windowTop >= 7;
            for (WhoDrives w : WhoDrives.values()) {
                Crew crew = w.crew();
                crews &= crew.fits(s);
                for (int i = 0; i < crew.riders.size(); i++) {
                    float x = s.seatX(i), r = crew.riders.get(i).headRadius;
                    crews &= x - r >= s.windowLeft && x + r <= s.windowRight;
                }
            }
            for (int col = 0; col < CarSpec.COLORS; col++) {
                sprites.add(s.rearName(col));
                sprites.add(s.sideName(col));
            }
        }
        c.ok(fair, "every stat stays within 10 percent of the pickup");
        c.ok(avg, "no car is much better overall: never pay to win");
        c.ok(windows, "every window is big enough for two heads");
        c.ok(crews, "both heads fit the window of every car, whoever drives");
        c.ok(sprites.size() == 6 * 6 * 2, "72 distinct sprite names");
        CarSpec f = Cars.FUSCA;
        c.ok(f.rearName(0).equals("car_fusca_rear") && f.rearName(3).equals("car_fusca_rear_c3"), "rear sprite names");
        c.ok(f.sideName(0).equals("car_fusca_side") && f.sideName(5).equals("car_fusca_side_c5"), "side sprite names");
        c.throwsOn(() -> Cars.FUSCA.rearName(6), "color out of range");
        c.ok(Cars.FUSCA.maxSpeed < p.maxSpeed && Cars.FUSCA.accel > p.accel, "the fusca trades top speed for acceleration");
        c.ok(Cars.VAN.maxSpeed > p.maxSpeed && Cars.VAN.accel < p.accel, "the van trades acceleration for top speed");
        c.ok(Cars.JIPE.grip > 1f && Cars.BUGGY.grip < 1f, "the jipe grips on snow, the buggy slips");
        c.finish();
    }
}
