package com.g11k.corrida.race;

import com.g11k.corrida.car.CarSpec;
import com.g11k.corrida.car.Crew;
import com.g11k.corrida.player.Profile;
import com.g11k.corrida.race.gate.Gate;
import com.g11k.corrida.race.gate.GateOutcome;
import com.g11k.corrida.race.gate.GatePlan;
import com.g11k.corrida.race.gate.GateRunner;
import com.g11k.corrida.race.power.Power;
import com.g11k.corrida.race.power.Powers;
import com.g11k.corrida.track.Landmark;
import com.g11k.corrida.track.TrackSpec;
import com.g11k.corrida.track.Weather;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * One race on one track: COUNTDOWN (3-2-1), RACING until the finish line, then FINISHED while the car rolls to a stop.
 * There is no game over: bumps only cost speed. Composes the parts (car, speed steps, weather, lights, traffic, gates,
 * powers) and reacts to what happens on the road. No Android classes here.
 */
public final class Race implements RaceEvents {
    public static final float HINT_TIME = 3.5f;
    /** Below this speed nothing counts as clean driving or as a near miss. */
    static final float MIN_CLEAN_SPEED = 1500f;
    /** How hard the car brakes for the stop after the finish (G12k school stop). */
    static final float STOP_BRAKE = 4200f;
    /** A wrong answer keeps this much of the speed. */
    static final float WRONG_ANSWER_SPEED = 0.85f;
    public static final int RIGHT_ANSWER_COINS = 3;
    public static final float TUTORIAL_QUIET = 20f, KICK_TIME = 0.7f, PITCH_KICK = 0.25f, CRASH_TIME = 1.4f;

    public final RaceSetup setup;
    public final Track track;
    public final Crew crew;
    public final PlayerCar car;
    public final SpeedSteps steps = new SpeedSteps();
    public final WeatherCursor weather;
    public final Headlights lights;
    public final Traffic traffic;
    public final Rivals rivals;
    public final GateRunner gates;
    public final Powers powers = new Powers();
    public final Banners banners = new Banners();
    public final Particles fx;
    public final RaceStats stats = new RaceStats();
    public final SoundQueue sounds = new SoundQueue();
    public final Countdown countdown = new Countdown();
    private final ItemContacts contacts = new ItemContacts();
    private final LandmarkSpotter spotter;
    private final List<String[]> voice = new ArrayList<>();
    private final Random rnd;

    private GhostSource ghost;
    private boolean tutorial;
    private float pitchKick;

    private RaceState state = RaceState.COUNTDOWN;
    private FinishStats result;
    /** Seconds since the race was created (drives the animations). */
    public float clock;
    public float shake, skyOffset, hintTime = HINT_TIME, finishedFor;
    /** Seconds left of the crash markers (red frame, blinking car); crashByCar says what was hit. */
    public float crashTime;
    public boolean crashByCar;

    /** A race without questions. */
    public Race(TrackSpec spec, CarSpec carSpec, Crew crew, long seed) {
        this(new RaceSetup(spec, carSpec, crew, Profile.SO_CORRER, GatePlan.NONE, seed));
    }

    public Race(RaceSetup setup) {
        this.setup = setup;
        this.track = TrackBuilder.build(setup.track);
        this.crew = setup.crew;
        this.rnd = new Random(setup.seed);
        this.car = new PlayerCar(setup.car);
        this.weather = new WeatherCursor(track.sections);
        this.lights = new Headlights(track.zones);
        this.traffic = new Traffic(track, rnd);
        this.rivals = new Rivals(setup.car.maxSpeed);
        rivals.enter(traffic, car.playerZ(), 0);
        traffic.populate();
        this.fx = new Particles(rnd);
        this.spotter = new LandmarkSpotter(setup.track.landmarks, track.finishSeg);
        this.gates = planGates(setup);
        this.ghost = setup.ghost;
        if (setup.tutorial) setTutorial(true);
    }

    /** Asks the plan for the gates (none for SÓ CORRER) and drops the ones that would stand in a tunnel. */
    private GateRunner planGates(RaceSetup s) {
        List<Gate> kept = new ArrayList<>();
        List<Integer> segs = new ArrayList<>();
        if (s.profile.questions) {
            for (Gate g : s.gates.plan(s.track, s.profile, s.seed)) {
                int seg = Math.round(g.at * track.finishSeg);
                if (track.get(seg).tunnel) continue;
                kept.add(g);
                segs.add(seg);
            }
        }
        int[] at = new int[segs.size()];
        for (int i = 0; i < at.length; i++) at[i] = segs.get(i);
        return new GateRunner(kept, at);
    }

    public RaceState state() {
        return state;
    }

    /** Null until the finish line. */
    public FinishStats result() {
        return result;
    }

