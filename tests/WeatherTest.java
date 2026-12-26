package com.jeremykenedy.koipond;

public final class WeatherTest {
  private static void check(boolean value) {
    if (!value) throw new AssertionError();
  }

  public static void main(String[] args) {
    long now = 2000000000000L;
    check(!LiveWeather.NONE.fresh(now));
    check(LiveWeather.NONE.surface(3, now) == 3);
    check(LiveWeather.NONE.sunlight(.5f, now) == .5f);
    LiveWeather day = new LiveWeather(63, now, true);
    check(day.fresh(now));
    check(day.fresh(now + LiveWeather.MAX_AGE));
    check(!day.fresh(now + LiveWeather.MAX_AGE + 1));
    check(!day.fresh(now - 1));
    check(day.surface(0, now) == 2);
    check(day.sunlight(0, now) == 1);
    check(day.sunlight(.5f, now + LiveWeather.MAX_AGE + 1) == .5f);
    check(day.surface(4, now - 1) == 4);
    LiveWeather night = new LiveWeather(0, now, false);
    check(night.sunlight(1, now) == 0);
    int[][] groups = {
      {0, 0, 1},
      {4, 2, 3, 71, 73, 75, 77, 85, 86},
      {1, 45, 48},
      {2, 51, 53, 55, 56, 57, 61, 63, 66, 67, 80},
      {3, 65, 81, 82, 95, 96, 99}
    };
    for (int[] group : groups)
      for (int i = 1; i < group.length; i++) {
        check(LiveWeather.surface(group[i]) == group[0]);
        check(LiveWeather.valid(group[i], 0, now, now));
        check(LiveWeather.valid(group[i], 1, now, now));
      }
    check(!LiveWeather.valid(100, 1, now, now));
    check(!LiveWeather.valid(-1, 1, now, now));
    check(!LiveWeather.valid(0, -1, now, now));
    check(!LiveWeather.valid(0, 2, now, now));
    check(!LiveWeather.valid(0, 1, 0, now));
    check(!LiveWeather.valid(0, 1, now + 1, now));
    check(!LiveWeather.valid(0, 1, now - LiveWeather.MAX_AGE - 1, now));
    check(!LiveWeather.valid(0, 1, -1, now));
  }
}
