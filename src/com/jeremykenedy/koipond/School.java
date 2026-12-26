package com.jeremykenedy.koipond;

import static java.lang.Math.*;

import java.util.Random;

final class School {
  static final class Fish {
    float x, y, heading, depth, length, phase, turn, pace, seed, gait;
    int type;
  }

  final Fish[] fish;
  final Random rng;
  final PondOptions opt;
  final float width;
  float time, feeding, foodX, foodY, nextFeed;

  School(PondOptions o, float aspect, Random random) {
    opt = o;
    width = aspect;
    rng = random;
    nextFeed = 12;
    fish = new Fish[o.count + o.shoal * 11];
    for (int i = 0; i < fish.length; i++) {
      Fish f = fish[i] = new Fish();
      f.seed = rng.nextFloat() * 80;
      f.phase = f.seed;
      f.heading = rng.nextFloat() * 6.283f;
      f.x = (.15f + .7f * ((i * .618f + .2f) % 1)) * width;
      f.y = .14f + .72f * ((i * .386f + .39f) % 1);
      f.depth = .1f + .5f * rng.nextFloat();
      f.length = o.size * (.202f + .108f * rng.nextFloat());
      f.type = o.variety;
      if (f.type == 0) f.type = new int[] {1, 2, 5, 4, 1, 2, 3}[i % 7];
      if (i == 0 && o.giant > 0) {
        f.length = .44f * o.size;
        f.type = new int[] {1, 3, 4, 2}[o.giant];
      }
      if (i >= o.count) {
        f.length = .045f + .035f * rng.nextFloat();
        f.type = 6 + opt.shoalColor;
        int group = (i - o.count) / 11;
        f.x = width * (.72f - group * .48f) + rng.nextFloat() * .17f;
        f.y = .19f + group * .5f + rng.nextFloat() * .16f;
        f.heading = 2.7f + group * 3;
      }
    }
  }

  void feed(float x, float y) {
    foodX = x;
    foodY = y;
    feeding = 7;
  }

  void step(float dt) {
    time += dt;
    if (opt.feed > 0 && time > nextFeed) {
      feed(width * (.24f + rng.nextFloat() * .52f), .25f + rng.nextFloat() * .5f);
      nextFeed = time + (opt.feed == 1 ? 48 : 16) + rng.nextFloat() * 10;
    }
    feeding = max(0, feeding - dt);
    for (int i = 0; i < fish.length; i++) {
      Fish f = fish[i];
      boolean tiny = i >= opt.count;
      float dx = (float) cos(f.heading), dy = (float) sin(f.heading);
      float pace = (tiny ? .106f : .067f) * (.98f + .35f * (float) sin(time * .91 + f.seed));
      float nose = f.length * .42f;
      float x = f.x + nose * dx, y = f.y + nose * dy;
      float margin = tiny ? .12f : .2f;
      float ax = dx * .8f + (max(0, margin - x) - max(0, x - width + margin)) * 10;
      float ay = dy * .8f + (max(0, margin - y) - max(0, y - 1 + margin)) * 10;
      if (feeding > 0) {
        ax += (foodX - x) * 2.9f;
        ay += (foodY - y) * 2.9f;
        pace *= 1.46f;
      }
      for (Fish b : fish) {
        float rx = x - b.x, ry = y - b.y;
        float dist = (float) sqrt(.00001f + rx * rx + ry * ry);
        float range = (f.length + b.length) * .31f;
        float avoid = 3 * max(0, range - dist) / (range * dist);
        if (tiny && b.type < 6) avoid *= 3;
        if (b == f) continue;
        ax += avoid * rx;
        ay += avoid * ry;
        if (tiny && b.type >= 6 && dist < .32f) {
          ax += .12f * (float) cos(b.heading) - rx * 1.2f;
          ay += .12f * (float) sin(b.heading) - ry * 1.2f;
        }
      }
      float steer = (float) atan2(ay * dx - ax * dy, ax * dx + ay * dy);
      steer +=
          .27f * (float) sin(.67 * time + f.seed) + .13f * (float) sin(1.57 * time + 3 * f.seed);
      float rate = .36f / f.length;
      f.turn += (max(-rate, min(rate, steer * 2.4f)) - f.turn) * min(1, dt * 4);
      f.heading += dt * f.turn;
      f.pace += (pace - f.pace) * min(1, dt * 2);
      f.x = max(.015f, min(width - .015f, f.x + dx * f.pace * dt));
      f.y = max(.015f, min(.985f, f.y + dy * f.pace * dt));
      f.gait = min(1, (float) abs(f.turn) * .45f + f.pace * 4);
      f.phase += dt * (2.35f + f.pace * 6 / f.length);
      float target = .36f + .25f * (float) sin(.34 * time + f.seed) - min(1, feeding) * .23f;
      f.depth += (max(.025f, target) - f.depth) * dt;
    }
  }
}
