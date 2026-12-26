package com.jeremykenedy.koipond;

final class LiveWeather {
  static final String ENABLED = "live_weather";
  static final long MAX_AGE = 3 * 60 * 60 * 1000L;
  static final LiveWeather NONE = new LiveWeather(-1, 0, false);
  final int code;
  final long observedAt;
  final boolean daytime;

  LiveWeather(int code, long observedAt, boolean daytime) {
    this.code = code;
    this.observedAt = observedAt;
    this.daytime = daytime;
  }

  boolean fresh(long now) {
    return observedAt > 0 && now >= observedAt && now - observedAt <= MAX_AGE;
  }

  int surface(int manual, long now) {
    return fresh(now) ? surface(code) : manual;
  }

  float sunlight(float manual, long now) {
    return fresh(now) ? daytime ? 1 : 0 : manual;
  }

  static boolean valid(int code, int day, long observed, long now) {
    return surface(code) >= 0
        && (day == 0 || day == 1)
        && new LiveWeather(code, observed, day == 1).fresh(now);
  }

  static int surface(int code) {
    switch (code) {
      case 0:
      case 1:
        return 0;
      case 2:
      case 3:
      case 71:
      case 73:
      case 75:
      case 77:
      case 85:
      case 86:
        return 4;
      case 45:
      case 48:
        return 1;
      case 51:
      case 53:
      case 55:
      case 56:
      case 57:
      case 61:
      case 63:
      case 66:
      case 67:
      case 80:
        return 2;
      case 65:
      case 81:
      case 82:
      case 95:
      case 96:
      case 99:
        return 3;
      default:
        return -1;
    }
  }
}
