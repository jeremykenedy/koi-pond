package com.jeremykenedy.koipond;

import java.util.Random;

public final class PondOptions {
  public static final String[][] SCHEMA = {
    {"sky", "Sky", "local time", "local time", "sun", "sunset", "night"},
    {"count", "Koi", "7", "1", "3", "5", "7", "10", "14"},
    {"speed", "Motion", "gentle", "slow", "gentle", "flowing"},
    {"brightness", "Lighting", "balanced", "dim", "balanced", "bright"},
    {"lilies", "Water lilies", "on", "off", "on"},
    {"weather", "Surface", "breeze", "breeze", "mist", "rain", "shower", "overcast"},
    {"variety", "Koi variety", "mixed", "mixed", "kohaku", "showa", "gold", "platinum", "tancho"},
    {"giant", "Giant koi", "gold", "off", "gold", "platinum", "showa"},
    {"size", "Fish size", "natural", "small", "natural", "large"},
    {"shoal", "Minnows", "school", "off", "school", "shoals"},
    {"water", "Water color", "jade", "jade", "lagoon", "indigo", "amber"},
    {"clarity", "Riverbed visibility", "clear", "deep", "clear", "shallow"},
    {"light", "Refracted sunlight", "natural", "off", "natural", "brilliant"},
    {"ripples", "Ripples", "gentle", "off", "gentle", "strong"},
    {"flowers", "Lotus flowers", "pink", "off", "pink", "white", "mixed"},
    {"feed", "Feeding", "occasional", "off", "occasional", "often"},
    {"motion", "Water motion", "calm", "still", "calm", "windy"},
    {"shoalColor", "Minnow color", "silver", "silver", "gold", "charcoal"},
    {"leaves", "Plant density", "garden", "sparse", "garden", "lush"},
    {"drift", "Blossom petals", "light", "off", "light", "heavy"}
  };
  static final String[] LOOKS = {
    "Moonlit silver",
    "Maple rain",
    "Spring garden",
    "Lagoon schools",
    "Summer shower",
    "Gold in deep water"
  };
  private static final String[][] CHANGES = {
    {
      "sky",
      "night",
      "count",
      "3",
      "speed",
      "slow",
      "variety",
      "platinum",
      "giant",
      "off",
      "size",
      "large",
      "shoal",
      "off",
      "water",
      "indigo",
      "flowers",
      "white",
      "feed",
      "off",
      "motion",
      "still",
      "leaves",
      "sparse",
      "drift",
      "off"
    },
    {
      "sky",
      "sunset",
      "count",
      "5",
      "weather",
      "rain",
      "variety",
      "showa",
      "giant",
      "platinum",
      "water",
      "amber",
      "ripples",
      "strong",
      "flowers",
      "white",
      "shoalColor",
      "gold",
      "drift",
      "heavy"
    },
    {
      "sky", "sun", "count", "5", "weather", "mist", "variety", "kohaku", "giant", "off", "clarity",
      "shallow", "flowers", "mixed", "leaves", "lush", "drift", "heavy"
    },
    {
      "sky",
      "sun",
      "count",
      "14",
      "speed",
      "flowing",
      "brightness",
      "dim",
      "lilies",
      "off",
      "giant",
      "off",
      "size",
      "small",
      "shoal",
      "shoals",
      "water",
      "lagoon",
      "clarity",
      "deep",
      "feed",
      "often",
      "shoalColor",
      "charcoal",
      "drift",
      "off"
    },
    {
      "sky",
      "sun",
      "brightness",
      "dim",
      "weather",
      "shower",
      "variety",
      "tancho",
      "giant",
      "showa",
      "water",
      "indigo",
      "light",
      "off",
      "flowers",
      "off",
      "motion",
      "windy",
      "leaves",
      "sparse"
    },
    {
      "sky",
      "sun",
      "count",
      "1",
      "speed",
      "slow",
      "weather",
      "overcast",
      "shoal",
      "off",
      "clarity",
      "deep",
      "light",
      "off",
      "flowers",
      "white",
      "feed",
      "off",
      "motion",
      "still",
      "leaves",
      "sparse"
    }
  };

  static String[] look(int index) {
    String[] values = new String[SCHEMA.length];
    for (int i = 0; i < values.length; i++) values[i] = SCHEMA[i][2];
    String[] changes = CHANGES[index];
    for (int i = 0; i < changes.length; i += 2) values[row(changes[i])] = changes[i + 1];
    return values;
  }

  public final int sky,
      count,
      weather,
      variety,
      giant,
      shoal,
      water,
      flowers,
      feed,
      petals,
      leaves,
      shoalColor;
  public final float size, clarity, light, ripples, motion;
  public final boolean lilies;
  public final float speed, brightness;

  public PondOptions(String[] values, Random random, boolean randomize) {
    int[] choice = new int[SCHEMA.length];
    for (int i = 0; i < choice.length; i++)
      choice[i] = index(i, randomize ? "random" : values[i], random);
    sky = choice[0];
    lilies = choice[4] == 1;
    weather = choice[5];
    variety = choice[6];
    giant = choice[7];
    size = .78f + .22f * choice[8];
    shoal = choice[9];
    water = choice[10];
    clarity = .24f + .42f * choice[11];
    light = choice[12];
    ripples = choice[13];
    flowers = choice[14];
    feed = choice[15];
    motion = choice[16];
    shoalColor = choice[17];
    leaves = choice[18];
    petals = choice[19];
    count = new int[] {1, 3, 5, 7, 10, 14}[choice[1]];
    speed = new float[] {0.55f, 1f, 1.55f}[choice[2]];
    brightness = new float[] {.7f, 1f, 1.3f}[choice[3]];
  }

  public float sunlight(float hour) {
    if (sky != 0) return new float[] {0, 1, .5f, 0}[sky];
    return Math.min(1f, Math.max(0f, (6.75f - Math.abs(hour - 12.5f)) * .8f));
  }

  private static int index(int row, String value, Random random) {
    String[] spec = SCHEMA[row];
    if ("random".equals(value)) return random.nextInt(spec.length - 3);
    for (int i = 3; i < spec.length; i++) if (spec[i].equals(value)) return i - 3;
    return java.util.Arrays.asList(spec).subList(3, spec.length).indexOf(spec[2]);
  }

  public static int row(String key) {
    for (int i = 0; i < SCHEMA.length; i++) if (SCHEMA[i][0].equals(key)) return i;
    return -1;
  }

  public static boolean supported(String key, String value) {
    if ("randomize_all".equals(key)) return "true".equals(value) || "false".equals(value);
    int row = row(key);
    if (row < 0 || value == null) return false;
    if ("random".equals(value)) return true;
    for (int i = 3; i < SCHEMA[row].length; i++) if (SCHEMA[row][i].equals(value)) return true;
    return false;
  }
}
