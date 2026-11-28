package com.g11k.corrida.race;

import com.g11k.corrida.testkit.Check;
import com.g11k.corrida.track.Countries;
import com.g11k.corrida.track.LandmarkKind;
import com.g11k.corrida.track.Palette;
import com.g11k.corrida.track.Scenery;
import com.g11k.corrida.track.TrackSpec;
import com.g11k.corrida.track.Weather;
import com.g11k.corrida.track.countries.Brasil;

public class TrackBuildTest {
    static int count(Track t, ItemKind k) {
        int n = 0;
        for (Segment s : t.segments) for (Item it : s.items) if (it.kind == k) n++;
        return n;
    }

    public static void main(String[] args) {
        Check c = new Check("TrackBuildTest");
        TrackSpec spec = Brasil.SPEC;
        Track t = TrackBuilder.build(spec);
        c.ok(Countries.first() == spec && Countries.byId("brasil") == spec, "Brasil is the first country");
        c.ok(spec.name.pt.equals("BRASIL") && spec.name.en.equals("BRAZIL") && spec.name.get("es").equals("BRASIL"), "names in pt, en, es");
        c.ok(t.finishSeg >= spec.length && t.finishSeg <= spec.length + 300, "the finish is near the spec length (" + t.finishSeg + ")");
        c.ok(t.stopSeg > t.finishSeg && t.size() - t.stopSeg >= Road.DRAW, "room to stop after the finish, road drawn to the horizon");
        c.ok(t.startSeg * Road.SEG > Road.PLAYER_Z, "the car waits before the start line");
        boolean chained = true, eased = true;
        for (int i = 1; i < t.size(); i++) {
            if (t.get(i).y1 != t.get(i - 1).y2) chained = false;
            if (Math.abs(t.get(i).curve - t.get(i - 1).curve) > 1.2f) eased = false;
        }
        c.ok(chained, "hills are continuous");
        c.ok(eased, "curves ease in and out");
        boolean straightEnd = true;
        for (int i = t.finishSeg - 50; i < t.size(); i++) if (t.get(i).curve != 0) straightEnd = false;
        c.ok(straightEnd, "the finish is on a straight");
        Track again = TrackBuilder.build(spec);
        boolean same = again.size() == t.size();
        for (int i = 0; same && i < t.size(); i++) same = again.get(i).curve == t.get(i).curve && again.get(i).y2 == t.get(i).y2;
        c.ok(same, "the same spec builds the same road");

        Weather[] want = {Weather.NOON, Weather.SUNSET, Weather.NIGHT, Weather.RAIN};
        boolean order = t.sections.size() == want.length;
        for (int i = 0; order && i < want.length; i++) order = t.sections.get(i).weather == want[i];
        c.ok(order, "Brasil goes day, sunset, night, rain");
        boolean covers = t.sections.get(0).start == 0 && t.sections.get(t.sections.size() - 1).end == t.size();
        for (int i = 1; i < t.sections.size(); i++) covers &= t.sections.get(i).start == t.sections.get(i - 1).end;
        c.ok(covers, "sections cover the road without gaps");
        c.ok(t.tunnelCount() == spec.tunnelCount() && spec.tunnelCount() == 1, "one tunnel, as the spec says");
        Section night = t.sections.get(2);
        boolean inNight = false, marked = true;
        for (LightZone z : t.zones) {
            if (!z.tunnel) continue;
            inNight = z.start >= night.start && z.end <= night.end;
            for (int i = z.start; i <= z.end; i++) marked &= t.get(i).tunnel;
        }
        c.ok(inNight, "the tunnel is in the night");
        c.ok(marked, "tunnel segments are marked");
        int darkZones = 0;
        for (LightZone z : t.zones) if (!z.tunnel) darkZones++;
        c.ok(darkZones == 1, "the night is a light zone");

        c.ok(count(t, ItemKind.COIN) > 150, "plenty of coins (" + count(t, ItemKind.COIN) + ")");
        c.ok(count(t, ItemKind.CONE) > 30, "cones to dodge (" + count(t, ItemKind.CONE) + ")");
        c.ok(count(t, ItemKind.RAMP) > 5 && count(t, ItemKind.BOOST) > 5, "ramps and boost pads");
        c.ok(count(t, ItemKind.LANDMARK) == 2, "both landmarks stand beside the road");
        c.ok(count(t, ItemKind.FINISH) == 1, "one finish arch");
        boolean clearEnd = true, clearStart = true;
        for (int i = t.finishSeg - 30; i < t.size(); i++) for (Item it : t.get(i).items) if (it.kind.inLane()) clearEnd = false;
        for (int i = 0; i < t.startSeg + 30; i++) for (Item it : t.get(i).items) if (it.kind.inLane()) clearStart = false;
        c.ok(clearEnd && clearStart, "nothing in the lanes near the start and the finish");
        boolean palms = false;
        for (Segment s : t.segments) for (Item it : s.items) if (it.prop == com.g11k.corrida.track.Prop.PALM) palms = true;
        c.ok(palms, "tropical scenery has palms");

        c.throwsOn(() -> TrackSpec.builder("x").weather(Weather.NOON, 1f).build(), "a spec needs a name");
        c.throwsOn(() -> TrackSpec.builder("x").name("A", "B", "C").build(), "a spec needs a weather schedule");
        c.throwsOn(() -> TrackSpec.builder("x").name("A", "B", "C").weather(Weather.NOON, 0.5f).build(), "the schedule ends at 1");
        c.throwsOn(() -> TrackSpec.builder("x").name("A", "B", "C").weather(Weather.NOON, 0.6f).weather(Weather.RAIN, 0.5f).build(), "the schedule grows");
        c.throwsOn(() -> TrackSpec.builder("x").name("A", "B", "C").weather(Weather.NOON, 1f).length(10).build(), "length is checked");
        c.throwsOn(() -> TrackSpec.builder("x").name("A", "B", "C").weather(Weather.NOON, 1f).landmark(LandmarkKind.TWIN_HILLS, 0.5f, 0.5f, "A", "B", "C").build(), "landmarks stand away from the road");
        TrackSpec other = TrackSpec.builder("teste").name("TESTE", "TEST", "PRUEBA").scenery(Scenery.COUNTRYSIDE).palette(Palette.CLASSIC)
                .weather(Weather.MORNING, 0.2f).weather(Weather.SNOW, 0.5f, 1).weather(Weather.FOG, 1f, 2).traffic(0).length(2400).seed(9).build();
        Track o = TrackBuilder.build(other);
        c.ok(o.tunnelCount() == 3, "a new country spec builds with its tunnels (" + o.tunnelCount() + ")");
        c.ok(o.sections.get(1).weather == Weather.SNOW, "and its own weather");
        for (TrackSpec each : Countries.ALL) {
            Track r = TrackBuilder.build(each);
            boolean ok = true, soft = true;
            for (int i = 1; i < r.size(); i++) {
                if (r.get(i).y1 != r.get(i - 1).y2) ok = false;
                if (Math.abs(r.get(i).curve - r.get(i - 1).curve) > 1.5f) soft = false;
            }
            c.ok(ok && soft, each.id + ": hills are continuous and curves ease in and out");
            c.ok(r.sections.size() == each.weather.size(), each.id + ": one section per weather leg");
            boolean clear = true;
            for (int i = r.finishSeg - 30; i < r.size(); i++) for (Item it : r.get(i).items) if (it.kind.inLane()) clear = false;
            c.ok(clear, each.id + ": the finish is clear");
            c.ok(count(r, ItemKind.LANDMARK) == each.landmarks.size() && count(r, ItemKind.COIN) > 150, each.id + ": landmarks and coins are placed");
            java.util.Set<com.g11k.corrida.track.Prop> seen = new java.util.HashSet<>();
            for (Segment sg : r.segments) for (Item it : sg.items) if (it.prop != null) seen.add(it.prop);
            c.ok(seen.size() >= 4, each.id + ": the roadside shows at least 4 kinds of props (" + seen.size() + ")");
        }
        c.finish();
    }
}