    /** 0 at the start line, 1 at the finish line. */
    public float progress() {
        float start = track.startSeg * Road.SEG, end = track.finishZ();
        return Math.max(0f, Math.min(1f, (car.playerZ() - start) / (end - start)));
    }

    /** Engine pitch for the sound: grows with the speed and the speed steps, with a short rise on every new step. */
    public float engineRate() {
        float k = Math.min(1.3f, car.speed / car.spec.boostSpeed);
        return 0.7f + 0.9f * k + 0.03f * steps.level() + PITCH_KICK * stepKick();
    }

    /** 1 right after a new speed step, falling to 0 in KICK_TIME seconds (pitch and speed lines use it). */
    public float stepKick() {
        return pitchKick / KICK_TIME;
    }

    /**
     * The tutorial flag (first race of the first country): no traffic for the first TUTORIAL_QUIET seconds, the lane arrows
     * stay that long, and the rivals join when the quiet time ends. Call it before GO.
     */
    public void setTutorial(boolean on) {
        tutorial = on;
        if (!on) return;
        traffic.quietUntil(TUTORIAL_QUIET);
        rivals.leave(traffic);
        hintTime = TUTORIAL_QUIET;
    }

    public boolean tutorial() {
        return tutorial;
    }

    /** A ghost to draw and race against, or null. */
    public void setGhost(GhostSource g) {
        ghost = g;
    }

    public GhostSource ghost() {
        return ghost;
    }

    /** 1 is first: 1 plus the rivals ahead. */
    public int position() {
        return rivals.position(car.playerZ());
    }

    /** Lane change from the player: -1 left, 1 right. */
    public void steer(int dir) {
        if (state == RaceState.FINISHED || dir == 0) return;
        if (car.steer(dir)) sounds.add(Sfx.WHOOSH);
    }

    /** A tap on the light bulb button. Returns true when it took the tap. */
    public boolean tapBulb() {
        if (state == RaceState.FINISHED || !lights.tapBulb()) return false;
        sounds.add(Sfx.GREEN);
        fx.sparkles(12);
        banners.show("FARÓIS!");
        int from = track.segIndex(car.playerZ()) + 12, lane0 = rnd.nextInt(3); // coins appear in the bright light
        for (int k = 0; k < 9; k++) {
            int sg = from + k * 3;
            if (sg >= track.finishSeg - 30) break;
            track.get(sg).items.add(new Item(ItemKind.COIN, Road.LANES[(lane0 + k / 3) % 3], 0, null, null));
            stats.litCoins++;
        }
        return true;
    }

    /** The next {lang, text} to say aloud (landmark names, gate answers), or null. */
    public String[] takeVoice() {
        return voice.isEmpty() ? null : voice.remove(0);
    }

    /** Validation shortcut (dev build): jumps to a fraction of the race. */
    public void devSkipTo(float fraction) {
        if (state != RaceState.RACING) return;
        float target = track.startSeg * Road.SEG + fraction * (track.finishZ() - track.startSeg * Road.SEG);
        car.z = Math.max(car.z, target - Road.PLAYER_Z);
        traffic.clear();
    }

    public void update(float dt) {
        clock += dt;
        shake = Math.max(0, shake - dt);
        banners.update(dt);
        crashTime = Math.max(0, crashTime - dt);
        pitchKick = Math.max(0, pitchKick - dt);
        if (state == RaceState.COUNTDOWN) {
            int n = countdown.update(dt);
            if (n > 0) sounds.add(Sfx.BEEP);
            if (n == Countdown.GO) {
                state = RaceState.RACING;
                banners.show("JÁ!");
                sounds.add(Sfx.GO);
            }
            weather.update(dt, car.playerZ() / Road.SEG);
            fx.update(dt);
            return;
        }
        if (state == RaceState.RACING) {
            stats.time += dt;
            hintTime -= dt;
            if (tutorial && !rivals.active() && stats.time >= TUTORIAL_QUIET) rivals.enter(traffic, car.playerZ(), 0);
        } else {
            finishedFor += dt;
        }
        drive(dt);
    }

