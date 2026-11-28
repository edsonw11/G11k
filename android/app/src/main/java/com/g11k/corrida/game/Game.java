package com.g11k.corrida.game;

import com.g11k.corrida.car.CarSpec;
import com.g11k.corrida.car.Crew;
import com.g11k.corrida.input.LaneInput;
import com.g11k.corrida.player.Profile;
import com.g11k.corrida.progress.CarCatalog;
import com.g11k.corrida.progress.CarColors;
import com.g11k.corrida.progress.CarUnlocks;
import com.g11k.corrida.progress.Garage;
import com.g11k.corrida.progress.Progress;
import com.g11k.corrida.progress.ProgressStore;
import com.g11k.corrida.progress.RaceOutcome;
import com.g11k.corrida.progress.RaceReward;
import com.g11k.corrida.progress.SaveKeeper;
import com.g11k.corrida.progress.Tutorial;
import com.g11k.corrida.race.GhostSource;
import com.g11k.corrida.race.FinishStats;
import com.g11k.corrida.race.Race;
import com.g11k.corrida.race.RaceSetup;
import com.g11k.corrida.race.RaceState;
import com.g11k.corrida.race.Sfx;
import com.g11k.corrida.race.gate.GatePlan;
import com.g11k.corrida.race.ItemKind;
import com.g11k.corrida.race.PlayerCar;
import com.g11k.corrida.race.power.Power;
import com.g11k.corrida.track.Countries;
import com.g11k.corrida.track.TrackSpec;
import java.util.ArrayList;
import java.util.List;

/**
 * The app flow: TITLE -> WORLD MAP -> RACE (3-2-1, driving, finish line) -> RESULT -> the next race at once. Routes
 * touches, collects the sounds and the words to say, keeps the progress and saves it. The android layer gives the
 * store and persists hd, muted and the profile. Portrait: the screen is Layout.VIEW_W wide and viewH tall. No Android
 * classes here.
 */
public final class Game {
    /** Seconds after the finish line before the finish panel shows. */
    public static final float RESULT_DELAY = 1.5f;
    public static final float DEV_SKIP_TO = 0.95f;

    public Screen screen = Screen.TITLE;
    public int viewW = Layout.VIEW_W, viewH = 360, safeTop;
    public Profile profile = Profile.CRIANCA;
    public boolean hd, muted, dev;
    public float time, screenTime;
    public boolean newRecord;
    /** The best time of the country on screen (a copy of the progress, for the renderers). */
    public final BestTime best = new BestTime();
    public final LaneInput input = new LaneInput();
    /** Filled during update; the loop plays and clears them. */
    public final List<Integer> sounds = new ArrayList<>();
    /** {lang, text} pairs to say aloud; the loop says and clears them. */
    public final List<String[]> voice = new ArrayList<>();

    private final TrackSpec fixedTrack;
    private final Crew crew;
    private final ExitConfirm exit = new ExitConfirm();
    private final GhostTracker ghost = new GhostTracker();
    private final DevMenu devMenu = new DevMenu();
    private CarCatalog catalog;
    private GatePlan gatePlan = GatePlan.NONE;
    private Progress progress = new Progress(countryIds());
    private SaveKeeper keeper;
    private RaceReward reward;
    private boolean tutorial;
    private int selected;
    private long races;
    private Race race;
    // dev build only: what the dev menu forces on the race on screen (all cleared by select and by leaving the dev flow)
    private boolean fromDev, devBoxes, devPowerGiven;
    private TrackSpec devTrack;
    private GatePlan devGates;
    private Power devPower;
    private Profile savedProfile;
    private int savedSelected;

    public Game() {
        this(null, CarCatalog.PICKUP_ONLY, Crew.DAD_AND_SON);
    }

    /** A game locked on one country and one car (tests, tools). */
    public Game(TrackSpec trackSpec, CarSpec carSpec, Crew crew) {
        this(trackSpec, CarCatalog.fixed(carSpec), crew);
    }

