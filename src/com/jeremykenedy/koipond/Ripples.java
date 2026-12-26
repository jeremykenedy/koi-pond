package com.jeremykenedy.koipond;

import java.nio.ByteBuffer;
import java.util.Random;

final class Ripples {
  static final int W = 256, H = 144;
  private float[] front = new float[W * H], back = new float[W * H];
  final ByteBuffer pixels = ByteBuffer.allocateDirect(W * H * 3);
  private final Random random = new Random();
  private float elapsed, rain;

  Ripples() {
    for (int i = 0; i < W * H; i++) pixels.put((byte) 128).put((byte) 128).put((byte) 0);
    pixels.rewind();
  }

  void hit(float x, float y, float force) {
    int index = (int) (x * (W - 6) + 3) + (int) (y * (H - 6) + 3) * W;
    front[index] += force;
    front[index - 1] += .4f * force;
    front[index + 1] += .4f * force;
    front[index - W] += .4f * force;
    front[index + W] += .4f * force;
  }

  private static byte encode(float slope) {
    return (byte) Math.max(0, Math.min(255, 128 + (int) slope));
  }

  void update(float dt, School school) {
    update(dt, school, school.opt.weather);
  }

  void update(float dt, School school, int weather) {
    PondOptions o = school.opt;
    elapsed += dt;
    while (elapsed >= .0333f) {
      elapsed -= .0333f;
      rain += weather == 2 ? .27f : weather == 3 ? .82f : .003f;
      if (rain >= 1) {
        rain -= 1;
        hit(random.nextFloat(), random.nextFloat(), 205 + 224 * random.nextFloat());
      }
      for (int i = 0; i < o.count; i++) {
        School.Fish f = school.fish[i];
        if (f.depth < .19f) hit(f.x / school.width, f.y, (.19f - f.depth) * 100);
      }
      for (int y = 1; y < H - 1; y++) {
        int end = (y + 1) * W - 1;
        for (int i = y * W + 1; i < end; i++) {
          float dx = front[i + 1] - front[i - 1], dy = front[i + W] - front[i - W];
          back[i] =
              (.46f * (front[i + 1] + front[i - 1] + front[i + W] + front[i - W])
                      + .16f * front[i]
                      - back[i])
                  * .969f;
          pixels.put(i * 3, encode(dx * o.ripples));
          pixels.put(i * 3 + 1, encode(dy * o.ripples));
        }
      }
      float[] tmp = front;
      front = back;
      back = tmp;
    }
  }
}
