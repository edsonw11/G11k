package com.g11k.corrida.race;

import com.g11k.corrida.car.CarSpec;

/** The player's car: position along the road, speed, lane, jumps, spins after a bump and boosts. */
public final class PlayerCar {
    public static final float SPIN_TIME = 0.9f, SPIN_SPEED = 0.45f, BOOST_TIME = 1.6f;
    public static final float JUMP_SPEED = 165f, GRAVITY = 320f;

    public final CarSpec spec;
    /** Camera z; the car itself is Road.PLAYER_Z further. */
    public float z;
    public float speed, x, jumpY, jumpVy, spinTime, boostTime;
    public int lane = 1;

    PlayerCar(CarSpec spec) {
        this.spec = spec;
    }

    public float playerZ() {
        return z + Road.PLAYER_Z;
    }

    /** One lane left (-1) or right (1). Returns true when the lane changed. */
    boolean steer(int dir) {
        int next = Math.max(0, Math.min(2, lane + dir));
        if (next == lane) return false;
        lane = next;
        return true;
    }

    /** The speed the car wants: top speed times the speed steps, faster while boosting, slow while spinning. */
    float targetSpeed(float stepMultiplier) {
        float t = boostTime > 0 ? spec.boostSpeed * (1f + 0.5f * (stepMultiplier - 1f)) : spec.maxSpeed * stepMultiplier;
        return spinTime > 0 ? t * SPIN_SPEED : t;
    }

    void drive(float dt, float target) {
        if (speed < target) speed = Math.min(target, speed + spec.accel * dt);
        else speed = Math.max(target, speed - spec.brake * dt);
        z += speed * dt;
    }

    /** Slides toward the lane and moves the jump. Returns true on the frame the wheels touch the road again. */
    boolean updateBody(float dt, float grip) {
        float step = spec.steerRate * dt * grip;
        x += Math.max(-step, Math.min(step, Road.LANES[lane] - x));
        if (jumpY > 0 || jumpVy > 0) {
            jumpVy -= GRAVITY * dt;
            jumpY += jumpVy * dt;
            if (jumpY <= 0) {
                jumpY = 0;
                jumpVy = 0;
                return true;
            }
        }
        return false;
    }

    void jump() {
        jumpVy = JUMP_SPEED;
        jumpY = 0.1f;
    }

    void boost() {
        boostTime = BOOST_TIME;
    }

    void spin() {
        spinTime = SPIN_TIME;
    }

    public boolean spinning() {
        return spinTime > 0;
    }

    public boolean boosting() {
        return boostTime > 0;
    }

    public boolean airborne() {
        return jumpY > 4;
    }
}