    private Game(TrackSpec fixedTrack, CarCatalog catalog, Crew crew) {
        this.fixedTrack = fixedTrack;
        this.catalog = catalog;
        this.crew = crew;
        if (fixedTrack != null) selected = Math.max(0, Countries.indexOf(fixedTrack));
        newRace();
    }

    private static List<String> countryIds() {
        List<String> ids = new ArrayList<>();
        for (TrackSpec s : Countries.ALL) ids.add(s.id);
        return ids;
    }

    // ------------------------------------------------------------------ what the renderers and the wiring read

    /** The race on screen (on the title and the map it waits, still, behind the menu). */
    public Race race() {
        return race;
    }

    /** The country on screen (the selected one). */
    public TrackSpec trackSpec() {
        if (devTrack != null) return devTrack;
        return fixedTrack != null ? fixedTrack : Countries.ALL.get(selected);
    }

    public int selectedIndex() {
        return selected;
    }

    public Progress progress() {
        return progress;
    }

    /** The "leave the race?" question (the renderer draws it, the race stands still while it shows). */
    public ExitConfirm exit() {
        return exit;
    }

    /** True when the house chip shows and the back key asks: the race is on screen and not yet over. */
    public boolean exitAvailable() {
        return screen == Screen.RACE && race.state() != RaceState.FINISHED;
    }

    /** What the last race gave (stars, coins, record, new cars), or null before the first finish. */
    public RaceReward reward() {
        return reward;
    }

    /** The first race of the first country: no traffic for Tutorial.TRAFFIC_FREE_SECONDS and lane arrows. The race reads it. */
    public boolean tutorial() {
        return tutorial;
    }

    /** True while a ghost of the best run of this country is shown (during the race only). */
    public boolean ghostVisible() {
        return screen == Screen.RACE && ghost.hasReplay() && race.state() == RaceState.RACING;
    }

    /** The ghost's lane position (the car's x unit) at this moment of the race. */
    public float ghostX() {
        return ghost.replayX(race.stats.time);
    }

    /** The palette index of the selected car. */
    public int carColor() {
        return progress.garage.color();
    }

    public String carId() {
        return progress.selectedCar();
    }

    public CarSpec carSpec(String id) {
        CarSpec s = catalog.byId(id);
        return s != null ? s : CarSpec.PICKUP;
    }

    public boolean hasNextCountry() {
        return fixedTrack == null && selected + 1 < Countries.ALL.size();
    }

    // ------------------------------------------------------------------ setup

    /** The question maker (the edu package plugs in here). */
    public void setGatePlan(GatePlan plan) {
        gatePlan = plan;
        newRace();
    }

    /** The cars by id (the car package plugs in here). */
    public void setCarCatalog(CarCatalog cars) {
        catalog = cars;
        newRace();
    }

    /** Loads the saved progress from the store and saves to it from now on. */
    public void attachStore(ProgressStore store) {
        keeper = new SaveKeeper(store);
        progress = keeper.load(countryIds());
        selected = fixedTrack != null ? selected : progress.suggestedIndex();
        newRace();
    }

    /** Carries over the best time of an older version (Brasil only). */
    public void importLegacyBest(float seconds) {
        if (progress.offerBestTime(Countries.first().id, seconds)) saveNow();
        best.set(progress.bestTime(trackSpec().id));
    }

    /** Writes the progress when it changed (after a race, a purchase, and when the app pauses). */
    public void saveNow() {
        if (keeper != null) keeper.save(progress);
    }

    private CarSpec chosenCar() {
        CarSpec spec = carSpec(carId());
        return crew.fits(spec) ? spec : CarSpec.PICKUP;
    }

