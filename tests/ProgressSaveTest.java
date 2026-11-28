package com.g11k.corrida.progress;

import com.g11k.corrida.testkit.Check;
import java.util.Arrays;
import java.util.List;

public class ProgressSaveTest {
    static final List<String> IDS = Arrays.asList("a", "b", "c");

    static final class MemoryStore implements ProgressStore {
        String main, backup;
        int writes;

        public String load() {
            return main;
        }

        public String loadBackup() {
            return backup;
        }

        public void save(String text) {
            main = text;
            writes++;
        }

        public void saveBackup(String text) {
            backup = text;
        }
    }

    public static void main(String[] args) {
        Check c = new Check("ProgressSaveTest");
        Progress p = new Progress(IDS);
        GhostRecorder rec = new GhostRecorder();
        for (float t = 0; t < 4; t += Check.DT) rec.sample(t, 0.2f);
        p.record("a", new RaceOutcome(88.5f, 20, 7, 3, 4, 40), rec.build());
        p.record("b", new RaceOutcome(70f, 0, 0, 0, 0, 10), null);
        p.garage.selectCar("fusca", 99);
        p.garage.tapColor("fusca", 3, p.wallet);
        String text = ProgressCodec.encode(p);
        Progress q = ProgressCodec.decode(text, IDS);
        c.ok(q != null && q.totalStars() == p.totalStars() && q.stars("a") == p.stars("a"), "stars survive a save");
        c.ok(q.bestTime("a") == 88.5f && q.wallet.coins() == p.wallet.coins() && q.tutorialDone(), "time, coins and tutorial survive");
        c.ok(q.ghost("a") != null && q.ghost("a").size() == p.ghost("a").size() && q.ghost("b") == null, "the ghost survives");
        c.ok(q.garage.owns("fusca", 3) && q.garage.color("fusca") == 3, "owned and selected colors survive");
        c.ok(ProgressCodec.encode(q).equals(text), "encode, decode, encode is stable");
        c.ok(q.unlocked(2), "unlocks come back from the stars");

        c.ok(ProgressCodec.decode(null, IDS) == null && ProgressCodec.decode("", IDS) == null && ProgressCodec.decode("hello", IDS) == null
                && ProgressCodec.decode("{\"json\":1}", IDS) == null, "text that is not a save is refused, never thrown");
        Progress rough = ProgressCodec.decode("G11K1;coins=abc;s.a=99;s.b=-4;t.a=NaN;t.b=1e99;car=ufo;o.fusca=999;c.fusca=5;junk;=;x.y=1;g.a=!!;s.zzz=2;coins", IDS);
        c.ok(rough != null && rough.wallet.coins() == 0 && rough.stars("a") == 3 && rough.stars("b") == 0, "bad numbers are clamped or skipped");
        c.ok(rough.bestTime("a") == 0 && rough.bestTime("b") == 0 && rough.ghost("a") == null, "bad times and ghosts are dropped");
        c.ok(rough.garage.car().equals("picape") && rough.garage.color("fusca") == 5 && rough.garage.owns("fusca", 5), "an unknown car falls back, a valid mask is kept");
        c.ok(rough.stars("zzz") == 2 && ProgressCodec.decode("G11K1", IDS) != null, "an unknown country is kept; an empty save is a fresh one");
        Progress cut = ProgressCodec.decode(text.substring(0, text.length() - 7), IDS);
        c.ok(cut != null && cut.totalStars() >= 1, "a save cut in the middle still loads what it has");
        Progress lock = ProgressCodec.decode("G11K1;car=super_picape;c.picape=4", IDS);
        c.ok(lock.selectedCar().equals("picape") && lock.garage.color("picape") == 0, "a car without stars or an unowned color is never used");

        MemoryStore store = new MemoryStore();
        SaveKeeper k = new SaveKeeper(store);
        Progress fresh = k.load(IDS);
        c.ok(fresh.totalStars() == 0 && !k.save(fresh) && store.writes == 0, "a fresh start writes nothing");
        fresh.record("a", new RaceOutcome(50, 0, 0, 0, 0, 5), null);
        c.ok(k.save(fresh) && store.writes == 1 && !k.save(fresh), "a change is saved once");
        String first = store.main;
        fresh.record("b", new RaceOutcome(50, 0, 0, 0, 0, 5), null);
        k.save(fresh);
        c.ok(first.equals(store.backup), "the save before is kept as the backup");
        store.main = "garbage";
        c.ok(new SaveKeeper(store).load(IDS).totalStars() == 1, "a broken main slot falls back to the backup");
        k.save(fresh);
        store.main = "garbage";
        fresh.record("c", new RaceOutcome(50, 0, 0, 0, 0, 5), null);
        k.save(fresh);
        c.ok(ProgressCodec.decode(store.backup, IDS) != null, "garbage never replaces a good backup");
        c.ok(new SaveKeeper(new MemoryStore()).load(IDS).totalStars() == 0, "no save at all is a new game");
        c.finish();
    }
}
