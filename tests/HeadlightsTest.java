package com.g11k.corrida.race;

import com.g11k.corrida.testkit.Check;
import java.util.Arrays;

public class HeadlightsTest {
    public static void main(String[] args) {
        Check c = new Check("HeadlightsTest");
        LightZone tunnel = new LightZone(300, 340, true);
        Headlights h = new Headlights(Arrays.asList(tunnel));
        h.update(Check.DT, 100);
        c.ok(!h.bulbShowing() && h.level() == Headlights.OFF, "off far from the tunnel");
        float pseg = 300 - Road.PROMPT_SEGS + 1;
        h.update(Check.DT, pseg);
        c.ok(h.bulbShowing(), "the bulb shows before the tunnel");
        float t = Check.DT;
        while (t < Headlights.AUTO_LIGHTS - 0.05f) {
            h.update(Check.DT, pseg);
            t += Check.DT;
        }
        c.ok(h.bulbShowing() && h.level() == Headlights.OFF, "waits for a tap almost 2 s");
        for (int i = 0; i < 6; i++) h.update(Check.DT, pseg);
        c.ok(!h.bulbShowing() && h.level() == Headlights.DIM, "dim lights turn on by themselves after 2 s");
        h.update(Check.DT, 320);
        c.ok(h.level() == Headlights.DIM, "still on in the tunnel");
        h.update(Check.DT, 360);
        c.ok(h.level() == Headlights.OFF, "off after the tunnel");

        Headlights b = new Headlights(Arrays.asList(new LightZone(300, 340, true)));
        b.update(Check.DT, pseg);
        c.ok(b.tapBulb() && b.level() == Headlights.BRIGHT && !b.bulbShowing(), "a tap on the bulb turns the bright lights on");
        c.ok(!b.tapBulb(), "the bulb takes one tap");
        for (int i = 0; i < 200; i++) b.update(Check.DT, pseg + 30);
        c.ok(b.level() == Headlights.BRIGHT, "bright stays bright");

        Headlights two = new Headlights(Arrays.asList(new LightZone(200, 600, false), new LightZone(400, 440, true)));
        two.update(Check.DT, 200 - Road.PROMPT_SEGS + 1);
        for (int i = 0; i < 200; i++) two.update(Check.DT, 250);
        c.ok(two.level() == Headlights.DIM, "night: dim lights after the wait");
        two.update(Check.DT, 400 - Road.PROMPT_SEGS + 1);
        c.ok(two.bulbShowing(), "a tunnel at night asks again for the bright lights");
        c.finish();
    }
}