    private void newRace() {
        TrackSpec track = trackSpec();
        tutorial = Tutorial.active(progress, selected);
        ghost.begin(progress.ghost(track.id));
        GhostSource pacer = ghost.hasReplay() ? ghost::replayX : null; // the best run of this country, as a lane pacer
        race = new Race(new RaceSetup(track, chosenCar(), crew, profile, devGates != null ? devGates : gatePlan,
                track.seed * 31 + races++, tutorial, pacer));
        devPowerGiven = false;
        if (devBoxes) dropBoxes();
        best.set(progress.bestTime(track.id));
        newRecord = false;
        reward = null;
        exit.close();
    }

    private void select(int index) {
        selected = index;
        clearDevForce();
        newRace();
    }

    private void go(Screen s) {
        screen = s;
        screenTime = 0;
    }

    private void sound(int id) {
        if (!muted) sounds.add(id);
    }

    private void startRace() {
        if (race.state() != RaceState.COUNTDOWN || race.clock > 0) newRace();
        input.release();
        go(Screen.RACE);
        if (!muted) voice.add(new String[]{"pt", trackSpec().name.pt});
    }

    // ------------------------------------------------------------------ the loop

    public void update(float dt) {
        time += dt;
        screenTime += dt;
        if (screen == Screen.RACE && exit.frozen()) {
            exit.update(dt); // the race stands still: the question or the one second grace
            return;
        }
        if (screen == Screen.TITLE || screen == Screen.MAP || screen == Screen.GARAGE) return;
        if (screen == Screen.RACE) race.steer(input.update(dt));
        race.update(dt);
        giveDevPower();
        if (screen == Screen.RACE && race.state() == RaceState.RACING) ghost.sample(race.stats.time, race.car.x);
        if (muted) {
            race.sounds.drainTo(new ArrayList<>());
            while (race.takeVoice() != null) continue;
        } else {
            race.sounds.drainTo(sounds);
            for (String[] v = race.takeVoice(); v != null; v = race.takeVoice()) voice.add(v);
        }
        if (screen == Screen.RACE && race.state() == RaceState.FINISHED && race.finishedFor >= RESULT_DELAY) finishRace();
    }

    private void finishRace() {
        FinishStats r = race.result();
        RaceOutcome outcome = new RaceOutcome(r.time, r.overtakes, r.nearMisses, r.rightAnswers, race.gates.count(), r.coins);
        reward = progress.record(trackSpec().id, outcome, ghost.recorded());
        newRecord = reward.newRecord;
        best.set(progress.bestTime(trackSpec().id));
        saveNow();
        go(Screen.RESULT);
    }

    // ------------------------------------------------------------------ touch

    public void onDown(float x, float y) {
        if (devMenu.isOpen()) {
            devDown(x, y);
            return;
        }
        switch (screen) {
            case TITLE:
                titleDown(x, y);
                break;
            case MAP:
                mapDown(x, y);
                break;
            case GARAGE:
                garageDown(x, y);
                break;
            case RACE:
                raceDown(x, y);
                break;
            default:
                resultDown(x, y);
                break;
        }
    }

    private void titleDown(float x, float y) {
        if (Layout.inside(Layout.hdChip(safeTop), x, y)) {
            hd = !hd;
            sound(Sfx.BUTTON);
        } else if (Layout.inside(Layout.profileChip(viewW, safeTop), x, y)) {
            profile = profile.next();
            sound(Sfx.BUTTON);
            newRace();
        } else if (Layout.inside(Layout.muteChip(viewW, safeTop), x, y)) {
            muted = !muted;
            if (!muted) sounds.add(Sfx.BUTTON);
        } else if (Layout.inside(Layout.playButton(viewW, viewH), x, y)) {
            sound(Sfx.BUTTON);
            go(Screen.MAP);
        } else if (Layout.inside(Layout.garageButton(viewW, viewH), x, y)) {
            sound(Sfx.BUTTON);
            go(Screen.GARAGE);
        } else if (dev && Layout.inside(Layout.devChip(viewH), x, y)) {
            sound(Sfx.BUTTON);
            devMenu.open();
        }
    }

