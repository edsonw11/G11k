package com.g11k.corrida.render;

import android.content.res.Resources;
import android.graphics.Canvas;

/** Draws a race: the world (sky, road, sprites, car, weather, effects), then the overlay (gates, HUD, bulb, banner, 3-2-1). */
final class RaceRenderer {
    private final SkyRenderer sky;
    private final HillsRenderer hills;
    private final CrashFlashRenderer crash;
    private final RoadRenderer road;
    private final ItemRenderer items;
    private final GateRenderer gates;
    private final HeadlightRenderer headlights;
    private final PlayerCarRenderer car;
    private final WeatherFallRenderer weather;
    private final SpeedLinesRenderer speedLines;
    private final ParticleRenderer particles;
    private final HudRenderer hud;
    private final BulbRenderer bulb;
    private final BannerRenderer banner;
    private final CountdownRenderer countdown;

    RaceRenderer(Kit k, Shading sh, Sprites s, Resources res) {
        sky = new SkyRenderer(k, sh);
        hills = new HillsRenderer(k, sh);
        crash = new CrashFlashRenderer(k);
        road = new RoadRenderer(k, sh, new TunnelRenderer(k, sh));
        items = new ItemRenderer(k, sh, s, new PropArt(s));
        gates = new GateRenderer(k, res);
        headlights = new HeadlightRenderer(k);
        car = new PlayerCarRenderer(k, sh, s, new CrewRenderer(k), new CarSprites(res));
        weather = new WeatherFallRenderer(k);
        speedLines = new SpeedLinesRenderer(k);
        particles = new ParticleRenderer(k, s);
        hud = new HudRenderer(k, s, new EnvIconRenderer(k), new PowerIconRenderer(k));
        bulb = new BulbRenderer(k);
        banner = new BannerRenderer(k);
        countdown = new CountdownRenderer(k);
    }

    void world(Canvas c, RaceFrame f) {
        c.save();
        float shake = f.race.shake;
        if (shake > 0) c.translate((float) Math.sin(f.race.clock * 90) * shake * 6, (float) Math.cos(f.race.clock * 80) * shake * 4);
        sky.draw(c, f);
        hills.draw(c, f);
        road.draw(c, f);
        items.draw(c, f);
        gates.draw(c, f);
        headlights.draw(c, f);
        car.draw(c, f);
        c.restore();
        weather.draw(c, f);
        speedLines.draw(c, f);
        particles.draw(c, f);
    }

    /** The palette index of the chosen car (garage colors). */
    void carColor(int color) {
        car.setColor(color);
    }

    void overlay(Canvas c, RaceFrame f) {
        crash.draw(c, f);
        hud.draw(c, f);
        bulb.draw(c, f);
        banner.draw(c, f);
        countdown.draw(c, f);
    }
}
