package com.jeremykenedy.koipond;

import java.util.Random;

public final class FeedingTest {
  private static void check(boolean value) {
    if (!value) throw new AssertionError();
  }

  public static void main(String[] args) {
    FeedingTarget target = new FeedingTarget();
    check(target.x == .5f && target.y == .5f);
    check(!target.move(0, 0, 1));
    check(!target.move(1, 0, 0));
    check(!target.move(1, 0, Float.NaN));
    check(!target.move(1, 0, Float.POSITIVE_INFINITY));
    for (float aspect : new float[] {.5625f, 1, 16f / 9, 32f / 9}) {
      target = new FeedingTarget();
      float before = target.x;
      check(target.move(1, 0, aspect));
      float horizontal = (target.x - before) * aspect;
      before = target.y;
      check(target.move(0, 1, aspect));
      check(Math.abs(horizontal - (target.y - before)) < .00001f);
      for (int i = 0; i < 100; i++) target.move(1, -1, aspect);
      check(target.x == .95f && target.y == .05f);
      check(!target.move(1, -1, aspect));
      for (int i = 0; i < 100; i++) target.move(-1, 1, aspect);
      check(target.x == .05f && target.y == .95f);
      check(!target.move(-1, 1, aspect));
      feeding(aspect);
      for (int seed : new int[] {4, 27}) {
        repeatedFeeding(aspect, "7", seed);
        repeatedFeeding(aspect, "14", seed);
      }
    }
  }

  private static void feeding(float aspect) {
    String[] values = PondOptions.look(3);
    values[PondOptions.row("feed")] = "off";
    School school =
        new School(new PondOptions(values, new Random(3), false), aspect, new Random(4));
    for (int i = 0; i < 200; i++) school.step(.033f);
    float targetX = aspect * .7f, targetY = .3f;
    float[] positions = new float[school.fish.length * 2];
    for (int i = 0; i < school.fish.length; i++) {
      positions[i * 2] = school.fish[i].x;
      positions[i * 2 + 1] = school.fish[i].y;
    }
    school.feed(targetX, targetY);
    for (int i = 0; i < school.fish.length; i++) {
      check(school.fish[i].x == positions[i * 2]);
      check(school.fish[i].y == positions[i * 2 + 1]);
    }
    double initial = distance(school, targetX, targetY);
    double nearest = initial;
    for (int frame = 0; frame < 210; frame++) {
      for (int i = 0; i < school.fish.length; i++) {
        positions[i * 2] = school.fish[i].x;
        positions[i * 2 + 1] = school.fish[i].y;
      }
      school.step(.033f);
      nearest = Math.min(nearest, distance(school, targetX, targetY));
      int coincident = 0;
      for (int i = 0; i < school.fish.length; i++) {
        School.Fish f = school.fish[i];
        check(Math.hypot(f.x - positions[i * 2], f.y - positions[i * 2 + 1]) < .01);
        check(Float.isFinite(f.heading) && f.x >= 0 && f.x <= aspect && f.y >= 0 && f.y <= 1);
        for (int j = 0; j < i; j++)
          if (i < school.opt.count
              && Math.hypot(f.x - school.fish[j].x, f.y - school.fish[j].y) < .002) coincident++;
      }
      check(coincident < 2);
    }
    check(nearest < initial * .9);
  }

  private static void repeatedFeeding(float aspect, String count, int seed) {
    String[] values = PondOptions.look(2);
    values[PondOptions.row("count")] = count;
    values[PondOptions.row("giant")] = "gold";
    values[PondOptions.row("size")] = seed == 4 ? "natural" : "large";
    values[PondOptions.row("feed")] = "off";
    School school =
        new School(new PondOptions(values, new Random(3), false), aspect, new Random(seed));
    float[] previous = new float[school.fish.length * 3];
    for (int frame = 0; frame < 1800; frame++) {
      if (frame % 100 == 0) school.feed(aspect * .753f, .32f);
      for (int i = 0; i < school.fish.length; i++) {
        previous[i * 3] = school.fish[i].x;
        previous[i * 3 + 1] = school.fish[i].y;
        previous[i * 3 + 2] = school.fish[i].depth;
      }
      school.step(.033f);
      for (int i = 0; i < school.fish.length; i++) {
        School.Fish fish = school.fish[i];
        check(Math.hypot(fish.x - previous[i * 3], fish.y - previous[i * 3 + 1]) < .01);
        check(Math.abs(fish.depth - previous[i * 3 + 2]) < .04);
        check(fish.depth >= 0 && fish.depth < 1);
        if (frame > 150) check(fish.pace > .01);
      }
      if (frame > 150 && frame % 10 == 0) {
        for (int i = 0; i < school.opt.count; i++)
          for (int j = 0; j < i; j++) check(bodyClearance(school.fish[i], school.fish[j]) > .075);
      }
    }
  }

  private static double bodyClearance(School.Fish first, School.Fish second) {
    double nearest = Double.POSITIVE_INFINITY;
    // Sample the rendered body axes independently of the steering's closest-segment solver.
    for (int i = 0; i <= 12; i++) {
      double alongFirst = (i / 12.0 - .65) * first.length;
      for (int j = 0; j <= 12; j++) {
        double alongSecond = (j / 12.0 - .65) * second.length;
        double x =
            first.x
                + Math.cos(first.heading) * alongFirst
                - second.x
                - Math.cos(second.heading) * alongSecond;
        double y =
            first.y
                + Math.sin(first.heading) * alongFirst
                - second.y
                - Math.sin(second.heading) * alongSecond;
        double z = (first.depth - second.depth) * .78;
        nearest = Math.min(nearest, Math.sqrt(x * x + y * y + z * z));
      }
    }
    return nearest / (first.length + second.length);
  }

  private static double distance(School school, float x, float y) {
    double total = 0;
    for (int i = 0; i < school.opt.count; i++)
      total += Math.hypot(school.fish[i].x - x, school.fish[i].y - y);
    return total / school.opt.count;
  }
}
