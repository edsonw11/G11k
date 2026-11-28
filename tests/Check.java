package com.g11k.corrida.testkit;

import java.util.ArrayList;
import java.util.List;

/** The plain test runner: collects PASS / FAIL lines, prints them and exits with 1 when something failed. */
public final class Check {
    public static final float DT = 1f / 60f;
    private final String suite;
    private final List<String> report = new ArrayList<>();
    private int failures;

    public Check(String suite) {
        this.suite = suite;
    }

    public void ok(boolean ok, String what) {
        if (!ok) failures++;
        report.add((ok ? "PASS " : "FAIL ") + what);
    }

    public void throwsOn(Runnable r, String what) {
        boolean threw = false;
        try {
            r.run();
        } catch (IllegalArgumentException e) {
            threw = true;
        }
        ok(threw, what);
    }

    public void finish() {
        for (String line : report) System.out.println(line);
        if (failures > 0) {
            System.out.println(suite + " FAILED: " + failures);
            System.exit(1);
        }
        System.out.println(suite + " PASSED (" + report.size() + " checks)");
    }
}
