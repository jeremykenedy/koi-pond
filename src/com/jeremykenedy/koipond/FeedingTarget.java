package com.jeremykenedy.koipond;

final class FeedingTarget {
  float x = .5f, y = .5f;

  boolean move(int horizontal, int vertical, float aspect) {
    if (!(aspect > 0) || Float.isInfinite(aspect)) return false;
    float nextX = Math.max(.05f, Math.min(.95f, x + horizontal * .045f / aspect));
    float nextY = Math.max(.05f, Math.min(.95f, y + vertical * .045f));
    if (nextX == x && nextY == y) return false;
    x = nextX;
    y = nextY;
    return true;
  }
}
