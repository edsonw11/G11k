package com.g11k.corrida.render;

import android.graphics.Canvas;
import com.g11k.corrida.look.Colors;
import com.g11k.corrida.track.Weather;

/** Sun, moon, snowflake, rain cloud, fog: a small round icon that pops up when the weather changes. */
final class EnvIconRenderer {
    private final Kit k;

    EnvIconRenderer(Kit k) {
        this.k = k;
    }

    void draw(Canvas c, float x, float y, Weather env, float iconTime, float clock) {
        if (iconTime <= 0) return;
        float fade = Math.min(1f, iconTime);
        float pop = 1 + 0.25f * (float) Math.max(0, Math.sin(iconTime * 10)) * (iconTime > 2.4f ? 1 : 0);
        k.circle(c, x, y, 13 * pop + 2, Colors.alpha((int) (150 * fade), 0x101820));
        int a = (int) (255 * fade);
        switch (env) {
            case MORNING:
            case NOON:
            case SUNSET: {
                int col = Colors.alpha(a, env == Weather.SUNSET ? 0xFF9A3A : 0xFFD23A);
                k.circle(c, x, y, 5, col);
                for (int i = 0; i < 8; i++) {
                    double an = i * Math.PI / 4 + clock;
                    k.line(c, x + (float) Math.cos(an) * 7, y + (float) Math.sin(an) * 7, x + (float) Math.cos(an) * 10,
                            y + (float) Math.sin(an) * 10, 1.5f, col);
                }
                break;
            }
            case NIGHT:
                k.circle(c, x, y, 7, Colors.alpha(a, 0xFFF3C4));
                k.circle(c, x + 4, y - 3, 6, Colors.alpha(a, 0x101820));
                break;
            case SNOW:
                for (int i = 0; i < 3; i++) {
                    double an = i * Math.PI / 3 + clock * 0.5;
                    k.line(c, x - (float) Math.cos(an) * 9, y - (float) Math.sin(an) * 9, x + (float) Math.cos(an) * 9,
                            y + (float) Math.sin(an) * 9, 1.5f, Colors.alpha(a, 0xFFFFFF));
                }
                break;
            default: { // rain and fog: a cloud
                int col = Colors.alpha(a, env == Weather.RAIN ? 0xB8C4D0 : 0xE0E6EA);
                k.circle(c, x - 3, y - 3, 4, col);
                k.circle(c, x + 3, y - 4, 5, col);
                k.rect(c, x - 7, y - 3, 15, 4, col);
                if (env == Weather.RAIN) {
                    for (int i = 0; i < 3; i++) k.rect(c, x - 5 + i * 5, y + 3 + ((clock * 8 + i) % 3), 1, 3, Colors.alpha(a, 0x5CB4FF));
                } else {
                    k.rect(c, x - 8, y + 3, 16, 1, Colors.alpha(a, 0xFFFFFF));
                    k.rect(c, x - 5, y + 6, 10, 1, Colors.alpha(a, 0xFFFFFF));
                }
            }
        }
    }
}
