package com.g11k.corrida.android;

import android.content.SharedPreferences;
import com.g11k.corrida.progress.ProgressStore;

/** The save string and its backup in SharedPreferences. commit() writes at once: progress must not be lost on a kill. */
final class PrefsProgressStore implements ProgressStore {
    private static final String KEY_SAVE = "progress", KEY_BACKUP = "progress_backup";
    private final SharedPreferences prefs;

    PrefsProgressStore(SharedPreferences prefs) {
        this.prefs = prefs;
    }

    @Override
    public String load() {
        return prefs.getString(KEY_SAVE, null);
    }

    @Override
    public String loadBackup() {
        return prefs.getString(KEY_BACKUP, null);
    }

    @Override
    public void save(String text) {
        prefs.edit().putString(KEY_SAVE, text).commit();
    }

    @Override
    public void saveBackup(String text) {
        prefs.edit().putString(KEY_BACKUP, text).commit();
    }
}
