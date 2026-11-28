package com.g11k.corrida.game;

import com.g11k.corrida.edu.EduGatePlan;
import com.g11k.corrida.player.Profile;
import com.g11k.corrida.race.ItemKind;
import com.g11k.corrida.race.RaceState;
import com.g11k.corrida.race.Segment;
import com.g11k.corrida.race.Track;
import com.g11k.corrida.race.TrackBuilder;
import com.g11k.corrida.race.gate.Gate;
import com.g11k.corrida.race.power.Power;
import com.g11k.corrida.testkit.Check;
import com.g11k.corrida.track.Countries;
import com.g11k.corrida.track.TrackSpec;
import com.g11k.corrida.track.Weather;
import java.util.List;

/** The dev menu: pages and rows, the tap routing, the forced weather and questions, and every action reaching its state. */
public class DevMenuTest {
    static final int W = 180, H = 360;

    static float[] row(DevMenu m, int i) {
        return Layout.devRow(i, m.items().size(), W, 0);
    }

    static DevMenu.Item tapRow(DevMenu m, int i) {
        float[] r = row(m, i);
        return m.tap(r[0] + r[2] / 2, r[1] + r[3] / 2, W, H, 0);
    }

    static void tap(Game g, float[] r) {
        g.onDown(r[0] + r[2] / 2, r[1] + r[3] / 2);
        g.onUp();
    }

    static void openPage(Game g, DevMenu.Page p) {
        DevMenu m = g.devMenu();
        for (int n = 0; n < 3 && m.page() != DevMenu.Page.ROOT; n++) tap(g, Layout.devBack(W, g.viewH));
        tap(g, Layout.devRow(p.ordinal() - 1, m.items().size(), W, g.safeTop));
    }

    static Game devGame() {
        Game g = new Game();
        g.dev = true;
        g.setGatePlan(new EduGatePlan());
        return g;
    }

    static void run(Game g, float seconds) {
        for (float t = 0; t < seconds; t += Check.DT) g.update(Check.DT);
    }

    static int tunnels(Track t) {
        return t.tunnelCount();
    }

