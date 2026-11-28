package com.g11k.corrida.render;

import com.g11k.corrida.look.EnvLook;
import com.g11k.corrida.look.Projection;
import com.g11k.corrida.race.Race;
import com.g11k.corrida.race.Track;
import com.g11k.corrida.track.Palette;

/** What every race renderer needs this frame: the race, the blended look, the projected road and the screen size. */
final class RaceFrame {
    final EnvLook look = new EnvLook();
    final Projection proj = new Projection();
    Race race;
    Track track;
    Palette pal;
    /** Screen size, cutout inset at the top, half the width, and the horizon line. */
    int w, h, top;
    float half, horizon;
    boolean inTunnel;

    void prepare(Race r, int w, int h, int top) {
        race = r;
        track = r.track;
        pal = track.spec.palette;
        this.w = w;
        this.h = h;
        this.top = top;
        half = w / 2f;
        look.blend(r.weather.current(), r.weather.next(), r.weather.fade());
        float pz = r.car.playerZ();
        inTunnel = track.get(track.segIndex(pz)).tunnel;
        proj.compute(track, r.car.z, r.car.x * com.g11k.corrida.race.Road.ROAD_W, track.yAt(pz), w, h);
        horizon = proj.horizon;
    }
}
