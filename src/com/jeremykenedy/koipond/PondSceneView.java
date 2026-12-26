package com.jeremykenedy.koipond;

import android.content.Context;
import android.content.SharedPreferences;
import android.opengl.GLSurfaceView;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.preference.PreferenceManager;
import java.util.Random;

public final class PondSceneView extends GLSurfaceView {
  private final PondRenderer renderer;
  private final Handler handler = new Handler(Looper.getMainLooper());
  private boolean running;
  private long previous, weatherCheck;
  private final SharedPreferences prefs;
  private boolean browsing;
  private final Runnable tick =
      new Runnable() {
        @Override
        public void run() {
          if (!running) return;
          long now = SystemClock.uptimeMillis();
          if (!browsing && now >= weatherCheck) {
            renderer.liveWeather = WeatherAccess.read(prefs);
            weatherCheck = now + 10000;
          }
          renderer.seconds += Math.min(.1f, Math.max(0, now - previous) * .001f);
          previous = now;
          requestRender();
          handler.postDelayed(this, 33);
        }
      };

  public PondSceneView(Context context) {
    super(context);
    prefs = PreferenceManager.getDefaultSharedPreferences(context);
    String[] values = new String[PondOptions.SCHEMA.length];
    for (int i = 0; i < values.length; i++)
      values[i] = prefs.getString(PondOptions.SCHEMA[i][0], PondOptions.SCHEMA[i][2]);
    renderer =
        new PondRenderer(
            context,
            new PondOptions(values, new Random(), prefs.getBoolean("randomize_all", false)));
    setEGLContextClientVersion(2);
    setEGLConfigChooser(8, 8, 8, 0, 0, 0);
    setRenderer(renderer);
    setRenderMode(RENDERMODE_WHEN_DIRTY);
  }

  @Override
  protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
    super.onSizeChanged(width, height, oldWidth, oldHeight);
    if (width <= 0 || height <= 0) return;
    // Limit fragment work on TV GPUs while preserving the display aspect.
    float scale = Math.min(1f, 1600f / Math.max(width, height));
    getHolder().setFixedSize(Math.round(width * scale), Math.round(height * scale));
  }

  void showLook(int index) {
    browsing = true;
    renderer.liveWeather = LiveWeather.NONE;
    PondOptions next = new PondOptions(PondOptions.look(index), new Random(), false);
    queueEvent(
        new Runnable() {
          @Override
          public void run() {
            renderer.changeLook(next);
          }
        });
  }

  void point(float x, float y) {
    queueEvent(
        new Runnable() {
          @Override
          public void run() {
            renderer.point(x, y);
          }
        });
  }

  void gather(float x, float y) {
    queueEvent(
        new Runnable() {
          @Override
          public void run() {
            renderer.gather(x, y);
          }
        });
  }

  public void start() {
    if (running) return;
    running = true;
    previous = SystemClock.uptimeMillis();
    onResume();
    handler.post(tick);
  }

  public void stop() {
    if (!running) return;
    running = false;
    handler.removeCallbacks(tick);
    onPause();
  }

  public void release() {
    stop();
  }

  @Override
  protected void onDetachedFromWindow() {
    stop();
    super.onDetachedFromWindow();
  }
}
