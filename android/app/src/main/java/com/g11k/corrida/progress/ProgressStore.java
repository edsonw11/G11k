package com.g11k.corrida.progress;

/** Where the save string lives (the android layer backs it with SharedPreferences). Two slots: the save and the one before. */
public interface ProgressStore {
    /** The saved text, or null. */
    String load();

    String loadBackup();

    void save(String text);

    void saveBackup(String text);
}
