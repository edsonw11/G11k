package com.g11k.corrida.progress;

import java.util.List;

/**
 * Loads and saves the progress through a store. Progress is never lost: a save is only written when it changed, the
 * save before it is kept in the backup slot (only when that text is a real save), and a broken main slot falls back to
 * the backup.
 */
public final class SaveKeeper {
    private final ProgressStore store;
    private String lastWritten;

    public SaveKeeper(ProgressStore store) {
        this.store = store;
    }

    /** The saved progress, the backup when the main slot is broken, or a fresh one. */
    public Progress load(List<String> countryIds) {
        Progress p = ProgressCodec.decode(store.load(), countryIds);
        if (p == null) p = ProgressCodec.decode(store.loadBackup(), countryIds);
        if (p == null) p = new Progress(countryIds);
        lastWritten = ProgressCodec.encode(p);
        return p;
    }

    /** Writes the progress when it changed since the last load or save. Returns true when it wrote. */
    public boolean save(Progress p) {
        String text = ProgressCodec.encode(p);
        if (text.equals(lastWritten)) return false;
        String previous = store.load();
        if (ProgressCodec.decode(previous, List.of()) != null) store.saveBackup(previous);
        store.save(text);
        lastWritten = text;
        return true;
    }
}
