package com.g11k.corrida.edu;

import com.g11k.corrida.player.Profile;
import com.g11k.corrida.race.Track;
import com.g11k.corrida.race.TrackBuilder;
import com.g11k.corrida.race.gate.Gate;
import com.g11k.corrida.race.gate.GatePlan;
import com.g11k.corrida.testkit.Check;
import com.g11k.corrida.track.TrackSpec;
import com.g11k.corrida.track.Weather;
import com.g11k.corrida.track.countries.Brasil;
import java.util.List;

/** The gate plan: 4 to 6 gates, 8 s apart, none in the first 20 s or in tunnels, deterministic, none for SÓ CORRER. */
public class EduPlanTest {
    static TrackSpec spec(String id, int length, int tunnels) {
        return TrackSpec.builder(id).name("X", "X", "X").weather(Weather.NOON, 0.4f).weather(Weather.NIGHT, 0.7f, tunnels).weather(Weather.RAIN, 1f, tunnels)
                .length(length).seed(11).build();
    }

    static boolean spaced(List<Gate> gates, Track t) {
        for (int i = 1; i < gates.size(); i++) {
            float segs = (gates.get(i).at - gates.get(i - 1).at) * t.finishSeg;
            if (segs < GateSpots.MIN_GAP_S * 36f) return false;
        }
        return true;
    }

    public static void main(String[] args) {
        Check c = new Check("EduPlanTest");
        GatePlan plan = new EduGatePlan();
        c.ok(plan.plan(Brasil.SPEC, Profile.SO_CORRER, 1).isEmpty(), "SÓ CORRER gives no gates");
        boolean count = true, gap = true, early = true, tunnel = true, valid = true, lanes = true;
        int sizes = 0;
        String[] ids = {"brasil", "eua", "mexico", "canada", "reino_unido", "franca", "espanha", "italia", "egito", "japao", "australia", "noruega", "marte"};
        for (String id : ids) {
            for (int len : new int[]{3600, 4800}) {
                TrackSpec s = spec(id, len, 1);
                Track t = TrackBuilder.build(s);
                for (Profile p : new Profile[]{Profile.CRIANCA, Profile.JOVEM, Profile.ADULTO}) {
                    for (long seed = 1; seed <= 12; seed++) {
                        List<Gate> g = plan.plan(s, p, seed);
                        count &= g.size() >= 4 && g.size() <= 6;
                        sizes |= 1 << g.size();
                        gap &= spaced(g, t);
                        for (Gate x : g) {
                            int seg = Math.round(x.at * t.finishSeg);
                            early &= (seg - t.startSeg) / 36f >= 20f;
                            tunnel &= !t.get(seg).tunnel;
                            int answers = 0;
                            for (int l = 0; l < 3; l++) if (x.answer(l) != null) answers++;
                            lanes &= answers == p.answerLanes;
                        }
                    }
                }
            }
        }
        boolean real = true;
        for (TrackSpec cs : com.g11k.corrida.track.Countries.ALL) {
            Track t = TrackBuilder.build(cs);
            for (long seed = 1; seed <= 6; seed++) {
                List<Gate> g = plan.plan(cs, Profile.ADULTO, seed);
                real &= g.size() >= 4 && g.size() <= 6 && spaced(g, t);
                for (Gate x : g) real &= !t.get(Math.round(x.at * t.finishSeg)).tunnel && (Math.round(x.at * t.finishSeg) - t.startSeg) / 36f >= 20f;
            }
        }
        c.ok(real, "every real country gets 4 to 6 spaced gates outside tunnels");
        c.ok(count, "4 to 6 gates per race, for every country id and profile");
        c.ok(Integer.bitCount(sizes) >= 2, "the number of gates varies with the seed");
        c.ok(gap, "gates are at least 8 s apart");
        c.ok(early, "no gate in the first 20 s");
        c.ok(tunnel, "no gate inside a tunnel");
        c.ok(lanes, "answers fill the lanes of the profile (2 for CRIANÇA, 3 for the others)");

        TrackSpec s = spec("brasil", 3600, 2);
        List<Gate> a = new EduGatePlan().plan(s, Profile.JOVEM, 77), b = new EduGatePlan().plan(s, Profile.JOVEM, 77);
        boolean same = a.size() == b.size();
        for (int i = 0; same && i < a.size(); i++) same &= a.get(i).at == b.get(i).at && a.get(i).prompt.equals(b.get(i).prompt) && a.get(i).correctLane == b.get(i).correctLane;
        c.ok(same, "the same seed gives the same plan");
        List<Gate> other = new EduGatePlan().plan(s, Profile.JOVEM, 78);
        boolean differs = other.size() != a.size();
        for (int i = 0; !differs && i < a.size(); i++) differs = a.get(i).at != other.get(i).at;
        c.ok(differs, "another seed moves the gates");
        boolean kid = true;
        for (Gate g : new EduGatePlan().plan(s, Profile.CRIANCA, 5)) kid &= g.answer(1) == null && g.answer(0) != null && g.answer(2) != null;
        c.ok(kid, "CRIANÇA answers sit in the two outer lanes");
        c.ok(new EduGatePlan().plan(spec("brasil", 600, 0), Profile.JOVEM, 1).size() <= 6, "a very short road still plans safely");
        c.finish();
    }
}
