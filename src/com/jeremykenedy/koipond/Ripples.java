package com.jeremykenedy.koipond;

import java.nio.ByteBuffer;
import java.util.Random;

final class Ripples {
  static final int W = 256, H = 144;
  private static final float STEP = 1f / 30;
  private static final float[] DROP = {.0625f, .25f, .375f, .25f, .0625f};
  private float[] front = new float[W * H], back = new float[W * H];
  final ByteBuffer pixels = ByteBuffer.allocateDirect(W * H * 3);
  private final Random random = new Random();
  private float elapsed, rain;

  Ripples() {
    for (int i = 0; i < W * H; i++) pixels.put((byte) 128).put((byte) 128).put((byte) 0);
    pixels.rewind();
  }

  void hit(float x, float y, float force) {
    if (!(x >= 0 && x <= 1 && y >= 0 && y <= 1 && force >= -2048 && force <= 2048)) return;
    float px = Math.max(3, Math.min(W - 5, x * (W - 1)));
    float py = Math.max(3, Math.min(H - 5, y * (H - 1)));
    int cx = (int) px, cy = (int) py;
    for (int dy = -2; dy <= 3; dy++) {
      float row = force * drop(dy, py - cy);
      for (int dx = -2; dx <= 3; dx++) front[(cy + dy) * W + cx + dx] += row * drop(dx, px - cx);
    }
  }

  private static float drop(int offset, float shift) {
    float first = offset < 3 ? DROP[offset + 2] * (1 - shift) : 0;
    return first + (offset > -2 ? DROP[offset + 1] * shift : 0);
  }

  private static byte encode(float slope) {
    return (byte) Math.max(0, Math.min(255, 128 + Math.round(slope)));
  }

  private void wake(School.Fish f, float width) {
    float reach = .13f + f.length * .55f;
    float shallow = Math.max(0, 1 - f.depth / reach);
    float force = shallow * shallow * Math.min(1.5f, f.pace / .067f) * f.length * 280;
    if (force < .03f) return;
    float dx = (float) Math.cos(f.heading), dy = (float) Math.sin(f.heading);
    float sway = (float) Math.sin(f.phase) * f.length * .045f * f.gait;
    float bow = f.length * .30f, stern = f.length * .55f;
    // A moving crest and trough displace water without continually adding volume.
    hit((f.x + dx * bow) / width, f.y + dy * bow, force);
    hit((f.x - dx * stern - dy * sway) / width, f.y - dy * stern + dx * sway, -force);
  }

  void update(float dt, School school) {
    update(dt, school, school.opt.weather);
  }

  void update(float dt, School school, int weather) {
    if (!(dt > 0)) return;
    PondOptions o = school.opt;
    float spacing = school.width * (H - 1) / (W - 1);
    float horizontal = .44f * Math.min(1, 1 / (spacing * spacing));
    float vertical = .44f * Math.min(1, spacing * spacing);
    float slopeX = Math.min(1, 1 / spacing), slopeY = Math.min(1, spacing);
    elapsed += Math.min(.2f, dt);
    while (elapsed >= STEP) {
      elapsed -= STEP;
      rain += weather == 2 ? .27f : weather == 3 ? .82f : .003f;
      if (rain >= 1) {
        rain -= 1;
        hit(random.nextFloat(), random.nextFloat(), 205 + 224 * random.nextFloat());
      }
      for (int i = 0; i < o.count; i++) wake(school.fish[i], school.width);
      for (int y = 1; y < H - 1; y++) {
        int end = (y + 1) * W - 1;
        for (int i = y * W + 1; i < end; i++) {
          float center = front[i];
          float dx = front[i + 1] - front[i - 1], dy = front[i + W] - front[i - W];
          back[i] =
              (2 * center
                      - back[i]
                      + horizontal * (front[i + 1] + front[i - 1] - 2 * center)
                      + vertical * (front[i + W] + front[i - W] - 2 * center))
                  * .979f;
          pixels.put(i * 3, encode(dx * slopeX * o.ripples));
          pixels.put(i * 3 + 1, encode(dy * slopeY * o.ripples));
        }
      }
      float[] tmp = front;
      front = back;
      back = tmp;
    }
  }
}
