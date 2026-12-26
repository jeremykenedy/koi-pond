package com.jeremykenedy.koipond;

import static java.lang.Math.*;

import java.util.Random;

final class School {
  static final class Fish {
    float x, y, heading, depth, length, phase, turn, pace, seed, gait, feedingDepth;
    int type;
  }

  final Fish[] fish;
  final Random rng;
  final PondOptions opt;
  final float width;
  float time, feeding, foodX, foodY, nextFeed;
  private final float[] separation = new float[2];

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
    // Allocate depth by body size so repeated feeding does not flatten koi into one plane.
    float totalLength = 0;
    for (int i = 0; i < o.count; i++) totalLength += fish[i].length;
    for (int i = 0; i < o.count; i++) {
      Fish f = fish[i];
      float below = 0;
      for (int j = 0; j < o.count; j++) if (fish[j].seed < f.seed) below += fish[j].length;
      f.feedingDepth = .01f + .98f * (below + f.length * .5f) / totalLength;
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
      if (feeding > 0 && !tiny) {
        float orbit = f.seed + time * (.12f + .04f * (float) sin(f.seed));
        float radius = min(min(width, 1) * .32f, .1f + f.length * .55f);
        float targetX = max(margin, min(width - margin, foodX + radius * (float) cos(orbit)));
        float targetY = max(margin, min(1 - margin, foodY + radius * (float) sin(orbit)));
        ax += (targetX - x) * 2.4f;
        ay += (targetY - y) * 2.4f;
        pace *= 1.18f;
      }
      for (Fish b : fish) {
        if (b == f) continue;
        bodySeparation(f, b, .85f, separation);
        float rx = separation[0], ry = separation[1];
        float vertical = (f.depth - b.depth) * .6f;
        float dist = (float) sqrt(rx * rx + ry * ry + vertical * vertical);
        float range = (f.length + b.length) * .22f;
        float proximity = max(0, 1 - dist / range);
        float avoid = proximity * 4.5f / max(.001f, dist);
        if (tiny && b.type < 6) avoid *= 2;
        ax += avoid * rx;
        ay += avoid * ry;
        if ((b.x - f.x) * dx + (b.y - f.y) * dy > 0) pace *= max(.12f, 1 - proximity * .92f);
        if (tiny && b.type >= 6 && dist < .32f) {
          ax += .12f * (float) cos(b.heading) - (f.x - b.x) * 1.2f;
          ay += .12f * (float) sin(b.heading) - (f.y - b.y) * 1.2f;
        }
      }
      pace = max(tiny ? .023f : .014f, pace);
      float steer = (float) atan2(ay * dx - ax * dy, ax * dx + ay * dy);
      steer +=
          .27f * (float) sin(.67 * time + f.seed) + .13f * (float) sin(1.57 * time + 3 * f.seed);
      float rate = .58f / f.length;
      f.turn += (max(-rate, min(rate, steer * 2.4f)) - f.turn) * min(1, dt * 4);
      f.heading += dt * f.turn;
      f.pace += (pace - f.pace) * min(1, dt * (pace < f.pace ? 7 : 2));
      f.x = max(.015f, min(width - .015f, f.x + dx * f.pace * dt));
      f.y = max(.015f, min(.985f, f.y + dy * f.pace * dt));
      f.gait = min(1, (float) abs(f.turn) * .45f + f.pace * 4);
      f.phase += dt * (2.35f + f.pace * 6 / f.length);
      float depth = .36f + .25f * (float) sin(.34 * time + f.seed);
      float feedingDepth = f.feedingDepth + .001f * (float) sin(f.seed + time * .18f);
      float target = tiny ? depth : depth + (feedingDepth - depth) * min(1, feeding);
      f.depth += (max(.025f, target) - f.depth) * dt;
    }
  }

  private static void bodySeparation(Fish first, Fish second, float ahead, float[] output) {
    float fx = (float) cos(first.heading), fy = (float) sin(first.heading);
    float bx = (float) cos(second.heading), by = (float) sin(second.heading);
    float ux = fx * first.length, uy = fy * first.length;
    float vx = bx * second.length, vy = by * second.length;
    float wx =
        first.x
            + fx * (first.pace * ahead - first.length * .65f)
            - second.x
            - bx * (second.pace * ahead - second.length * .65f);
    float wy =
        first.y
            + fy * (first.pace * ahead - first.length * .65f)
            - second.y
            - by * (second.pace * ahead - second.length * .65f);
    float a = ux * ux + uy * uy, b = ux * vx + uy * vy, c = vx * vx + vy * vy;
    float d = ux * wx + uy * wy, e = vx * wx + vy * wy;
    float determinant = a * c - b * b;
    float along = determinant > .0000001f ? max(0, min(1, (b * e - c * d) / determinant)) : 0;
    float other = (b * along + e) / c;
    if (other < 0) {
      other = 0;
      along = max(0, min(1, -d / a));
    } else if (other > 1) {
      other = 1;
      along = max(0, min(1, (b - d) / a));
    }
    output[0] = wx + along * ux - other * vx;
    output[1] = wy + along * uy - other * vy;
    if (output[0] * output[0] + output[1] * output[1] < .000001f) {
      output[0] = first.x - second.x;
      output[1] = first.y - second.y;
    }
  }
}