    private void mapDown(float x, float y) {
        if (Layout.inside(Layout.backChip(safeTop), x, y)) {
            back();
        } else if (Layout.inside(Layout.mapPlay(viewW, viewH), x, y)) {
            sound(Sfx.BUTTON);
            startRace();
        } else {
            for (int i = 0; i < Countries.ALL.size(); i++) {
                if (!Layout.inside(Layout.mapCell(i, viewW, safeTop), x, y)) continue;
                if (!progress.unlocked(i)) {
                    sound(Sfx.BEEP);
                    return;
                }
                sound(Sfx.BUTTON);
                if (i != selected) select(i);
                startRace();
                return;
            }
        }
    }

    private void garageDown(float x, float y) {
        if (Layout.inside(Layout.backChip(safeTop), x, y)) {
            back();
            return;
        }
        Garage g = progress.garage;
        for (int i = 0; i < CarUnlocks.IDS.size(); i++) {
            if (!Layout.inside(Layout.garageCar(i, viewW, safeTop), x, y)) continue;
            sound(g.selectCar(CarUnlocks.IDS.get(i), progress.totalStars()) ? Sfx.BUTTON : Sfx.BEEP);
            saveNow();
            return;
        }
        for (int i = 0; i < CarColors.COUNT; i++) {
            if (!Layout.inside(Layout.garageColor(i, viewW, safeTop), x, y)) continue;
            Garage.ColorTap tap = g.tapColor(g.car(), i, progress.wallet);
            sound(tap == Garage.ColorTap.BOUGHT ? Sfx.COIN : tap == Garage.ColorTap.SELECTED ? Sfx.BUTTON : Sfx.BEEP);
            saveNow();
            return;
        }
    }

    private void raceDown(float x, float y) {
        if (exit.frozen()) {
            exitDown(x, y);
        } else if (exitAvailable() && Layout.inside(Layout.exitChipHit(safeTop), x, y)) {
            sound(Sfx.BUTTON);
            askToLeave();
        } else if (dev && Layout.inside(Layout.devSkip(viewW, safeTop), x, y)) {
            race.devSkipTo(DEV_SKIP_TO);
        } else if (race.lights.bulbShowing() && Layout.onBulb(x, y, viewW, safeTop)) {
            race.tapBulb();
        } else {
            race.steer(input.press(x, viewW));
        }
    }

    private void askToLeave() {
        input.release();
        exit.open();
    }

    private void exitDown(float x, float y) {
        ExitConfirm.Choice choice = exit.tap(x, y, viewW, viewH);
        if (choice == ExitConfirm.Choice.LEAVE) {
            sound(Sfx.BUTTON);
            leaveRace();
        } else if (choice == ExitConfirm.Choice.CONTINUE) {
            sound(Sfx.BUTTON);
            exit.continueRace();
        }
    }

    /** SAIR: the race is thrown away (no stars, no coins, no record) and the world map shows. */
    private void leaveRace() {
        exit.close();
        input.release();
        if (fromDev) {
            endDev();
            return;
        }
        newRace();
        go(Screen.MAP);
    }

    private void resultDown(float x, float y) {
        if (screenTime <= 0.4f) return;
        if (Layout.inside(Layout.againButton(viewW, viewH), x, y)) {
            sound(Sfx.BUTTON);
            newRace();
            startRace();
        } else if (Layout.inside(Layout.nextButton(viewW, viewH), x, y)) {
            sound(Sfx.BUTTON);
            if (hasNextCountry() && progress.unlocked(selected + 1)) {
                select(selected + 1);
                startRace();
            } else {
                select(progress.suggestedIndex());
                go(Screen.MAP);
            }
        }
    }

    /** A finger moved: a sideways drag changes lane. */
    public void onMove(float x, float y) {
        if (screen == Screen.RACE && !exit.frozen()) race.steer(input.move(x));
    }

