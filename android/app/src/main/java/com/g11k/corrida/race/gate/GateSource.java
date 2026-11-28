package com.g11k.corrida.race.gate;

/**
 * Lets a plan make a gate at the last moment, with what it learned from the previous answers (adaptive difficulty,
 * missed questions coming back). The runner calls answered() when a gate is crossed and rebuild() for the next one.
 */
public interface GateSource {
    /** The player crossed gate in a lane: right or wrong. */
    void answered(Gate gate, boolean right);

    /** A new gate at the same place (old.at) to replace one that was planned earlier and is still ahead. */
    Gate rebuild(Gate old);
}
