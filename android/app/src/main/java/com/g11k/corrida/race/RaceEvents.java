package com.g11k.corrida.race;

/** What the road tells the race: Race reacts (score, sounds, effects). */
interface RaceEvents {
    void onCoin();

    /** A cone or a car was hit. dir is where the thing flew (-1 left, 1 right). */
    void onBump(float dir, boolean car);

    void onRamp();

    void onBoost();

    /** An item box was picked. */
    void onBox();

    void onNearMiss();

    void onOvertake();
}
