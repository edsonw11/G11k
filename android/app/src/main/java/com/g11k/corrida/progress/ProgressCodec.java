package com.g11k.corrida.progress;

import java.util.List;

/**
 * Progress as one string: "G11K1;key=value;key=value". Tolerant: a missing, old or broken string never throws (decode
 * gives null when the header is wrong), unknown keys and bad values are skipped, numbers are clamped.
 */
public final class ProgressCodec {
    public static final String HEADER = "G11K1";

    private ProgressCodec() {
    }

    public static String encode(Progress p) {
        StringBuilder sb = new StringBuilder(HEADER);
        put(sb, "coins", String.valueOf(p.wallet.coins()));
        put(sb, "car", p.garage.car());
        put(sb, "tut", p.tutorialDone() ? "1" : "0");
        for (String id : CarUnlocks.IDS) {
            put(sb, "o." + id, String.valueOf(p.garage.ownedMask(id)));
            put(sb, "c." + id, String.valueOf(p.garage.color(id)));
        }
        for (String id : p.knownCountryKeys()) {
            if (p.stars(id) > 0) put(sb, "s." + id, String.valueOf(p.stars(id)));
            if (p.bestTime(id) > 0) put(sb, "t." + id, String.valueOf(p.bestTime(id)));
            if (p.ghost(id) != null) put(sb, "g." + id, p.ghost(id).encode());
        }
        return sb.toString();
    }

    private static void put(StringBuilder sb, String key, String value) {
        sb.append(';').append(key).append('=').append(value);
    }

    /** A new progress read from the text, or null when the text is not a save at all. */
    public static Progress decode(String text, List<String> countryIds) {
        if (text == null) return null;
        String[] parts = text.trim().split(";");
        if (parts.length == 0 || !parts[0].equals(HEADER)) return null;
        Progress p = new Progress(countryIds);
        String car = CarUnlocks.DEFAULT;
        for (int i = 1; i < parts.length; i++) {
            int eq = parts[i].indexOf('=');
            if (eq <= 0) continue;
            String key = parts[i].substring(0, eq), value = parts[i].substring(eq + 1);
            if (key.equals("coins")) p.wallet.set(toInt(value, 0));
            else if (key.equals("car")) car = value;
            else if (key.equals("tut")) p.setTutorialDone(value.equals("1"));
            else if (key.startsWith("o.") && CarUnlocks.known(key.substring(2))) p.garage.setOwnedMask(key.substring(2), toInt(value, 1));
            else if (key.startsWith("c.") && CarUnlocks.known(key.substring(2))) p.garage.setColor(key.substring(2), toInt(value, 0));
            else if (key.startsWith("s.") && key.length() > 2) p.setStars(key.substring(2), toInt(value, 0));
            else if (key.startsWith("t.") && key.length() > 2) p.setBest(key.substring(2), toFloat(value));
            else if (key.startsWith("g.") && key.length() > 2) p.setGhost(key.substring(2), Ghost.decode(value));
        }
        p.garage.forceCar(car);
        for (String id : CarUnlocks.IDS) { // a color that is not owned is never selected
            if (!p.garage.owns(id, p.garage.color(id))) p.garage.setColor(id, 0);
        }
        return p;
    }

    private static int toInt(String v, int fallback) {
        try {
            return Integer.parseInt(v.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static float toFloat(String v) {
        try {
            float f = Float.parseFloat(v.trim());
            return Float.isNaN(f) || Float.isInfinite(f) ? 0 : f;
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