    public static void main(String[] args) {
        Check c = new Check("DevMenuTest");

        // pure state: pages, rows, navigation
        DevMenu m = new DevMenu();
        c.ok(!m.isOpen() && m.tap(10, 40, W, H, 0) == null, "closed: a tap does nothing");
        m.open();
        c.ok(m.page() == DevMenu.Page.ROOT && m.items().size() == DevMenu.Page.values().length - 1, "the menu lists every page");
        c.ok(tapRow(m, 1) == null && m.page() == DevMenu.Page.WEATHER, "a page row opens its page");
        c.ok(m.tap(90, Layout.devBack(W, H)[1] + 5, W, H, 0) == null && m.page() == DevMenu.Page.ROOT, "VOLTAR goes back to the menu");
        m.back();
        c.ok(!m.isOpen(), "back on the menu closes it");
        m.open();
        c.ok(m.page() == DevMenu.Page.ROOT, "it opens on the menu");
        int total = 0;
        for (DevMenu.Page p : DevMenu.Page.values()) {
            if (p == DevMenu.Page.ROOT) continue;
            m.open();
            tapRow(m, p.ordinal() - 1);
            List<DevMenu.Item> items = m.items();
            total += items.size();
            c.ok(items.size() >= 3 && !items.get(0).label.isEmpty(), "page " + p.labelPt + " has rows");
            m.back();
        }
        c.ok(total > 30, "every page together has many rows: " + total);

        // countries, geometry, text fit
        m.open();
        tapRow(m, DevMenu.Page.COUNTRIES.ordinal() - 1);
        c.ok(m.items().size() == Countries.ALL.size(), "PAÍSES lists the 12 countries");
        boolean fit = true, tall = true, inside = true;
        for (int i = 0; i < m.items().size(); i++) {
            float[] r = row(m, i);
            fit &= m.items().get(i).label.length() * 6 - 1 <= r[2] - 4;
            tall &= r[3] >= 20;
            for (int vh : new int[]{320, 360, 400}) inside &= r[1] + r[3] <= Layout.devBack(W, vh)[1] && r[0] + r[2] <= W;
        }
        c.ok(fit, "every country label fits its half width row");
        c.ok(tall, "rows are at least 20 px tall");
        c.ok(inside, "every row stays above VOLTAR on 320, 360 and 400 tall screens and inside the width");
        m.back();
        for (DevMenu.Page p : DevMenu.Page.values()) {
            m.open();
            if (p != DevMenu.Page.ROOT) tapRow(m, p.ordinal() - 1);
            boolean ok = true;
            for (int i = 0; i < m.items().size(); i++) {
                float[] r = row(m, i);
                ok &= r[1] + r[3] <= Layout.devBack(W, 320)[1] && m.items().get(i).label.matches("[A-ZÀ-Ú0-9 ?]+");
            }
            c.ok(ok, "page " + p.labelPt + ": rows fit 320 tall and labels use only the pixel font characters");
            m.back();
        }

        // the chip: dev only
        Game full = new Game();
        tap(full, Layout.devChip(full.viewH));
        c.ok(!full.devMenu().isOpen(), "the full flavor (dev false): the chip does nothing");
        Game g = devGame();
        c.ok(Layout.devChip(g.viewH)[1] > Layout.garageButton(W, g.viewH)[1] + 22, "the chip is under GARAGEM");
        tap(g, Layout.devChip(g.viewH));
        c.ok(g.devMenu().isOpen() && g.screen == Screen.TITLE, "dev: the chip opens the menu on the title");
        g.back();
        c.ok(!g.devMenu().isOpen() && g.screen == Screen.TITLE, "the back key closes the menu");

        // countries, even locked
        c.ok(!g.progress().unlocked(5), "a fresh game: France is locked");
        tap(g, Layout.devChip(g.viewH));
        openPage(g, DevMenu.Page.COUNTRIES);
        tap(g, Layout.devRow(5, 12, W, g.safeTop));
        c.ok(g.screen == Screen.RACE && g.trackSpec() == Countries.ALL.get(5) && g.race().state() == RaceState.COUNTDOWN,
                "a locked country starts a race");
        g.back();
        c.ok(g.exit().asking(), "back in the race asks");
        float[] leave = Layout.exitLeave(W, g.viewH);
        tap(g, leave);
        c.ok(g.screen == Screen.TITLE && g.devMenu().isOpen() && g.devMenu().page() == DevMenu.Page.COUNTRIES, "SAIR returns to the dev menu, on the page it left");
        c.ok(g.selectedIndex() == 0, "the selected country comes back");

        // weather
        for (TrackSpec base : Countries.ALL) {
            for (DevLeg leg : DevLeg.values()) {
                TrackSpec s = leg.apply(base);
                Track t = TrackBuilder.build(s);
                boolean right = s.weather.size() == 1 && s.weather.get(0).weather == leg.weather && s.id.equals(base.id)
                        && s.length == DevLeg.LENGTH && s.landmarks.size() == base.landmarks.size()
                        && t.sections.size() == 1 && t.sections.get(0).weather == leg.weather && tunnels(t) == leg.tunnels
                        && (leg != DevLeg.STORM || s.stormAt(0.5f));
                if (!right) c.ok(false, base.id + " " + leg + " builds with its forced weather");
            }
        }
        c.ok(true, "all 12 countries build every forced leg (one weather, tunnels, storm, same landmarks)");
        Weather[] wanted = {Weather.NOON, Weather.MORNING, Weather.SUNSET, Weather.NIGHT, Weather.RAIN, Weather.SNOW, Weather.SNOW,
                Weather.FOG, Weather.NOON};
        boolean allWeathers = true;
        for (int i = 0; i < wanted.length; i++) allWeathers &= DevLeg.values()[i].weather == wanted[i];
        c.ok(allWeathers, "CLIMA covers day, morning, sunset, night, rain, snow, storm, fog and tunnel");
        g.devStartRace(2, DevLeg.NIGHT);
        c.ok(g.screen == Screen.RACE && g.race().weather.current() == Weather.NIGHT && g.race().track.spec.length == DevLeg.LENGTH
                && g.trackSpec().id.equals("mexico"), "devStartRace forces the weather on the chosen country");
        c.ok(g.race().track.zones.size() == 1, "NOITE is one dark zone");
        g.devStartRace(0, DevLeg.TUNNEL);
        c.ok(g.race().track.tunnelCount() == 1, "TÚNEL has a tunnel");
        g.back();
        tap(g, leave);
        c.ok(g.trackSpec() == Countries.ALL.get(0), "leaving drops the forced track");

        // screens
        g.devScreen(DevMenu.Target.MAP);
        c.ok(g.screen == Screen.MAP, "TELAS: MAPA");
        g.back();
        c.ok(g.screen == Screen.TITLE && g.devMenu().isOpen(), "back from the map returns to the dev menu");
        g.devScreen(DevMenu.Target.GARAGE);
        c.ok(g.screen == Screen.GARAGE, "TELAS: GARAGEM");
        g.back();
        g.devScreen(DevMenu.Target.RESULT);
        c.ok(g.screen == Screen.RESULT && g.reward() != null && g.race().result() != null, "TELAS: RESULTADO has a reward and a finish");
        c.ok(g.race().result().overtakes == 18 && g.race().result().coins >= 34 && g.reward().coins >= 34, "the result shows the sample numbers");
        c.ok(g.race().gates.count() == 0, "the sample result asks no question");
        g.back();
        c.ok(g.screen == Screen.TITLE && g.devMenu().isOpen(), "back from the result returns to the dev menu");
        g.devScreen(DevMenu.Target.COUNTDOWN);
        c.ok(g.screen == Screen.RACE && g.race().state() == RaceState.COUNTDOWN && !g.exit().frozen(), "TELAS: 3 2 1");
        g.back();
        tap(g, leave);
        g.devScreen(DevMenu.Target.EXIT);
        c.ok(g.screen == Screen.RACE && g.exit().asking(), "TELAS: the leave question shows at once");
        tap(g, leave);

        // questions
        Profile before = g.profile;
        for (Profile p : new Profile[]{Profile.CRIANCA, Profile.JOVEM, Profile.ADULTO}) {
            g.devQuestions(p, DevGatePlan.Kind.ALL);
            c.ok(g.profile == p && g.race().gates.count() >= 2, p + ": a race with questions (" + g.race().gates.count() + ")");
            boolean early = true;
            for (int i = 0; i < g.race().gates.count(); i++) early &= g.race().gates.gate(i).at <= 0.25f;
            c.ok(early, p + ": the gates stand at the start of the road");
            g.back();
            tap(g, leave);
            c.ok(g.profile == before, "the profile comes back after " + p);
        }
        String[][] kinds = {{"MATH", "pt"}, {"ENGLISH", "en"}, {"SPANISH", "es"}};
        for (String[] k : kinds) {
            g.devQuestions(Profile.JOVEM, DevGatePlan.Kind.valueOf(k[0]));
            boolean only = g.race().gates.count() >= 2;
            for (int i = 0; i < g.race().gates.count(); i++) {
                Gate gate = g.race().gates.gate(i);
                only &= k[1].equals(gate.sayLang) && gate.prompt != null && gate.answer(gate.correctLane) != null;
            }
            c.ok(only, k[0] + ": only that subject, with a right answer");
            g.back();
            tap(g, leave);
        }
        g.devQuestions(Profile.CRIANCA, DevGatePlan.Kind.SPANISH);
        c.ok(g.trackSpec().id.equals("mexico"), "ESPANHOL races in Mexico");
        g.back();
        tap(g, leave);
        run(g, 0.1f);
        g.devQuestions(Profile.ADULTO, DevGatePlan.Kind.ALL);
        run(g, 4f);
        g.race().devSkipTo(0.2f);
        run(g, 5f);
        c.ok(g.race().gates.rightAnswers() + g.race().gates.wrongAnswers() >= 1, "the first question is answered within seconds");
        g.back();
        tap(g, leave);

        // items
        g.devItems(Power.SHIELD);
        int boxes = 0;
        for (int s = 0; s < g.race().track.size(); s++) for (var it : g.race().track.get(s).items) if (it.kind == ItemKind.BOX) boxes++;
        c.ok(boxes >= 9, "boxes are dropped at once (" + boxes + " near the start, plus the track's own)");
        c.ok(g.race().powers.active() == null, "the power waits for GO");
        run(g, 3f);
        c.ok(g.race().state() == RaceState.RACING && g.race().powers.active() == Power.SHIELD, "ESCUDO is on at GO");
        g.back();
        tap(g, leave);
        g.devItems(Power.MAGNET);
        run(g, 3f);
        c.ok(g.race().powers.magnet(), "ÍMÃ is on at GO");
        g.back();
        tap(g, leave);
        g.devItems(Power.TURBO);
        run(g, 3f);
        c.ok(g.race().car.boosting() || g.race().car.boostTime <= 0 && g.race().stats.time > 0, "TURBO gives a boost at GO");
        g.back();
        tap(g, leave);
        g.devItems(null);
        run(g, 3f);
        c.ok(g.race().powers.active() == null, "CAIXAS NA PISTA gives no power by itself");
        g.back();
        tap(g, leave);

        // progress and cars
        c.ok(g.progress().totalStars() == 0 || g.progress().totalStars() > 0, "progress readable");
        openPage(g, DevMenu.Page.PROGRESS);
        tap(g, Layout.devRow(1, 3, W, 0));
        c.ok(g.progress().wallet.coins() >= DevMenu.COINS_GIVEN, "DAR MOEDAS gives coins");
        float recordBefore = g.progress().bestTime(Countries.ALL.get(0).id);
        tap(g, Layout.devRow(0, 3, W, 0));
        boolean open = true;
        for (int i = 0; i < 12; i++) open &= g.progress().unlocked(i);
        c.ok(open, "LIBERAR PAÍSES opens all 12 countries");
        c.ok(g.progress().bestTime(Countries.ALL.get(0).id) == recordBefore, "unlocking saves no record time");
        c.ok(g.devMenu().isOpen() && g.screen == Screen.TITLE, "the menu stays open after a progress action");
        openPage(g, DevMenu.Page.CARS);
        tap(g, Layout.devRow(6, 7, W, 0));
        c.ok(g.carId().equals("picape"), "a locked car cannot be picked before LIBERAR TODOS");
        tap(g, Layout.devRow(0, 7, W, 0));
        c.ok(g.progress().totalStars() == 36, "LIBERAR TODOS gives every star");
        tap(g, Layout.devRow(6, 7, W, 0));
        c.ok(g.carId().equals("super_picape"), "then any car can be picked");
        tap(g, Layout.devRow(2, 7, W, 0));
        c.ok(g.carId().equals("fusca"), "and changed again");
        openPage(g, DevMenu.Page.PROGRESS);
        tap(g, Layout.devRow(2, 3, W, 0));
        c.ok(g.progress().totalStars() == 0 && g.progress().wallet.coins() == 0 && !g.progress().unlocked(1), "ZERAR PROGRESSO resets everything");
        c.ok(g.carId().equals("picape"), "and the car is the pickup again");

        // the race keeps being playable after the dev flow (no leftovers)
        g.back();
        g.back();
        c.ok(g.screen == Screen.TITLE && !g.devMenu().isOpen(), "the menu closes to the title (a page, then the menu)");
        tap(g, Layout.playButton(g.viewW, g.viewH));
        tap(g, Layout.mapPlay(g.viewW, g.viewH));
        c.ok(g.screen == Screen.RACE && g.trackSpec() == Countries.ALL.get(0) && g.race().gates.count() >= 0, "a normal race starts with the real country");
        Segment seg = g.race().track.get(g.race().track.startSeg + 14);
        boolean noBoxes = true;
        for (var it : seg.items) noBoxes &= it.kind != ItemKind.BOX;
        c.ok(noBoxes, "no dev boxes in a normal race");
        c.finish();
    }
}
