package com.g11k.corrida.render;

import android.content.res.Resources;
import android.graphics.Canvas;
import com.g11k.corrida.game.Game;
import com.g11k.corrida.game.Screen;

/** The whole frame: the race world on every screen, with the title, the race HUD or the finish panel on top. */
public final class SceneRenderer {
    private final RaceFrame frame = new RaceFrame();
    private final RaceRenderer race;
    private final TitleRenderer title;
    private final ResultRenderer result;
    private final MapRenderer map;
    private final GarageRenderer garage;
    private final ExitRenderer exit;
    private final DevMenuRenderer devMenu;

    public SceneRenderer(Resources res) {
        Sprites s = new Sprites(res);
        Kit k = new Kit(new PixelFont(s.font, s.smoothFont));
        Shading sh = new Shading(frame.look, k.bmp);
        Ui ui = new Ui(k);
        race = new RaceRenderer(k, sh, s, res);
        title = new TitleRenderer(k, ui);
        result = new ResultRenderer(k, ui, s);
        map = new MapRenderer(k, ui, s);
        garage = new GarageRenderer(k, ui, s);
        exit = new ExitRenderer(k);
        devMenu = new DevMenuRenderer(k, ui);
    }

    public void draw(Canvas c, Game g) {
        frame.prepare(g.race(), g.viewW, g.viewH, g.safeTop);
        race.carColor(g.carColor());
        race.world(c, frame);
        if (g.devMenu().isOpen()) devMenu.draw(c, g);
        else if (g.screen == Screen.TITLE) {
            title.draw(c, g);
            if (g.dev) devMenu.chip(c, g);
        } else if (g.screen == Screen.RACE) {
            race.overlay(c, frame);
            exit.draw(c, g);
        }
        else if (g.screen == Screen.MAP) map.draw(c, g);
        else if (g.screen == Screen.GARAGE) garage.draw(c, g);
        else result.draw(c, g);
    }
}
