package com.jeremykenedy.koipond;

import java.util.Random;

public final class RipplesTest {
  private static final float STEP = 1f / 30;

  private static void check(boolean condition, String reason) {
    if (!condition) throw new AssertionError(reason);
  }

  private static School pond(float aspect) {
    String[] values = PondOptions.look(0);
    values[PondOptions.row("ripples")] = "strong";
    values[PondOptions.row("count")] = "1";
    values[PondOptions.row("shoal")] = "off";
    values[PondOptions.row("feed")] = "off";
    School school =
        new School(new PondOptions(values, new Random(1), false), aspect, new Random(2));
    School.Fish f = school.fish[0];
    f.x = aspect * .5f;
    f.y = .5f;
    f.depth = .04f;
    f.heading = 0;
    f.phase = 0;
    f.length = .30f;
    f.pace = .08f;
    f.gait = .8f;
    return school;
  }

  private static long energy(Ripples water) {
    long total = 0;
    for (int i = 0; i < Ripples.W * Ripples.H; i++)
      for (int c = 0; c < 2; c++) total += Math.abs((water.pixels.get(i * 3 + c) & 255) - 128);
    return total;
  }

  private static boolean same(Ripples first, Ripples second) {
    for (int i = 0; i < first.pixels.capacity(); i++)
      if (first.pixels.get(i) != second.pixels.get(i)) return false;
    return true;
  }

  private static long difference(Ripples first, Ripples second) {
    long total = 0;
    for (int i = 0; i < first.pixels.capacity(); i++)
      total += Math.abs((first.pixels.get(i) & 255) - (second.pixels.get(i) & 255));
    return total;
  }

  private static double ringShape(Ripples water, float aspect) {
    double xx = 0, yy = 0;
    for (int y = 0; y < Ripples.H; y++)
      for (int x = 0; x < Ripples.W; x++) {
        int i = (y * Ripples.W + x) * 3;
        double strength =
            Math.abs((water.pixels.get(i) & 255) - 128)
                + Math.abs((water.pixels.get(i + 1) & 255) - 128);
        double dx = (x / (double) (Ripples.W - 1) - .5) * aspect;
        double dy = y / (double) (Ripples.H - 1) - .5;
        xx += dx * dx * strength;
        yy += dy * dy * strength;
      }
    check(xx > 0 && yy > 0, "Impulse must propagate in both directions");
    return Math.sqrt(xx / yy);
  }

  public static void main(String[] args) {
    School school = pond(16f / 9);
    Ripples forward = new Ripples();
    forward.update(STEP, school, 0);
    check(energy(forward) > 0, "A moving shallow koi must disturb the surface");
    school.fish[0].heading = (float) Math.PI / 2;
    Ripples turning = new Ripples();
    turning.update(STEP, school, 0);
    check(!same(forward, turning), "The wake must follow the koi's direction");
    school.fish[0].pace = 0;
    Ripples stopped = new Ripples();
    stopped.update(STEP, school, 0);
    check(energy(stopped) == 0, "A stationary fish must not continuously create a wake");
    school.fish[0].pace = .08f;
    school.fish[0].depth = .7f;
    Ripples deep = new Ripples();
    deep.update(STEP, school, 0);
    check(energy(deep) == 0, "Deep koi must not make surface wakes");
    school.fish[0].depth = .25f;
    school.fish[0].length = .44f;
    Ripples giant = new Ripples();
    giant.update(STEP, school, 0);
    check(energy(giant) > 0, "Large koi displace water from deeper below the surface");
    school.fish[0].length = .15f;
    Ripples small = new Ripples();
    small.update(STEP, school, 0);
    check(energy(small) == 0, "Small deep koi must not disturb the surface");
    school.fish[0].depth = .04f;
    Ripples whole = new Ripples(), halves = new Ripples();
    whole.update(STEP, school, 0);
    halves.update(STEP / 2, school, 0);
    halves.update(STEP / 2, school, 0);
    check(same(whole, halves), "Wakes must use elapsed time instead of display frame count");
    Ripples invalid = new Ripples();
    for (float[] hit :
        new float[][] {
          {-1, .5f, 1},
          {2, .5f, 1},
          {.5f, -1, 1},
          {.5f, 2, 1},
          {.5f, .5f, -2049},
          {.5f, .5f, 2049},
          {Float.NaN, .5f, 1},
          {.5f, Float.NaN, 1},
          {.5f, .5f, Float.NaN}
        }) invalid.hit(hit[0], hit[1], hit[2]);
    invalid.update(0, school, 0);
    invalid.update(-1, school, 0);
    invalid.update(Float.NaN, school, 0);
    check(energy(invalid) == 0, "Invalid input must not corrupt water normals");
    String[] offValues = PondOptions.look(0);
    offValues[PondOptions.row("ripples")] = "off";
    School disabled =
        new School(new PondOptions(offValues, new Random(1), false), 16f / 9, new Random(2));
    Ripples off = new Ripples();
    off.hit(.5f, .5f, 1024);
    for (int i = 0; i < 20; i++) off.update(STEP, disabled, 3);
    check(energy(off) == 0, "Ripples Off must retain neutral normals during feeding and rain");
    School quiet = pond(16f / 9);
    quiet.fish[0].depth = .8f;
    Ripples beforePixel = new Ripples(), afterPixel = new Ripples(), nextPixel = new Ripples();
    beforePixel.hit(127.49f / (Ripples.W - 1), .5f, 1024);
    afterPixel.hit(127.51f / (Ripples.W - 1), .5f, 1024);
    nextPixel.hit(128.49f / (Ripples.W - 1), .5f, 1024);
    beforePixel.update(STEP, quiet, 0);
    afterPixel.update(STEP, quiet, 0);
    nextPixel.update(STEP, quiet, 0);
    check(
        difference(beforePixel, afterPixel) < difference(beforePixel, nextPixel) / 5,
        "Water sources must move smoothly across simulation cells");
    for (float aspect : new float[] {.75f, 1, 16f / 9, 21f / 9}) {
      quiet = pond(aspect);
      quiet.fish[0].depth = .8f;
      Ripples ring = new Ripples();
      ring.hit(.5f, .5f, 1024);
      for (int i = 0; i < 12; i++) ring.update(STEP, quiet, 0);
      double shape = ringShape(ring, aspect);
      System.out.println("Ring aspect " + aspect + " has world radius ratio " + shape);
      check(shape > .78 && shape < 1.28, "Rings must stay circular in pond coordinates");
      long initial = energy(ring);
      for (int i = 0; i < 240; i++) ring.update(STEP, quiet, 0);
      check(energy(ring) < initial, "A splash must settle after its source ends");
      ring.hit(0, 0, -2048);
      ring.hit(1, 1, 2048);
      ring.update(Float.POSITIVE_INFINITY, quiet, 0);
      check(energy(ring) > 0, "Edge splashes must remain bounded and visible");
    }
    System.out.println(
        "Directional wakes, depth, frame pacing, circular propagation and settling passed");
  }
}
