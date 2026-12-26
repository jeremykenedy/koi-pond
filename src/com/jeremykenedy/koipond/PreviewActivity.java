package com.jeremykenedy.koipond;

import android.app.Activity;
import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class PreviewActivity extends Activity {
  private PondSceneView scene;
  private int look;
  private final FeedingTarget target = new FeedingTarget();
  private TextView title;
  private LinearLayout panel;
  private final Runnable hide =
      new Runnable() {
        @Override
        public void run() {
          panel.setVisibility(View.GONE);
        }
      };

  @Override
  public void onCreate(Bundle state) {
    super.onCreate(state);
    getWindow()
        .getDecorView()
        .setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_FULLSCREEN
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
    if (state != null) {
      target.x = state.getFloat("targetX", .5f);
      target.y = state.getFloat("targetY", .5f);
    }
    scene = new PondSceneView(this);
    setContentView(scene);
    if (getIntent().getBooleanExtra("browse", false)) {
      panel = new LinearLayout(this);
      panel.setOrientation(LinearLayout.VERTICAL);
      panel.setPadding(dp(20), dp(12), dp(20), dp(14));
      GradientDrawable background = new GradientDrawable();
      background.setColor(0xe6091e24);
      background.setCornerRadius(dp(14));
      panel.setBackground(background);
      title = new TextView(this);
      title.setTextSize(23);
      title.setTextColor(0xffffffff);
      panel.addView(title);
      TextView hint = new TextView(this);
      hint.setText("Left or Right to browse     Select to use     Back to cancel");
      hint.setTextSize(15);
      hint.setTextColor(0xffbce6da);
      panel.addView(hint);
      FrameLayout.LayoutParams params =
          new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.START);
      params.setMargins(dp(32), 0, dp(32), dp(24));
      addContentView(panel, params);
      showLook(state == null ? 0 : state.getInt("look"));
    }
  }

  private int dp(int value) {
    return Math.round(value * getResources().getDisplayMetrics().density);
  }

  @Override
  protected void onSaveInstanceState(Bundle state) {
    state.putInt("look", look);
    state.putFloat("targetX", target.x);
    state.putFloat("targetY", target.y);
    super.onSaveInstanceState(state);
  }

  private void showLook(int index) {
    look = (index + PondOptions.LOOKS.length) % PondOptions.LOOKS.length;
    scene.showLook(look);
    reveal();
  }

  private void reveal() {
    title.setText(
        (look + 1) + " / " + PondOptions.LOOKS.length + "     " + PondOptions.LOOKS[look]);
    panel.setVisibility(View.VISIBLE);
    panel.removeCallbacks(hide);
    panel.postDelayed(hide, 6000);
  }

  @Override
  public boolean onKeyDown(int key, KeyEvent e) {
    if (panel != null) {
      if (key == KeyEvent.KEYCODE_DPAD_LEFT || key == KeyEvent.KEYCODE_DPAD_RIGHT) {
        if (e.getRepeatCount() == 0) showLook(look + (key == KeyEvent.KEYCODE_DPAD_LEFT ? -1 : 1));
        return true;
      }
      if (key == KeyEvent.KEYCODE_DPAD_CENTER || key == KeyEvent.KEYCODE_ENTER) {
        if (e.getRepeatCount() != 0) return true;
        if (panel.getVisibility() != View.VISIBLE) reveal();
        else {
          setResult(RESULT_OK, new Intent().putExtra("look", look));
          finish();
        }
        return true;
      }
    }
    if (panel == null) {
      int horizontal = 0, vertical = 0;
      if (key == KeyEvent.KEYCODE_DPAD_LEFT) horizontal = -1;
      else if (key == KeyEvent.KEYCODE_DPAD_RIGHT) horizontal = 1;
      else if (key == KeyEvent.KEYCODE_DPAD_UP) vertical = 1;
      else if (key == KeyEvent.KEYCODE_DPAD_DOWN) vertical = -1;
      if (horizontal != 0 || vertical != 0) {
        if (target.move(horizontal, vertical, (float) scene.getWidth() / scene.getHeight()))
          scene.point(target.x, target.y);
        return true;
      }
    }
    if (key == KeyEvent.KEYCODE_DPAD_CENTER || key == KeyEvent.KEYCODE_ENTER) {
      if (e.getRepeatCount() == 0) scene.gather(target.x, target.y);
      return true;
    }
    return super.onKeyDown(key, e);
  }

  @Override
  protected void onResume() {
    super.onResume();
    if (scene != null) scene.start();
  }

  @Override
  protected void onPause() {
    if (scene != null) scene.stop();
    super.onPause();
  }

  @Override
  protected void onDestroy() {
    if (panel != null) panel.removeCallbacks(hide);
    if (scene != null) scene.release();
    scene = null;
    super.onDestroy();
  }
}
