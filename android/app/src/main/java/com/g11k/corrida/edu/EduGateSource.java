package com.g11k.corrida.edu;

import com.g11k.corrida.player.Profile;
import com.g11k.corrida.race.gate.Gate;
import com.g11k.corrida.race.gate.GateSource;
import java.util.Random;

/** The source of one gate: it asks the session for the real question just before the gate comes up, and reports the answer. */
final class EduGateSource implements GateSource {
    private final EduSession session;
    private final Profile profile;
    private final CountryEdu edu;
    private final Domain domain;
    private final Random rnd;
    private Question question;

    EduGateSource(EduSession session, Profile profile, CountryEdu edu, Domain domain, Random rnd) {
        this.session = session;
        this.profile = profile;
        this.edu = edu;
        this.domain = domain;
        this.rnd = rnd;
    }

    /** The first gate content: a preview that leaves the session untouched. */
    Gate provisional(float at, Random previewRnd) {
        question = session.preview(profile, domain, edu, previewRnd);
        return LaneLayout.gate(at, question, profile.answerLanes, previewRnd, this);
    }

    @Override
    public Gate rebuild(Gate old) {
        question = session.next(profile, domain, edu, rnd);
        return LaneLayout.gate(old.at, question, profile.answerLanes, rnd, this);
    }

    @Override
    public void answered(Gate gate, boolean right) {
        if (question != null) session.record(profile, question, right);
    }
}
