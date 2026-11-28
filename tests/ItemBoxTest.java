package com.g11k.corrida.race;

import com.g11k.corrida.car.CarSpec;
import com.g11k.corrida.car.Crew;
import com.g11k.corrida.race.power.Power;
import com.g11k.corrida.testkit.Check;
import com.g11k.corrida.track.countries.Brasil;
import java.util.ArrayList;
import java.util.List;

/** Item boxes: placed by ItemPlacer, one power at a time, used at once. */
public class ItemBoxTest {
    public static void main(String[] args) {
        Check c = new Check("ItemBoxTest");
        Race r = new Race(Brasil.SPEC, CarSpec.PICKUP, Crew.DAD_AND_SON, 11);
        List<Integer> boxes = new ArrayList<>();
        boolean clear = true;
        for (int sg = 0; sg < r.track.size(); sg++) {
            for (Item it : r.track.get(sg).items) {
                if (it.kind != ItemKind.BOX) continue;
                boxes.add(sg);
                for (int d = -3; d <= 3; d++) {
                    if (sg + d < 0 || sg + d >= r.track.size()) continue;
                    for (Item o : r.track.get(sg + d).items) {
                        if (o.kind.obstacle() && Math.abs(o.offset - it.offset) < 0.1f) clear = false;
                    }
                }
            }
        }
        c.ok(boxes.size() >= 5 && boxes.size() <= 20, "the builder places item boxes (" + boxes.size() + ")");
        boolean spaced = true;
        for (int i = 1; i < boxes.size(); i++) if (boxes.get(i) - boxes.get(i - 1) < 150) spaced = false;
        c.ok(spaced, "boxes are far apart: one at a time");
        c.ok(clear, "no cone sits on the lane of a box right next to it");
        c.ok(boxes.get(0) > r.track.startSeg + 60 && boxes.get(boxes.size() - 1) < r.track.finishSeg - 30, "none at the start or the finish");

        // using a box: a power starts at once, a new box replaces it, the turbo is a boost
        boolean turbo = false, shield = false, magnet = false;
        for (int i = 0; i < 60 && !(turbo && shield && magnet); i++) {
            Race q = new Race(Brasil.SPEC, CarSpec.PICKUP, Crew.DAD_AND_SON, 100 + i);
            q.onBox();
            if (q.car.boosting()) turbo = true;
            else if (q.powers.active() == Power.SHIELD) shield = true;
            else if (q.powers.active() == Power.MAGNET) magnet = true;
            c.ok(q.banners.current() != null, "a box shows its power in a banner");
        }
        c.ok(turbo && shield && magnet, "boxes give TURBO, ESCUDO and ÍMÃ");
        r.onBox();
        Power first = r.powers.active();
        r.onBox();
        c.ok(r.powers.active() != first || first == null, "a new box replaces the power: one at a time");

        // driving into a box picks it up
        Race d = new Race(Brasil.SPEC, CarSpec.PICKUP, Crew.DAD_AND_SON, 3);
        for (int i = 0; i < 60 * 2; i++) d.update(Check.DT);
        int seg = d.track.segIndex(d.car.playerZ()) + 25;
        d.placeItem(seg, ItemKind.BOX, d.car.lane);
        Item box = d.track.get(seg).items.get(d.track.get(seg).items.size() - 1);
        for (int i = 0; i < 60 * 4 && !box.gone; i++) d.update(Check.DT);
        c.ok(box.gone, "the car picks the box up");
        c.finish();
    }
}
