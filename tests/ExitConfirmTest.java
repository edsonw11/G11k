package com.g11k.corrida.game;

import com.g11k.corrida.race.RaceState;
import com.g11k.corrida.testkit.Check;

/** The leave question: back and the house chip ask, SAIR goes to the map, CONTINUAR resumes after one second of grace. */
public class ExitConfirmTest {
    public static void main(String[] args) {
        Check c = new Check("ExitConfirmTest");
        ExitConfirm e = new ExitConfirm();
        c.ok(!e.frozen(), "hidden at first: the race runs");
        e.open();
        c.ok(e.asking() && e.frozen(), "open: asking and frozen");
        float[] leave = Layout.exitLeave(180, 360), stay = Layout.exitStay(180, 360);
        c.ok(e.tap(leave[0] + 5, leave[1] + 5, 180, 360) == ExitConfirm.Choice.LEAVE, "SAIR area leaves");
        c.ok(e.tap(stay[0] + 5, stay[1] + 5, 180, 360) == ExitConfirm.Choice.CONTINUE, "CONTINUAR area continues");
        c.ok(e.tap(90, 20, 180, 360) == ExitConfirm.Choice.NONE, "a tap elsewhere does nothing");
        c.ok(leave[2] >= 40 && leave[3] >= 40 && stay[2] >= 40 && stay[3] >= 40, "both buttons are big");
        e.continueRace();
        c.ok(e.inGrace() && e.frozen(), "continue: one second of grace, still frozen");
        e.update(0.5f);
        c.ok(e.frozen(), "half a second: still frozen");
        e.update(0.6f);
        c.ok(!e.frozen(), "after one second the race runs again");
        float[] chip = Layout.exitChip(0), hit = Layout.exitChipHit(0);
        c.ok(chip[2] >= 18 && chip[3] >= 18, "the chip is at least 18x18");
        c.ok(chip[1] >= 40, "the chip is under the HUD row");
        c.ok(hit[0] <= chip[0] && hit[2] >= chip[2], "the touch area covers the chip");

        Game g = new Game();
        g.onDown(90, 200); // title: JOGAR
        for (int i = 0; i < 3; i++) g.update(1f / 60);
        goRace(g);
        c.ok(g.screen == Screen.RACE && g.exitAvailable(), "in a race the exit is available");
        float t = g.race().clock;
        g.back();
        c.ok(g.exit().asking() && g.screen == Screen.RACE, "back during a race asks, does not leave");
        for (int i = 0; i < 120; i++) g.update(1f / 60);
        c.ok(g.race().clock == t, "the race is frozen while the question shows");
        g.back();
        c.ok(g.exit().inGrace(), "back again means CONTINUAR");
        for (int i = 0; i < 70; i++) g.update(1f / 60);
        c.ok(!g.exit().frozen() && g.race().clock > t, "the race goes on after the grace");
        float[] ch = Layout.exitChipHit(g.safeTop);
        g.onDown(ch[0] + 3, ch[1] + 3);
        c.ok(g.exit().asking(), "tapping the house chip asks");
        g.onDown(leave[0] + 5, leave[1] + 5);
        c.ok(g.screen == Screen.MAP && !g.exit().frozen(), "SAIR goes to the world map");
        c.ok(g.race().state() == RaceState.COUNTDOWN && g.reward() == null, "the race is discarded, no reward");
        g.back();
        c.ok(g.screen == Screen.TITLE, "back on the map still goes to the title");
        c.finish();
    }

    private static void goRace(Game g) {
        if (g.screen == Screen.TITLE) {
            float[] p = Layout.playButton(g.viewW, g.viewH);
            g.onDown(p[0] + 5, p[1] + 5);
        }
        float[] m = Layout.mapPlay(g.viewW, g.viewH);
        g.onDown(m[0] + 5, m[1] + 5);
        for (int i = 0; i < 30; i++) g.update(1f / 60);
    }
}
