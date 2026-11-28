package com.g11k.corrida.edu;

/** Helper of EduWordsTest (same package, so it can reach the package private speller). */
final class PortugueseNumbersCheck {
    private PortugueseNumbersCheck() {
    }

    static boolean ok() {
        return PortugueseNumbers.say(0).equals("zero") && PortugueseNumbers.say(12).equals("doze") && PortugueseNumbers.say(21).equals("vinte e um")
                && PortugueseNumbers.say(100).equals("cem") && PortugueseNumbers.say(145).equals("cento e quarenta e cinco")
                && PortugueseNumbers.say(1000).equals("mil") && PortugueseNumbers.say(2025).equals("dois mil e vinte e cinco");
    }
}
