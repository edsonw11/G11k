package com.g11k.corrida.race;

import com.g11k.corrida.testkit.Check;
import com.g11k.corrida.track.Weather;
import com.g11k.corrida.track.countries.Brasil;
import java.util.ArrayList;
import java.util.List;

public class WeatherScheduleTest {
    public static void main(String[] args) {
        Check c = new Check("WeatherScheduleTest");
        Track t = TrackBuilder.build(Brasil.SPEC);
        WeatherCursor w = new WeatherCursor(t.sections);
        List<Weather> said = new ArrayList<>();
        boolean fadeOk = true, smooth = true;
        float lastFade = 0;
        for (float p = 0; p < t.finishSeg; p += 0.5f) {
            Weather n = w.update(Check.DT, p);
            if (n != null) said.add(n);
            if (w.fade() < 0 || w.fade() > 1) fadeOk = false;
            if (w.current() == w.next() && w.fade() != 0) fadeOk = false;
            if (w.fade() > 0 && Math.abs(w.fade() - lastFade) > 0.1f) smooth = false;
            lastFade = w.fade();
        }
        c.ok(said.size() == 3 && said.get(0) == Weather.SUNSET && said.get(1) == Weather.NIGHT && said.get(2) == Weather.RAIN,
                "announces sunset, night, rain in order: " + said);
        c.ok(fadeOk && smooth, "the fade stays in 0..1 and grows smoothly");
        WeatherCursor rain = new WeatherCursor(t.sections);
        rain.update(Check.DT, t.sections.get(3).start + 30);
        c.ok(rain.current() == Weather.RAIN && rain.amount(Weather.RAIN) == 1f, "rain at the end");
        c.ok(rain.grip() < 1f && rain.grip() > 0.8f, "rain makes the steering a bit softer");
        WeatherCursor day = new WeatherCursor(t.sections);
        day.update(Check.DT, 10);
        c.ok(day.grip() == 1f && day.current() == Weather.NOON, "full grip on a sunny day");
        WeatherCursor fading = new WeatherCursor(t.sections);
        fading.update(Check.DT, t.sections.get(0).end - Road.FADE_SEGS / 2f);
        c.ok(fading.fade() > 0.3f && fading.fade() < 0.7f && fading.next() == Weather.SUNSET, "the day melts into the sunset");
        c.finish();
    }
}
