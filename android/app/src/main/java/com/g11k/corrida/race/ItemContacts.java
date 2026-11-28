package com.g11k.corrida.race;

/** The car touching the things in the lanes of its segment, and cones passing close beside it (near misses). */
final class ItemContacts {
    private int lastNearSeg = -1;

    /** coinReach: Road.PICK, or more with the magnet. */
    void check(Segment s, PlayerCar car, RaceEvents ev, float coinReach) {
        for (Item it : s.items) {
            if (it.gone || !it.kind.inLane()) continue;
            float d = Math.abs(it.offset - car.x);
            if (d > (it.kind.obstacle() ? Road.HIT : it.kind == ItemKind.COIN ? coinReach : Road.PICK)) continue;
            switch (it.kind) {
                case COIN:
                    it.gone = true;
                    ev.onCoin();
                    break;
                case CONE:
                    if (car.airborne()) break;
                    it.gone = true;
                    ev.onBump(it.offset < car.x ? -1 : 1, false);
                    break;
                case RAMP:
                    if (car.jumpY > 0) break;
                    it.gone = true;
                    car.jump();
                    ev.onRamp();
                    break;
                case BOOST:
                    it.gone = true;
                    car.boost();
                    ev.onBoost();
                    break;
                case BOX:
                    it.gone = true;
                    ev.onBox();
                    break;
                default:
                    break;
            }
        }
    }

    /** A cone passing close beside the car (not touching it) is a near miss. Checked once per segment. */
    void near(Segment s, PlayerCar car, RaceEvents ev) {
        if (s.index == lastNearSeg) return;
        lastNearSeg = s.index;
        if (car.speed < 1500 || car.airborne()) return;
        for (Item it : s.items) {
            if (it.gone || !it.kind.obstacle()) continue;
            float dx = Math.abs(it.offset - car.x);
            if (dx > Road.HIT + 0.05f && dx < Road.NEAR) ev.onNearMiss();
        }
    }
}
