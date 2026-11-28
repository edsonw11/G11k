package com.g11k.corrida.track;

import com.g11k.corrida.testkit.Check;
import java.util.HashSet;
import java.util.Set;

/** The country registry: fixed order, unique ids, every spec valid. */
public class CountriesTest {
    public static void main(String[] args) {
        Check c = new Check("CountriesTest");
        c.ok(!Countries.ALL.isEmpty() && Countries.first().id.equals("brasil"), "the tour starts in Brasil");
        Set<String> ids = new HashSet<>();
        for (TrackSpec s : Countries.ALL) ids.add(s.id);
        c.ok(ids.size() == Countries.ALL.size(), "country ids are unique");
        for (int i = 0; i < Countries.ALL.size(); i++) {
            TrackSpec s = Countries.ALL.get(i);
            c.ok(Countries.indexOf(s) == i, s.id + " keeps its place in the tour");
            TrackSpec next = Countries.next(s);
            c.ok(i + 1 < Countries.ALL.size() ? next == Countries.ALL.get(i + 1) : next == null, s.id + " points to the next country");
            c.ok(s.tunnelCount() >= 1 && s.tunnelCount() <= 2, s.id + " has 1 or 2 tunnels");
            c.ok(s.weather.size() >= 3 && s.weather.size() <= 4, s.id + " has 3 or 4 legs");
            c.ok(!s.landmarks.isEmpty(), s.id + " has a landmark");
        }
        c.ok(Countries.byId("nowhere") == null, "unknown ids give null");
        c.finish();
    }
}
