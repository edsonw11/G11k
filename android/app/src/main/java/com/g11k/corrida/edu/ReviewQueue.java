package com.g11k.corrida.edu;

import java.util.ArrayList;
import java.util.List;

/** Missed questions: each comes back after a few other questions, in the same session, until it is answered right. */
public final class ReviewQueue {
    /** Questions that must pass before a missed one is asked again. */
    public static final int WAIT = 2;

    private static final class Entry {
        final Question question;
        int wait = WAIT;

        Entry(Question q) {
            question = q;
        }
    }

    private final List<Entry> entries = new ArrayList<>();

    public int size() {
        return entries.size();
    }

    /** A missed question: it waits WAIT questions (asking it again after a wrong retry restarts the wait). */
    public void miss(Question q) {
        for (Entry e : entries) {
            if (e.question.key.equals(q.key)) {
                e.wait = WAIT;
                return;
            }
        }
        entries.add(new Entry(q));
    }

    /** A new question is about to be asked: everyone waits one less. */
    public void tick() {
        for (Entry e : entries) if (e.wait > 0) e.wait--;
    }

    /** The oldest due question of this domain (null for any), removed from the queue, or null. */
    public Question takeDue(Domain domain) {
        for (int i = 0; i < entries.size(); i++) {
            Entry e = entries.get(i);
            if (e.wait == 0 && (domain == null || e.question.domain == domain)) {
                entries.remove(i);
                return e.question;
            }
        }
        return null;
    }
}
