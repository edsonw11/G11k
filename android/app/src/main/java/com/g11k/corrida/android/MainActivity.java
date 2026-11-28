package com.g11k.corrida.android;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.window.OnBackInvokedDispatcher;
import com.g11k.corrida.R;
import com.g11k.corrida.game.Game;
import com.g11k.corrida.player.Profile;

/** Full screen, portrait, one view. No permissions, no network, no ads. Saves the settings and the progress (stars, records, coins, garage) locally. */
public final class MainActivity extends Activity implements GameView.Host {
    private static final String PREFS = "volta", KEY_MUTED = "muted", KEY_HD = "hd", KEY_BEST = "best_time", KEY_PROFILE = "profile";

    private final Game game = new Game();
    private Sounds sounds;
    private GameView view;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        Window w = getWindow();
        w.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        game.muted = prefs.getBoolean(KEY_MUTED, false);
        game.hd = prefs.getBoolean(KEY_HD, false);
        game.setCarCatalog(com.g11k.corrida.car.Cars::byId); // the garage cars: picape, fusca, jipe, buggy, van, super picape
        game.setGatePlan(new com.g11k.corrida.edu.EduGatePlan()); // once per app run: it keeps the learning memory
        game.attachStore(new PrefsProgressStore(prefs));
        game.importLegacyBest(prefs.getFloat(KEY_BEST, 0f)); // the record of the first version, kept for Brasil
        game.profile = Profile.byName(prefs.getString(KEY_PROFILE, Profile.CRIANCA.name()));
        game.dev = getResources().getBoolean(R.bool.dev_menu); // the -dev build for validation
        sounds = new Sounds(this);
        sounds.setMuted(game.muted);
        view = new GameView(this, game, sounds, this);
        setContentView(view);
        if (Build.VERSION.SDK_INT >= 33) {
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(OnBackInvokedDispatcher.PRIORITY_DEFAULT, view::back);
        }
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        view.back(); // Android 12 and older
    }

    @Override
    protected void onResume() {
        super.onResume();
        immersive();
        sounds.onResume();
        view.start();
    }

    @Override
    protected void onPause() {
        getSharedPreferences(PREFS, MODE_PRIVATE).edit().putBoolean(KEY_HD, game.hd).putBoolean(KEY_MUTED, game.muted)
                .putString(KEY_PROFILE, game.profile.name()).apply();
        game.saveNow();
        sounds.onPause();
        view.stop();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        sounds.release();
        super.onDestroy();
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) immersive();
    }

    @Override
    public void onExitRequested() {
        finish();
    }

    @SuppressWarnings("deprecation")
    private void immersive() {
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsetsController c = getWindow().getInsetsController();
            if (c != null) {
                c.hide(WindowInsets.Type.systemBars());
                c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            }
        } else {
            getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    | View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN);
        }
    }
}