    public void onUp() {
        input.release();
    }

    /** The back key. Returns true when the app should close (on the title). */
    public boolean back() {
        if (devMenu.isOpen()) {
            devMenu.back();
            return false;
        }
        if (screen == Screen.TITLE) {
            saveNow();
            return true;
        }
        if (exitAvailable()) { // the back key during a race: ask, and a second press means CONTINUAR
            if (exit.asking()) exit.continueRace();
            else if (!exit.frozen()) askToLeave();
            return false;
        }
        if (fromDev) {
            endDev();
            return false;
        }
        boolean toTitle = screen == Screen.MAP || screen == Screen.GARAGE;
        newRace(); // a new car or color, or a finished race: the waiting race is rebuilt
        go(toTitle ? Screen.TITLE : Screen.MAP);
        return false;
    }

    public boolean engineOn() {
        return !muted && !exit.frozen() && (screen == Screen.RACE || screen == Screen.RESULT);
    }

    public float engineRate() {
        return race.engineRate();
    }

    public boolean musicOn() {
        return !muted && !exit.frozen() && screen == Screen.RACE && race.state() != RaceState.COUNTDOWN;
    }

    /** Pixels per game pixel: 1 in the 16 bit look, 2 in the 32 bit look, 4 on the title close up. */
    public int detail() {
        if (!hd) return 1;
        return screen == Screen.TITLE ? 4 : 2;
    }

    // ------------------------------------------------------------------ dev build: the validation menu

    /** The dev menu state (the renderer draws it; it is only ever open when dev is true). */
    public DevMenu devMenu() {
        return devMenu;
    }

    private void devDown(float x, float y) {
        DevMenu.Item item = devMenu.tap(x, y, viewW, viewH, safeTop);
        if (item == null) return;
        sound(Sfx.BUTTON);
        switch (item.action) {
            case COUNTRY:
                devStartRace(item.arg, null);
                break;
            case WEATHER:
                devStartRace(selected, DevLeg.values()[item.arg]);
                break;
            case SCREEN:
                devScreen(DevMenu.Target.values()[item.arg]);
                break;
            case QUESTIONS_PROFILE:
                devQuestions(Profile.values()[item.arg], DevGatePlan.Kind.ALL);
                break;
            case QUESTIONS_KIND:
                devQuestions(profile.questions ? profile : Profile.CRIANCA, DevGatePlan.Kind.values()[item.arg]);
                break;
            case BOXES:
                devItems(null);
                break;
            case POWER:
                devItems(Power.values()[item.arg]);
                break;
            default:
                devProgress(item);
                break;
        }
    }

    /** Remembers what the dev flow changes (the selected country and the profile) and leaves the menu for a screen. */
    private void beginDev() {
        if (!fromDev) {
            savedSelected = selected;
            savedProfile = profile;
            fromDev = true;
        }
        devMenu.close();
        input.release();
        exit.close();
    }

    private void clearDevForce() {
        devTrack = null;
        devGates = null;
        devPower = null;
        devBoxes = false;
    }

    /** Back to the dev menu: the forced things are dropped and the selected country and the profile come back. */
    private void endDev() {
        fromDev = false;
        clearDevForce();
        profile = savedProfile;
        if (fixedTrack == null) selected = savedSelected;
        newRace();
        go(Screen.TITLE);
        devMenu.open();
    }

    /** A race in this country (open or locked), optionally forced into one weather for the whole short road. */
    public void devStartRace(int countryIndex, DevLeg leg) {
        beginDev();
        selected = Math.max(0, Math.min(Countries.ALL.size() - 1, countryIndex));
        clearDevForce();
        if (leg != null) devTrack = leg.apply(Countries.ALL.get(selected));
        newRace();
        startRace();
    }

