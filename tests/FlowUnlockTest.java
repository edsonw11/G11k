package com.g11k.corrida.game;

import com.g11k.corrida.car.CarSpec;
import com.g11k.corrida.progress.CarCatalog;
import com.g11k.corrida.progress.ProgressStore;
import com.g11k.corrida.race.RaceState;
import com.g11k.corrida.testkit.Check;
import com.g11k.corrida.track.Countries;

public class FlowUnlockTest {
    static final class Memory implements ProgressStore {
        String main, backup;

        public String load() {
            return main;
        }

        public String loadBackup() {
            return backup;
        }

        public void save(String t) {
            main = t;
        }

        public void saveBackup(String t) {
            backup = t;
        }
    }

    static void tap(Game g, float[] r) {
        g.onDown(r[0] + r[2] / 2, r[1] + r[3] / 2);
        g.onUp();
    }

    static void run(Game g, float seconds) {
        for (float t = 0; t < seconds; t += Check.DT) g.update(Check.DT);
    }

    /** From the title to the finish panel of the selected country. */
    static void playToResult(Game g) {
        tap(g, Layout.playButton(g.viewW, g.viewH));
        tap(g, Layout.mapPlay(g.viewW, g.viewH));
        run(g, 3);
        g.race().devSkipTo(0.99f);
        run(g, 6);
    }

    public static void main(String[] args) {
        Check c = new Check("FlowUnlockTest");
        Memory store = new Memory();
        Game g = new Game();
        g.attachStore(store);
        c.ok(g.tutorial() && g.selectedIndex() == 0 && g.ghostX() == 0 && !g.ghostVisible(), "a new player starts in the tutorial on Brasil, with no ghost");
        tap(g, Layout.playButton(g.viewW, g.viewH));
        c.ok(g.screen == Screen.MAP, "the map follows the title");
        tap(g, Layout.mapCell(0, g.viewW, g.safeTop));
        c.ok(g.screen == Screen.RACE, "a tap on the preselected country starts the race");
        c.ok(g.voice.size() == 1, "the country name is said");
        run(g, 3);
        float x0 = g.race().car.x;
        g.onDown(5, 100);
        g.onUp();
        run(g, 1);
        c.ok(g.race().car.x < x0, "the car steers");
        g.race().devSkipTo(0.99f);
        run(g, 6);
        c.ok(g.screen == Screen.RESULT && g.reward() != null && g.reward().report.stars() >= 1, "the result has at least one star");
        c.ok(g.progress().stars("brasil") >= 1 && g.progress().wallet.coins() == g.reward().coins, "the stars and the coins are in the progress");
        c.ok(store.main != null && store.main.startsWith("G11K1"), "the progress is saved when the race ends");
        c.ok(!g.tutorial() || g.selectedIndex() != 0 || g.progress().tutorialDone(), "the tutorial is over once a race was finished");
        c.ok(g.best.exists() && g.newRecord, "the first run is a record");
        Game again = new Game();
        again.attachStore(store);
        c.ok(again.progress().stars("brasil") == g.progress().stars("brasil") && again.progress().bestTime("brasil") == g.best.get() && again.selectedIndex() == 1 && !again.tutorial(),
                "a new session loads the stars, the record and skips the tutorial");

        run(g, 1);
        tap(g, Layout.againButton(g.viewW, g.viewH));
        c.ok(g.screen == Screen.RACE && g.race().state() == RaceState.COUNTDOWN && g.race().clock == 0, "DE NOVO restarts the same country at once");
        run(g, 3);
        c.ok(g.ghostVisible() || g.race().state() == RaceState.RACING, "racing again, the ghost of the best run is available");
        c.ok(g.ghostVisible(), "the ghost shows during the race");
        c.ok(Math.abs(g.ghostX()) <= 1f, "and gives a lane position");
        g.race().devSkipTo(0.99f);
        run(g, 6);
        c.ok(g.screen == Screen.RESULT, "second finish");
        tap(g, Layout.nextButton(g.viewW, g.viewH));
        if (Countries.ALL.size() > 1) {
            c.ok(g.screen == Screen.RACE && g.selectedIndex() == 1, "PROXIMO PAIS goes straight into the next race");
        } else {
            c.ok(g.screen == Screen.MAP, "with one country only, PROXIMO PAIS goes to the map");
        }

        Game m = new Game();
        if (Countries.ALL.size() > 1) {
            tap(m, Layout.playButton(m.viewW, m.viewH));
            tap(m, Layout.mapCell(1, m.viewW, m.safeTop));
            c.ok(m.screen == Screen.MAP, "a locked country does not start");
        }
        c.ok(m.progress().unlocked(0), "the first country is open");

        // garage: a locked car, coins and colors
        Game t = new Game();
        t.attachStore(new Memory());
        tap(t, Layout.garageButton(t.viewW, t.viewH));
        c.ok(t.screen == Screen.GARAGE, "GARAGEM opens the garage");
        tap(t, Layout.garageCar(1, t.viewW, t.safeTop));
        c.ok(t.carId().equals("picape"), "a locked car stays locked");
        tap(t, Layout.garageColor(1, t.viewW, t.safeTop));
        c.ok(t.carColor() == 0, "no coins, no new color");
        t.progress().wallet.add(100);
        tap(t, Layout.garageColor(1, t.viewW, t.safeTop));
        c.ok(t.carColor() == 1 && t.progress().wallet.coins() < 100, "coins buy a color");
        c.ok(!t.back() && t.screen == Screen.TITLE, "back leaves the garage");

        CarSpec[] used = new CarSpec[1];
        Game u = new Game();
        u.setCarCatalog(id -> {
            used[0] = CarSpec.PICKUP;
            return CarSpec.PICKUP;
        });
        c.ok(used[0] != null && u.race().setup.car == CarSpec.PICKUP, "the race asks the catalog for the selected car");
        u.setCarCatalog(id -> null);
        c.ok(u.race().setup.car == CarSpec.PICKUP, "an unknown id falls back to the pickup");
        Game fixed = new Game(Countries.first(), CarSpec.PICKUP, com.g11k.corrida.car.Crew.DAD_AND_SON);
        c.ok(fixed.trackSpec() == Countries.first() && CarCatalog.fixed(CarSpec.PICKUP).byId("x") == CarSpec.PICKUP, "the old constructor still works");
        c.finish();
    }
}
