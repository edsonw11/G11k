package com.g11k.corrida.android;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.os.Build;
import android.util.Log;
import android.view.DisplayCutout;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.WindowInsets;
import com.g11k.corrida.game.Game;
import com.g11k.corrida.game.Layout;
import com.g11k.corrida.render.HdCanvas;
import com.g11k.corrida.render.SceneRenderer;

/**
 * The game loop: fixed 60 Hz updates, draws a portrait image 180 pixels wide (320 to 400 tall) and scales it to the
 * screen. The 32 bit look draws it at 2x (4x on the title) with HdCanvas.
 */
@SuppressLint("ViewConstructor")
final class GameView extends SurfaceView implements SurfaceHolder.Callback, Runnable {
    interface Host {
        void onExitRequested();
    }

    private static final float STEP = 1f / 60f;
    private static final int DOWN = 0, UP = 1, BACK = 2, MOVE = 3;

    private final Game game;
    private final SceneRenderer renderer;
    private final Sounds sounds;
    private final Host host;
    private final Paint scale = new Paint();
    private final Rect dst = new Rect();
    private final int[] queue = new int[64];
    private final float[] qx = new float[64];
    private final float[] qy = new float[64];
    private int queued;

    private Thread thread;
    private volatile boolean running;
    private Bitmap low;
    private Canvas lowCanvas;
    private int frameK, frameH;
    private int screenW, screenH, cutTop;
    private int frames;
    private long drawNanos, statsAt = System.nanoTime();

    GameView(Context ctx, Game game, Sounds sounds, Host host) {
        super(ctx);
        this.game = game;
        this.sounds = sounds;
        this.host = host;
        this.renderer = new SceneRenderer(ctx.getResources());
        scale.setFilterBitmap(false);
        getHolder().addCallback(this);
        setFocusable(true);
    }

    @Override
    public WindowInsets onApplyWindowInsets(WindowInsets insets) {
        if (Build.VERSION.SDK_INT >= 28) {
            DisplayCutout cut = insets.getDisplayCutout();
            cutTop = cut == null ? 0 : cut.getSafeInsetTop();
        }
        return super.onApplyWindowInsets(insets);
    }

    // ------------------------------------------------------------------ surface

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int w, int h) {
        synchronized (this) {
            screenW = w;
            screenH = h;
            game.viewW = Layout.VIEW_W;
            game.viewH = Layout.viewHeight(w, h);
            game.safeTop = Math.round(cutTop * (float) game.viewH / Math.max(1, h));
            frame();
        }
        start();
    }

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        stop();
    }

    void start() {
        if (running || low == null) return;
        running = true;
        thread = new Thread(this, "game");
        thread.start();
    }

    void stop() {
        running = false;
        if (thread != null) {
            try {
                thread.join(500);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
            thread = null;
        }
    }

    // ------------------------------------------------------------------ input (UI thread to game thread)

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(MotionEvent e) {
        int action = e.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN) {
            int i = e.getActionIndex();
            push(DOWN, e.getX(i), e.getY(i));
        } else if (action == MotionEvent.ACTION_MOVE) {
            int last = e.getPointerCount() - 1; // the newest finger steers
            push(MOVE, e.getX(last), e.getY(last));
        } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            push(UP, e.getX(), e.getY());
        }
        return true;
    }

    void back() {
        push(BACK, 0, 0);
    }

    private synchronized void push(int type, float x, float y) {
        if (type == MOVE && queued > 0 && queue[queued - 1] == MOVE) queued--; // keep only the latest finger position
        if (queued == queue.length) return;
        queue[queued] = type;
        qx[queued] = screenW == 0 ? 0 : x * game.viewW / screenW;
        qy[queued] = screenH == 0 ? 0 : y * game.viewH / screenH;
        queued++;
    }

    private synchronized void drainInput() {
        for (int i = 0; i < queued; i++) {
            if (queue[i] == DOWN) game.onDown(qx[i], qy[i]);
            else if (queue[i] == UP) game.onUp();
            else if (queue[i] == MOVE) game.onMove(qx[i], qy[i]);
            else if (game.back()) post(host::onExitRequested);
        }
        queued = 0;
    }

    // ------------------------------------------------------------------ loop

    @Override
    public void run() {
        long last = System.nanoTime();
        float acc = 0;
        while (running) {
            long now = System.nanoTime();
            acc += Math.min(0.1f, (now - last) / 1e9f);
            last = now;
            drainInput();
            while (acc >= STEP) {
                game.update(STEP);
                acc -= STEP;
            }
            for (int s : game.sounds) sounds.play(s);
            game.sounds.clear();
            for (String[] v : game.voice) sounds.say(v[0], v[1]);
            game.voice.clear();
            sounds.sync(game.engineOn(), game.engineRate(), game.musicOn());
            frames++;
            if (now - statsAt > 10_000_000_000L) { // a line every 10 s in logcat, to check the speed on a real phone
                Log.i("VoltaAoMundo", "fps=" + frames / 10 + String.format(java.util.Locale.ROOT, " frame_ms=%.1f",
                        drawNanos / 1e6 / Math.max(1, frames)));
                frames = 0;
                drawNanos = 0;
                statsAt = now;
            }
            long drawStart = System.nanoTime();
            render();
            drawNanos += System.nanoTime() - drawStart;
            long spare = 16_000_000L - (System.nanoTime() - now);
            if (spare > 1_000_000L) {
                try {
                    Thread.sleep(spare / 1_000_000L);
                } catch (InterruptedException e) {
                    return;
                }
            }
        }
    }

    /** The image the game draws into, at 1x, 2x or 4x of the virtual size (Game.detail). */
    private void frame() {
        int k = game.detail();
        if (low != null && frameK == k && frameH == game.viewH) return;
        low = Bitmap.createBitmap(game.viewW * k, game.viewH * k, Bitmap.Config.ARGB_8888);
        lowCanvas = k > 1 ? new HdCanvas(low) : new Canvas(low);
        frameK = k;
        frameH = game.viewH;
    }

    private void render() {
        SurfaceHolder holder = getHolder();
        Canvas c = null;
        try {
            c = Build.VERSION.SDK_INT >= 26 ? holder.lockHardwareCanvas() : holder.lockCanvas();
            if (c == null) return;
            synchronized (this) {
                frame();
                lowCanvas.save();
                if (frameK > 1) lowCanvas.scale(frameK, frameK);
                renderer.draw(lowCanvas, game);
                lowCanvas.restore();
                dst.set(0, 0, c.getWidth(), c.getHeight());
                c.drawBitmap(low, null, dst, scale);
            }
        } catch (IllegalStateException | IllegalArgumentException ignored) {
            // the surface went away between frames: the next surfaceChanged restarts the loop
        } finally {
            if (c != null) {
                try {
                    holder.unlockCanvasAndPost(c);
                } catch (IllegalStateException | IllegalArgumentException ignored) {
                    // same as above
                }
            }
        }
    }
}