    /** One screen at once: the map, the garage, a finish panel with sample numbers, the 3-2-1 or the leave question. */
    public void devScreen(DevMenu.Target target) {
        beginDev();
        clearDevForce();
        switch (target) {
            case MAP:
                newRace();
                go(Screen.MAP);
                break;
            case GARAGE:
                newRace();
                go(Screen.GARAGE);
                break;
            case RESULT:
                devSampleResult();
                break;
            case COUNTDOWN:
                newRace();
                startRace();
                break;
            default:
                newRace();
                startRace();
                askToLeave();
                break;
        }
    }

    /** A race of Brasil (English) or Mexico (Spanish) or Brasil (math, all) with the questions at the start of the road. */
    public void devQuestions(Profile who, DevGatePlan.Kind kind) {
        beginDev();
        clearDevForce();
        profile = who;
        selected = kind == DevGatePlan.Kind.SPANISH ? Math.max(0, Countries.indexOf(Countries.byId("mexico"))) : 0;
        devGates = new DevGatePlan(gatePlan, kind);
        newRace();
        startRace();
    }

    /** A race on the selected country with item boxes dropped at once; a power also starts active at GO (null: only the boxes). */
    public void devItems(Power power) {
        beginDev();
        clearDevForce();
        devBoxes = true;
        devPower = power;
        newRace();
        startRace();
    }

    private void dropBoxes() {
        for (int k = 0; k < 3; k++) {
            for (int lane = 0; lane < 3; lane++) race.placeItem(race.track.startSeg + 14 + 10 * k, ItemKind.BOX, lane);
        }
    }

    private void giveDevPower() {
        if (devPower == null || devPowerGiven || race.state() != RaceState.RACING) return;
        devPowerGiven = true;
        race.powers.activate(devPower);
        if (devPower == Power.TURBO) race.car.boostTime = PlayerCar.BOOST_TIME;
        race.banners.show(devPower.bannerPt);
    }

    /** The finish panel with sample numbers: the race is driven to the line with no questions (nothing learned is touched). */
    private void devSampleResult() {
        devGates = GatePlan.NONE;
        newRace();
        float dt = 1f / 60f;
        for (int i = 0; i < 600 && race.state() == RaceState.COUNTDOWN; i++) race.update(dt);
        race.devSkipTo(DEV_SKIP_TO);
        race.stats.time = 83.4f;
        race.stats.overtakes = 18;
        race.stats.nearMisses = 7;
        race.stats.coins = 34;
        for (int i = 0; i < 4000 && race.state() != RaceState.FINISHED; i++) race.update(dt);
        race.sounds.drainTo(new ArrayList<>());
        while (race.takeVoice() != null) continue;
        finishRace();
    }

    /** CARROS, PROGRESSO: changes the saved progress (the dev app keeps its own save). */
    private void devProgress(DevMenu.Item item) {
        switch (item.action) {
            case UNLOCK_CARS:
                finishEveryCountry(true);
                break;
            case UNLOCK_COUNTRIES:
                finishEveryCountry(false);
                break;
            case PICK_CAR:
                sound(progress.garage.selectCar(CarUnlocks.IDS.get(item.arg), progress.totalStars()) ? Sfx.BUTTON : Sfx.BEEP);
                break;
            case GIVE_COINS:
                progress.wallet.add(DevMenu.COINS_GIVEN);
                sound(Sfx.COIN);
                break;
            default:
                progress = new Progress(countryIds());
                if (fixedTrack == null) selected = 0;
                break;
        }
        saveNow();
        newRace();
    }

    /** Records a finish in every country (no time, no coins): 1 star opens the next country, 3 stars open every car too. */
    private void finishEveryCountry(boolean threeStars) {
        int goal = threeStars ? 99 : 0;
        for (int i = 0; i < Countries.ALL.size(); i++) {
            progress.record(Countries.ALL.get(i).id, new RaceOutcome(0f, goal, goal, 0, 0, 0), null);
        }
    }
}
