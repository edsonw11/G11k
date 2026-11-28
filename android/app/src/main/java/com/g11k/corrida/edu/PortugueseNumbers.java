package com.g11k.corrida.edu;

/** A number in Portuguese words (0 to 9999), for the voice line of math gates. */
final class PortugueseNumbers {
    private static final String[] UNITS = {"zero", "um", "dois", "três", "quatro", "cinco", "seis", "sete", "oito", "nove", "dez",
        "onze", "doze", "treze", "catorze", "quinze", "dezesseis", "dezessete", "dezoito", "dezenove"};
    private static final String[] TENS = {"", "", "vinte", "trinta", "quarenta", "cinquenta", "sessenta", "setenta", "oitenta", "noventa"};
    private static final String[] HUNDREDS = {"", "cento", "duzentos", "trezentos", "quatrocentos", "quinhentos", "seiscentos",
        "setecentos", "oitocentos", "novecentos"};

    private PortugueseNumbers() {
    }

    static String say(int n) {
        if (n < 0 || n > 9999) throw new IllegalArgumentException("0 to 9999: " + n);
        if (n < 20) return UNITS[n];
        if (n < 100) return TENS[n / 10] + (n % 10 == 0 ? "" : " e " + UNITS[n % 10]);
        if (n == 100) return "cem";
        if (n < 1000) return HUNDREDS[n / 100] + (n % 100 == 0 ? "" : " e " + say(n % 100));
        String thousands = n / 1000 == 1 ? "mil" : UNITS[n / 1000] + " mil";
        int rest = n % 1000;
        if (rest == 0) return thousands;
        return thousands + (rest < 100 || rest % 100 == 0 ? " e " : " ") + say(rest);
    }
}
