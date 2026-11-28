package com.g11k.corrida.race.gate;

/** What happened at a gate: the gate and whether the lane was the right answer. */
public final class GateOutcome {
    public final Gate gate;
    public final boolean right;

    public GateOutcome(Gate gate, boolean right) {
        this.gate = gate;
        this.right = right;
    }
}
