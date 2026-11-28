package com.g11k.corrida.android;

import android.content.Context;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.SoundPool;
import com.g11k.corrida.R;

/** The race music, short effects (race.Sfx ids), the engine loop and the voice. Everything stays silent while muted. */
final class Sounds {
    // same order as the race.Sfx constants
    private static final int[] RAW = {
        R.raw.sfx_coin, R.raw.sfx_bump, R.raw.sfx_skid, R.raw.sfx_green, R.raw.sfx_dash, R.raw.sfx_whoosh,
        R.raw.sfx_honk, R.raw.sfx_boing, R.raw.sfx_beep, R.raw.sfx_go, R.raw.sfx_hooray, R.raw.sfx_button,
    };
    private static final float[] VOLUME = {0.5f, 0.6f, 0.4f, 0.8f, 0.6f, 0.35f, 0.5f, 0.6f, 0.6f, 0.7f, 0.8f, 0.6f};

    private final SoundPool pool;
    private final int[] ids = new int[RAW.length];
    private final int engineId;
    private final MediaPlayer music;
    private final Voice voice;
    private int engineStream;
    private boolean muted, resumed, musicWanted;

    Sounds(Context ctx) {
        voice = new Voice(ctx);
        AudioAttributes attrs = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();
        pool = new SoundPool.Builder().setMaxStreams(8).setAudioAttributes(attrs).build();
        for (int i = 0; i < RAW.length; i++) ids[i] = pool.load(ctx, RAW[i], 1);
        engineId = pool.load(ctx, R.raw.sfx_engine, 1);
        music = MediaPlayer.create(ctx, R.raw.music_drive);
        if (music != null) {
            music.setLooping(true);
            music.setVolume(0.4f, 0.4f);
        }
    }

    void play(int sound) {
        if (!muted && resumed && sound >= 0 && sound < ids.length) pool.play(ids[sound], VOLUME[sound], VOLUME[sound], 1, 0, 1f);
    }

    void say(String lang, String text) {
        voice.say(lang, text, muted || !resumed);
    }

    /** Called every frame from the game thread: music on or off, and the engine sound at this pitch. */
    void sync(boolean engine, float rate, boolean musicOn) {
        if (musicOn != musicWanted) {
            musicWanted = musicOn;
            if (musicOn && music != null) music.seekTo(0);
            updateMusic();
        }
        boolean on = engine && !muted && resumed;
        if (on && engineStream == 0) engineStream = pool.play(engineId, 0.35f, 0.35f, 2, -1, rate);
        if (!on && engineStream != 0) {
            pool.stop(engineStream);
            engineStream = 0;
        }
        if (engineStream != 0) pool.setRate(engineStream, Math.max(0.5f, Math.min(2f, rate)));
    }

    void setMuted(boolean value) {
        muted = value;
        updateMusic();
    }

    void onResume() {
        resumed = true;
        updateMusic();
    }

    void onPause() {
        resumed = false;
        if (engineStream != 0) {
            pool.stop(engineStream);
            engineStream = 0;
        }
        updateMusic();
    }

    private void updateMusic() {
        if (music == null) return;
        boolean play = resumed && !muted && musicWanted;
        if (play && !music.isPlaying()) music.start();
        if (!play && music.isPlaying()) music.pause();
    }

    void release() {
        voice.release();
        pool.release();
        if (music != null) music.release();
    }
}