    private void drive(float dt) {
        car.spinTime -= dt;
        car.boostTime -= dt;
        powers.update(dt);
        float target = car.targetSpeed(steps.multiplier());
        float stopAt = track.stopSeg * Road.SEG;
        if (state == RaceState.FINISHED) {
            float dist = stopAt - car.playerZ();
            target = Math.min(target, dist <= 0 ? 0 : (float) Math.sqrt(2 * STOP_BRAKE * dist));
        }
        car.drive(dt, target);
        if (state == RaceState.FINISHED && car.playerZ() > stopAt) car.z = stopAt - Road.PLAYER_Z;
        float pz = car.playerZ(), pseg = pz / Road.SEG;

        Weather w = weather.update(dt, pseg);
        if (w != null) banners.show(w.bannerPt);
        lights.update(dt, pseg);
        if (state == RaceState.RACING && steps.update(dt, !car.spinning() && car.speed >= MIN_CLEAN_SPEED)) {
            banners.show("MAIS RÁPIDO!");
            pitchKick = KICK_TIME;
            sounds.add(Sfx.DASH);
        }
        if (car.updateBody(dt, grip())) {
            shake = Math.max(shake, 0.1f);
            if (weather.amount(Weather.RAIN) > 0.5f) fx.splash(5);
        }
        Segment here = track.get(track.segIndex(pz));
        skyOffset += here.curve * car.speed / car.spec.maxSpeed * dt * 0.02f;
        contacts.check(here, car, this, powers.magnet() ? Powers.MAGNET_REACH : Road.PICK);
        contacts.near(here, car, this);
        if (state == RaceState.RACING) traffic.spawn(dt, pz, progress(), stats.time);
        rivals.update(stats.time);
        traffic.update(dt, car, this);
        announcePlace(pz);
        fx.update(dt);
        Landmark l = spotter.update(pseg);
        if (l != null) {
            banners.show(l.name.pt + "!");
            voice.add(new String[]{"pt", l.name.pt});
        }
        if (state == RaceState.RACING) answer(gates.update(pseg, car.lane));
        if (state == RaceState.RACING && pz >= track.finishZ()) finish();
    }

    /** The car's grip now: the weather's, softened or hardened by the car. */
    float grip() {
        return 1f - (1f - weather.grip()) / car.spec.grip;
    }

    /** A banner when the player passes a rival (and when it takes the lead). */
    private void announcePlace(float pz) {
        TrafficCar who = rivals.justPassed(pz);
        if (who == null || state != RaceState.RACING) return;
        sounds.add(Sfx.GREEN);
        banners.show(rivals.place() == 1 ? "PRIMEIRO!" : "PASSOU " + who.name + "!");
    }

    private void answer(GateOutcome o) {
        if (o == null) return;
        if (o.right) {
            car.boost();
            stats.coins += RIGHT_ANSWER_COINS;
            fx.sparkles(10);
            sounds.add(Sfx.COIN);
            sounds.add(Sfx.DASH);
            banners.show("CERTO!");
        } else {
            car.speed *= WRONG_ANSWER_SPEED;
            sounds.add(Sfx.BEEP);
            banners.show("QUASE!");
        }
        voice.add(new String[]{o.gate.sayLang, o.gate.sayText});
    }

    private void finish() {
        state = RaceState.FINISHED;
        result = new FinishStats(stats, steps.maxLevel(), gates.rightAnswers(), position(), rivals.count());
        banners.show("CHEGADA!");
        sounds.add(Sfx.HOORAY);
    }

    // ------------------------------------------------------------------ what happens on the road

    @Override
    public void onCoin() {
        stats.coins++;
        sounds.add(Sfx.COIN);
        fx.sparkles(4);
    }

    @Override
    public void onBump(float dir, boolean byCar) {
        if (car.spinning()) return;
        if (powers.absorbBump()) {
            sounds.add(Sfx.BOING);
            banners.show("ESCUDO!");
            fx.sparkles(8);
            return;
        }
        stats.hits++;
        steps.bump();
        car.spin();
        shake = 0.3f;
        crashTime = CRASH_TIME;
        crashByCar = byCar;
        banners.urgent(byCar ? "BATEU NO CARRO!" : "BATEU NO CONE!");
        sounds.add(Sfx.SKID);
        sounds.add(Sfx.BUMP);
        if (byCar) sounds.add(Sfx.HONK);
        else fx.cone(dir);
    }

    @Override
    public void onRamp() {
        sounds.add(Sfx.BOING);
    }

    @Override
    public void onBoost() {
        sounds.add(Sfx.DASH);
    }

    @Override
    public void onBox() {
        Power p = powers.pick(rnd);
        powers.activate(p);
        if (p == Power.TURBO) car.boost();
        banners.show(p.bannerPt);
        sounds.add(Sfx.GREEN);
        fx.sparkles(8);
    }

    @Override
    public void onNearMiss() {
        stats.nearMisses++;
        stats.coins++;
        sounds.add(Sfx.COIN);
        fx.sparkles(5);
        fx.plusOne(car.x);
    }

    @Override
    public void onOvertake() {
        stats.overtakes++;
        if (stats.overtakes % 10 == 0) banners.show("PASSOU " + stats.overtakes + " CARROS!");
    }

    /** Test and tool hook: puts an item in a lane at a segment (the builder does it for the real track). */
    public void placeItem(int seg, ItemKind kind, int lane) {
        track.get(seg).items.add(new Item(kind, Road.LANES[lane], 0, null, null));
    }
}
