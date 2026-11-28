package com.g11k.corrida.edu;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * What a country teaches: the languages and the vocabulary themes of its race (GAME_DESIGN.md, country table). Brasil is
 * the English basics; a country with two languages alternates them. An unknown id falls back to a general mix.
 */
public final class CountryEdu {
    public final List<String> langs;
    public final List<Theme> themes;

    private CountryEdu(List<String> langs, List<Theme> themes) {
        this.langs = Collections.unmodifiableList(langs);
        this.themes = Collections.unmodifiableList(themes);
    }

    private static CountryEdu of(String langs, Theme... themes) {
        return new CountryEdu(Arrays.asList(langs.split(",")), Arrays.asList(themes));
    }

    public static CountryEdu forCountry(String id) {
        switch (id == null ? "" : id) {
            case "brasil": return of("en", Theme.CAR, Theme.COLORS, Theme.ANIMALS, Theme.NUMBERS, Theme.FOOD);
            case "eua": return of("en", Theme.CAR, Theme.ROAD, Theme.FOOD, Theme.PLACES);
            case "mexico": return of("es", Theme.FOOD, Theme.COLORS, Theme.ANIMALS, Theme.PLACES, Theme.NUMBERS);
            case "canada": return of("en", Theme.ANIMALS, Theme.WEATHER, Theme.PLACES, Theme.ROAD);
            case "reino_unido": return of("en", Theme.WEATHER, Theme.ROAD, Theme.PLACES, Theme.CAR);
            case "franca": return of("en,es", Theme.FOOD, Theme.PLACES, Theme.COLORS, Theme.CAR);
            case "espanha": return of("es", Theme.PLACES, Theme.FOOD, Theme.NUMBERS, Theme.COLORS);
            case "italia": return of("en,es", Theme.FOOD, Theme.PLACES, Theme.CAR, Theme.NUMBERS);
            case "egito": return of("en,es", Theme.ANIMALS, Theme.PLACES, Theme.WEATHER, Theme.COLORS);
            case "japao": return of("en,es", Theme.FOOD, Theme.CAR, Theme.PLACES, Theme.NUMBERS);
            case "australia": return of("en", Theme.ANIMALS, Theme.WEATHER, Theme.ROAD, Theme.PLACES);
            case "noruega": return of("en,es", Theme.WEATHER, Theme.ANIMALS, Theme.COLORS, Theme.ROAD);
            default: return of("en,es", Theme.values());
        }
    }
}
