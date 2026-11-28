package com.g11k.corrida.track;

import com.g11k.corrida.race.Track;
import com.g11k.corrida.race.TrackBuilder;
import com.g11k.corrida.testkit.Check;
import java.io.File;
import java.util.HashSet;
import java.util.Set;

/** The 12 countries of the design table: names, weather, look, traffic, shape and art names. */
public class CountriesDesignTest {
    static boolean has(TrackSpec s, Weather w) {
        for (WeatherStep st : s.weather) if (st.weather == w) return true;
        return false;
    }

    static TrackSpec of(String id) {
        return Countries.byId(id);
    }

    public static void main(String[] args) {
        Check c = new Check("CountriesDesignTest");
        String[] order = {"brasil", "eua", "mexico", "canada", "reino_unido", "franca", "espanha", "italia", "egito", "japao", "australia", "noruega"};
        c.ok(Countries.ALL.size() == order.length, "twelve countries");
        for (int i = 0; i < order.length; i++) c.ok(Countries.ALL.get(i).id.equals(order[i]), "tour position " + (i + 1) + " is " + order[i]);

        Set<String> looks = new HashSet<>();
        float lastTraffic = 0;
        for (TrackSpec s : Countries.ALL) {
            c.ok(!s.name.pt.isEmpty() && !s.name.en.isEmpty() && !s.name.es.isEmpty(), s.id + " has names in pt, en and es");
            looks.add(s.palette.grassA + ":" + s.palette.roadA + ":" + s.palette.rumbleA);
            c.ok(s.trafficDensity >= lastTraffic, s.id + " has as much traffic as the one before");
            lastTraffic = s.trafficDensity;
            c.ok(s.landmarks.size() <= 2, s.id + " has 1 or 2 landmarks");
            for (Landmark l : s.landmarks) {
                java.io.File f = new File("android/app/src/main/res/drawable-nodpi/" + l.kind.spriteName() + ".png");
                c.ok(f.exists(), s.id + " landmark art exists: " + f.getName());
            }
            for (Prop p : s.scenery.props()) {
                for (int v = 0; v < Math.max(1, p.variants); v++) {
                    String n = p.spriteName(v);
                    if (n != null) c.ok(new File("android/app/src/main/res/drawable-nodpi/" + n + ".png").exists(), s.id + " prop art exists: " + n);
                }
            }
            Track t = TrackBuilder.build(s);
            c.ok(t.tunnelCount() == s.tunnelCount() && s.tunnelCount() >= 1, s.id + " digs its tunnels (" + t.tunnelCount() + ")");
            c.ok(t.finishSeg >= s.length, s.id + " builds a road");
        }
        c.ok(looks.size() == order.length, "every country has its own ground, road and edge colors");
        c.ok(Countries.ALL.get(order.length - 1).trafficDensity > Countries.first().trafficDensity, "traffic rises across the tour");

        c.ok(has(of("canada"), Weather.SNOW) && of("canada").scenery.nightSnow, "Canada has snow, also at night");
        c.ok(has(of("noruega"), Weather.SNOW) && of("noruega").stormAt(0.9f) && !of("noruega").stormAt(0.2f), "Norway ends in a blizzard");
        c.ok(of("noruega").scenery.fx == SkyFx.AURORA && has(of("noruega"), Weather.NIGHT), "Norway has the aurora at night");
        c.ok(has(of("reino_unido"), Weather.FOG) && has(of("reino_unido"), Weather.RAIN), "the UK has fog and rain");
        c.ok(has(of("japao"), Weather.NIGHT) && of("japao").scenery.props().contains(Prop.NEON), "Japan has neon at night");
        c.ok(of("egito").scenery.fx == SkyFx.HAZE && of("egito").weather.get(0).weather == Weather.NOON, "Egypt starts at noon with the heat haze");
        c.ok(has(of("italia"), Weather.RAIN) && of("italia").hilliness >= 1.5f, "Italy has rain and the biggest hills");
        c.ok(of("canada").curviness > 1.5f, "Canada is full of curves");
        c.ok(of("eua").curviness < 0.5f && of("australia").curviness < 0.5f, "the USA and Australia have long straights");
        c.ok(of("franca").weather.get(2).weather == Weather.NIGHT && of("franca").weather.get(2).tunnels == 1, "France ends with a night tunnel");
        c.ok(of("eua").landmarks.get(0).kind == LandmarkKind.NY_SKYLINE, "the USA shows New York");
        c.ok(of("brasil").landmarks.get(0).kind == LandmarkKind.TWIN_HILLS, "Brasil keeps Pao de Acucar");
        c.ok(of("espanha").scenery.props().contains(Prop.OLIVE) && of("franca").scenery.props().contains(Prop.VINEYARD), "olive trees in Spain, vineyards in France");
        c.ok(of("reino_unido").scenery.props().contains(Prop.PHONE_BOX) && of("australia").scenery.props().contains(Prop.ROO_SIGN), "phone boxes in the UK, kangaroo signs in Australia");
        c.ok(Prop.NEON.glows() && Prop.LAMP.glows() && !Prop.TREE.glows(), "neon and lamps glow");
        c.finish();
    }
}
