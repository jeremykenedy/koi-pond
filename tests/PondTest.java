package com.jeremykenedy.koipond;

import java.util.Arrays;
import java.util.Random;

public final class PondTest {
  private static void check(boolean condition) {
    if (!condition) throw new AssertionError();
  }

  public static void main(String[] args) {
    String[] values = new String[PondOptions.SCHEMA.length];
    for (int row = 0; row < values.length; row++) values[row] = PondOptions.SCHEMA[row][2];
    PondOptions defaults = new PondOptions(values, new Random(1), false);
    check(
        defaults.sky == 0
            && defaults.count == 7
            && defaults.speed == 1
            && defaults.brightness == 1);
    int[] counts = {3, 5, 5, 14, 7, 1};
    int[] weather = {0, 2, 1, 0, 3, 4};
    for (int look = 0; look < PondOptions.LOOKS.length; look++) {
      String[] profile = PondOptions.look(look);
      for (int i = 0; i < profile.length; i++)
        check(PondOptions.supported(PondOptions.SCHEMA[i][0], profile[i]));
      PondOptions scene = new PondOptions(profile, new Random(1), false);
      check(scene.count == counts[look] && scene.weather == weather[look]);
    }
    exercisePond(values.clone());
    check(!PondOptions.supported(null, "random"));
    check(!PondOptions.supported("sky", null));
    check(!PondOptions.supported("sky", "invalid"));
    check(!PondOptions.supported("randomize_all", "random"));
    check(PondOptions.supported("randomize_all", "true"));
    check(PondOptions.supported("randomize_all", "false"));
    for (int row = 0; row < values.length; row++) {
      String[] spec = PondOptions.SCHEMA[row];
      check(PondOptions.row(spec[0]) == row);
      for (int option = 3; option < spec.length; option++) {
        values[row] = spec[option];
        check(PondOptions.supported(spec[0], values[row]));
        PondOptions resolved = new PondOptions(values, new Random(1), false);
        check(resolved.speed > 0 && resolved.brightness > 0);
      }
      values[row] = null;
      PondOptions fallback = new PondOptions(values, new Random(1), false);
      check(fallback.speed > 0);
      values[row] = spec[2];
      check(PondOptions.supported(spec[0], "random"));
    }
    Arrays.fill(values, "random");

    check(
        defaults.sunlight(12) == 1
            && defaults.sunlight(23) == 0
            && defaults.sunlight(6) < defaults.sunlight(7));
    values[0] = "sunset";
    values[4] = "off";
    values[5] = "rain";
    PondOptions rain = new PondOptions(values, new Random(1), false);
    check(!rain.lilies && rain.weather == 2 && rain.sunlight(0) == .5f && defaults.lilies);
    values[0] = "night";
    check(new PondOptions(values, new Random(1), false).sunlight(12) == 0);
    boolean slow = false, fast = false;
    for (int seed = 0; seed < 100; seed++) {
      PondOptions opts = new PondOptions(values, new Random(seed * 73), seed % 2 == 0);
      check(opts.sky >= 0 && opts.sky <= 3 && opts.count >= 1 && opts.count <= 14);
      slow |= opts.speed < 1;
      fast |= opts.speed > 1;
    }
    check(slow && fast);
    values[0] = "invalid";
    check(new PondOptions(values, new Random(5), false).sky == 0);
  }

  private static void exercisePond(String[] values) {
    for (int preset = 0; preset < 4; preset++) {
      values[1] = preset == 1 ? "1" : "7";
      values[5] = new String[] {"breeze", "mist", "rain", "shower"}[preset];
      values[7] = new String[] {"gold", "off", "platinum", "showa"}[preset];
      values[6] = preset == 1 ? "kohaku" : "mixed";
      values[9] = preset == 1 ? "off" : "shoals";
      values[15] = new String[] {"off", "off", "often", "occasional"}[preset];
      PondOptions opt = new PondOptions(values, new Random(1), false);
      School school = new School(opt, 16f / 9, new Random(preset));
      check(school.fish.length == (preset == 1 ? 1 : 29));
      check(school.fish[0].type == new int[] {3, 1, 4, 2}[preset]);
      float startX = school.fish[0].x;
      boolean ate = false;
      Ripples ripples = new Ripples();
      ripples.hit(.5f, .5f, 255);
      ripples.update(.034f, school);
      check((ripples.pixels.get((72 * 256 + 129) * 3) & 255) != 128);
      for (int i = 0; i < 1000; i++) {
        school.step(.04f);
        if (i < 60) ripples.update(.0334f, school);
        ate |= school.feeding > 0;
        for (School.Fish f : school.fish) {
          check(
              f.x >= 0
                  && f.x <= school.width
                  && f.y >= 0
                  && f.y <= 1
                  && f.depth >= 0
                  && f.depth < 1);
          check(Float.isFinite(f.heading) && f.length > 0);
        }
      }
      check(ate == (preset >= 2));
      check(Math.abs(startX - school.fish[0].x) > .001f);
      school.feed(.5f, .5f);
      school.step(.033f);
      check(school.feeding > 6 && school.foodX == .5f);
    }
  }
}
