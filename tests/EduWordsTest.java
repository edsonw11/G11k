package com.g11k.corrida.edu;

import com.g11k.corrida.testkit.Check;
import java.util.HashSet;
import java.util.Set;

/** The vocabulary: enough words per theme, and every text can be drawn with the pixel font and fits a lane. */
public class EduWordsTest {
    static final String FONT = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789!?:x+-.`'^~, ÀÁÂÃÉÊÍÓÔÕÚÇÑ";

    static boolean drawable(String s) {
        for (char ch : s.toCharArray()) if (FONT.indexOf(Character.toUpperCase(ch)) < 0 && ch != 'x') return false;
        return true;
    }

    public static void main(String[] args) {
        Check c = new Check("EduWordsTest");
        for (Theme t : Theme.values()) {
            c.ok(WordBank.words(t).size() >= 15, t + " has at least 15 words");
            Set<String> seen = new HashSet<>();
            boolean fine = true, fits = true, kidWords = false;
            int kids = 0;
            for (Word w : WordBank.words(t)) {
                fine &= drawable(w.pt) && drawable(w.en) && drawable(w.es);
                fits &= w.en.length() <= 9 && w.es.length() <= 9;
                fine &= seen.add(w.pt);
                if (w.kidFriendly()) kids++;
            }
            c.ok(fine, t + ": texts use only font glyphs and no word repeats");
            c.ok(fits, t + ": English and Spanish words fit a lane (9 letters)");
            c.ok(kids >= 4, t + ": at least 4 words a kid can see as a picture or a digit");
        }
        Set<String> langs = new HashSet<>();
        for (String id : new String[]{"brasil", "eua", "mexico", "canada", "reino_unido", "franca", "espanha", "italia", "egito", "japao", "australia", "noruega", "atlantida", null}) {
            CountryEdu e = CountryEdu.forCountry(id);
            c.ok(!e.langs.isEmpty() && e.themes.size() >= 3, id + " has languages and themes");
            langs.addAll(e.langs);
        }
        c.ok(CountryEdu.forCountry("mexico").langs.equals(java.util.Arrays.asList("es")), "México speaks Spanish");
        c.ok(CountryEdu.forCountry("eua").langs.equals(java.util.Arrays.asList("en")), "Estados Unidos speaks English");
        c.ok(CountryEdu.forCountry("japao").langs.size() == 2, "Japão mixes English and Spanish");
        c.ok(CountryEdu.forCountry("atlantida").themes.size() == Theme.values().length, "an unknown country gets the general list");
        c.ok(PortugueseNumbersCheck.ok(), "numbers are spoken in Portuguese");
        c.finish();
    }
}
