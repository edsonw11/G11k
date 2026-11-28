package com.g11k.corrida.game;

import com.g11k.corrida.input.LaneInput;
import com.g11k.corrida.player.Profile;
import com.g11k.corrida.race.RaceState;
import com.g11k.corrida.race.Sfx;
import com.g11k.corrida.race.TimeFormat;
import com.g11k.corrida.testkit.Check;

public class GameFlowTest {
    static void tap(Game g, float[] r) {
        g.onDown(r[0] + r[2] / 2, r[1] + r[3] / 2);
        g.onUp();
    }

    static void run(Game g, float seconds) {
        for (float t = 0; t < seconds; t += Check.DT) g.update(Check.DT);
    }

    public static void main(String[] args) {
        Check c = new Check("GameFlowTest");
        c.ok(TimeFormat.format(112.34f).equals("1:52.3"), "times read 1:52.3");
        c.ok(TimeFormat.format(65f).equals("1:05.0") && TimeFormat.format(0).equals("0:00.0"), "seconds have two digits");
        BestTime b = new BestTime();
        c.ok(b.offer(120) && !b.offer(130) && b.offer(100) && b.get() == 100, "the best time keeps the fastest");

        c.ok(Layout.viewHeight(1080, 2400) == 400 && Layout.viewHeight(1080, 1920) == 320 && Layout.viewHeight(720, 1440) == 360,
                "the portrait height follows the phone shape (320 to 400)");
        for (int h : new int[]{320, 360, 400}) {
            Game g = new Game();
            int w = g.viewW;
            g.viewH = h;
            c.ok(g.screen == Screen.TITLE && w == 180, "starts on the title, 180 wide (h" + h + ")");
            tap(g, Layout.hdChip(g.safeTop));
            c.ok(g.hd && g.detail() == 4, "the chip switches to 32 bits (4x on the title)");
            tap(g, Layout.hdChip(g.safeTop));
            c.ok(!g.hd && g.detail() == 1, "and back to 16 bits");
            run(g, 2);
            c.ok(g.race().state() == RaceState.COUNTDOWN && g.race().clock == 0, "the race waits behind the title");
            Profile before = g.profile;
            tap(g, Layout.profileChip(w, g.safeTop));
            c.ok(g.profile == before.next(), "the profile chip picks the next profile");
            for (int i = 0; i < 3; i++) tap(g, Layout.profileChip(w, g.safeTop));
            c.ok(g.profile == before, "and goes round");
            tap(g, Layout.muteChip(w, g.safeTop));
            c.ok(g.muted && !g.engineOn() && !g.musicOn(), "the mute chip silences everything");
            tap(g, Layout.muteChip(w, g.safeTop));
            c.ok(!g.muted, "and brings the sound back");
            tap(g, Layout.playButton(w, h));
            c.ok(g.screen == Screen.MAP, "JOGAR on the title opens the world map");
            tap(g, Layout.mapPlay(w, h));
            c.ok(g.screen == Screen.RACE && g.voice.size() == 1 && g.voice.get(0)[1].equals("BRASIL"), "PLAY starts the race in Brasil");
            run(g, 2.9f);
            c.ok(g.race().state() == RaceState.RACING && g.sounds.contains(Sfx.GO), "3-2-1 then racing in under 3 s");
            c.ok(g.detail() == (g.hd ? 2 : 1), "the race renders at 1x or 2x");
            g.onDown(5, 120);
            g.onUp();
            c.ok(g.race().car.lane == 0, "a tap on the left half steers left");
            g.onDown(w - 5, 150);
            run(g, 1f);
            g.onUp();
            c.ok(g.race().car.lane == 2, "holding the right half keeps steering right");
            g.onDown(150, 200);
            g.onMove(150 - LaneInput.DRAG_STEP - 1, 200);
            g.onUp();
            c.ok(g.race().car.lane == 1, "a tap right (blocked at the edge) then a drag left moves one lane");
            g.race().devSkipTo(0.99f);
            run(g, 5);
            c.ok(g.race().state() == RaceState.FINISHED && g.screen == Screen.RESULT, "the finish panel shows after the finish line");
            c.ok(g.newRecord && g.best.exists(), "the first finish is a record");
            tap(g, Layout.againButton(w, h));
            c.ok(g.screen == Screen.RACE && g.race().state() == RaceState.COUNTDOWN && g.race().clock == 0, "PLAY AGAIN starts a new race");
            c.ok(!g.back() && g.screen == Screen.RACE && g.exit().asking(), "back during a race asks first");
            tap(g, Layout.exitLeave(w, h));
            c.ok(g.screen == Screen.MAP && !g.back() && g.screen == Screen.TITLE, "back goes to the map, then the title");
            c.ok(g.back(), "back on the title closes the app");
        }
        Game d = new Game();
        d.dev = true;
        tap(d, Layout.playButton(d.viewW, d.viewH));
        tap(d, Layout.mapPlay(d.viewW, d.viewH));
        run(d, 3.5f);
        tap(d, Layout.devSkip(d.viewW, d.safeTop));
        c.ok(d.race().progress() > 0.9f, "dev build: the corner tap jumps near the finish");
        Game f = new Game();
        tap(f, Layout.playButton(f.viewW, f.viewH));
        tap(f, Layout.mapPlay(f.viewW, f.viewH));
        run(f, 3.5f);
        tap(f, Layout.devSkip(f.viewW, f.safeTop));
        c.ok(f.race().progress() < 0.2f, "full build: no shortcut");
        c.finish();
    }
}
