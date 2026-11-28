package com.g11k.corrida.edu;

import com.g11k.corrida.player.Profile;
import com.g11k.corrida.testkit.Check;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

/** The question generators: ranges by profile, one right answer, distinct options, the voice line. */
public class EduQuestionsTest {
    static boolean sane(Question q) {
        Set<String> seen = new HashSet<>();
        for (int i = 0; i < q.optionCount(); i++) if (!seen.add(q.option(i))) return false;
        return q.optionCount() == 3 && EduWordsTest.drawable(q.prompt) && seen.stream().allMatch(EduWordsTest::drawable);
    }

    static int parse(String s) {
        return Integer.parseInt(s.trim());
    }

    public static void main(String[] args) {
        Check c = new Check("EduQuestionsTest");
        Random rnd = new Random(5);
        boolean kidOk = true, counted = false, sums = false, kidSane = true, kidVoice = true;
        for (int level = 0; level <= 3; level++) {
            for (int i = 0; i < 300; i++) {
                Question q = MathQuestions.make(Profile.CRIANCA, level, rnd);
                kidSane &= sane(q) && q.domain == Domain.MATH;
                kidVoice &= q.sayLang.equals("pt") && q.sayText.startsWith("o resultado é ");
                for (int o = 0; o < 3; o++) kidOk &= parse(q.option(o)) >= 1 && parse(q.option(o)) <= 10;
                if (q.icon != null) {
                    counted = true;
                    kidOk &= q.iconCount == parse(q.rightAnswer()) && (level > 0 || q.iconCount <= 5);
                } else {
                    sums = true;
                    String[] p = q.prompt.split(" \\+ ");
                    kidOk &= p.length == 2 && parse(p[0]) + parse(p[1]) == parse(q.rightAnswer());
                }
            }
        }
        c.ok(kidOk && counted && sums, "CRIANÇA counts pictures 1 to 10 and adds up to 10");
        c.ok(kidSane && kidVoice, "CRIANÇA questions have 3 distinct options and a Portuguese voice line");

        boolean youngOk = true, youngTimes = false;
        for (int level = 0; level <= 3; level++) {
            for (int i = 0; i < 400; i++) {
                Question q = MathQuestions.make(Profile.JOVEM, level, rnd);
                youngOk &= sane(q);
                String[] t = q.prompt.split(" ");
                int a = parse(t[0]), b = parse(t[2]);
                int r = t[1].equals("+") ? a + b : t[1].equals("-") ? a - b : a * b;
                youngOk &= t[1].equals("+") || t[1].equals("-") || t[1].equals("x");
                youngOk &= r == parse(q.rightAnswer()) && r >= 0;
                if (t[1].equals("x")) {
                    youngTimes = true;
                    youngOk &= level == 3 && a <= 10 && b <= 10;
                } else {
                    youngOk &= a <= (level == 0 ? 20 : level == 1 ? 50 : 100);
                }
            }
        }
        c.ok(youngOk && youngTimes, "JOVEM adds and subtracts up to 100 and multiplies only at level 3");

        boolean adultOk = true, div = false, two = false;
        for (int level = 0; level <= 3; level++) {
            for (int i = 0; i < 400; i++) {
                Question q = MathQuestions.make(Profile.ADULTO, level, rnd);
                adultOk &= sane(q);
                String[] t = q.prompt.split(" ");
                int r;
                if (t.length == 3) {
                    int a = parse(t[0]), b = parse(t[2]);
                    if (t[1].equals(":")) {
                        div = true;
                        adultOk &= a % b == 0;
                        r = a / b;
                    } else {
                        adultOk &= t[1].equals("x");
                        r = a * b;
                    }
                } else {
                    two = true;
                    int a = parse(t[0]), b = parse(t[2]), d = parse(t[4]);
                    int first = t[1].equals("x") ? a * b : t[1].equals("+") ? a + b : a - b;
                    r = t[3].equals("+") ? first + d : first - d;
                }
                adultOk &= r == parse(q.rightAnswer());
            }
        }
        c.ok(adultOk && div && two, "ADULTO multiplies, divides exactly and does two step sums");

        // vocabulary
        boolean vocabOk = true, kidPics = true, voice = true, kidTwo = true;
        for (String id : new String[]{"brasil", "eua", "mexico", "japao", "atlantida"}) {
            CountryEdu e = CountryEdu.forCountry(id);
            for (Profile p : new Profile[]{Profile.CRIANCA, Profile.JOVEM, Profile.ADULTO}) {
                for (int level = 0; level <= 3; level++) {
                    for (int i = 0; i < 100; i++) {
                        Question q = VocabQuestions.make(p, level, e, rnd);
                        vocabOk &= sane(q) && q.domain == Domain.VOCAB && e.langs.contains(q.sayLang);
                        voice &= q.sayText.equalsIgnoreCase(q.rightAnswer());
                        if (p == Profile.CRIANCA) kidPics &= q.icon != null || EduWordsTest.drawable(q.prompt) && Character.isDigit(q.prompt.charAt(0));
                        else kidPics &= q.icon == null;
                        Question cut = q.withOptions(2, rnd);
                        kidTwo &= cut.optionCount() == 2 && cut.rightAnswer().equals(q.rightAnswer());
                    }
                }
            }
        }
        c.ok(vocabOk, "vocabulary questions are sane and use the country's languages");
        c.ok(voice, "the voice says the right word in its language");
        c.ok(kidPics, "CRIANÇA gets a picture or a digit, the others the Portuguese word");
        c.ok(kidTwo, "cutting to 2 lanes keeps the right answer");
        boolean spanish = false, english = false;
        for (int i = 0; i < 200; i++) {
            String l = VocabQuestions.make(Profile.JOVEM, 1, CountryEdu.forCountry("italia"), rnd).sayLang;
            spanish |= l.equals("es");
            english |= l.equals("en");
        }
        c.ok(spanish && english, "Itália alternates English and Spanish");
        Question a = MathQuestions.make(Profile.ADULTO, 1, new Random(9)), b = MathQuestions.make(Profile.ADULTO, 1, new Random(9));
        c.ok(a.key.equals(b.key), "the same seed gives the same question");
        c.throwsOn(() -> new Question("k", Domain.MATH, "1", null, 1, new String[]{"1", "2"}, 2, "pt", "x"), "the right option must exist");
        c.finish();
    }
}
