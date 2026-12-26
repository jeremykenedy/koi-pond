package com.jeremykenedy.koipond;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

final class WeatherAccess {
  private static final String SOURCE = "com.jeremykenedy.firetv.ui";
  private static final String SIGNER =
      "9a6416b9dc3c996d591b185d600b8ab76e1c7b01846db8d6063b399caf7b5a11";

  private WeatherAccess() {}

  static void check(Context context, String caller) {
    if (!SOURCE.equals(caller)) throw new SecurityException("Fire TV UI weather source required");
    try {
      PackageInfo info =
          context.getPackageManager().getPackageInfo(caller, PackageManager.GET_SIGNATURES);
      if (info.signatures == null || info.signatures.length != 1)
        throw new SecurityException("Weather source signer unavailable");
      Signature signature = info.signatures[0];
      byte[] digest = MessageDigest.getInstance("SHA-256").digest(signature.toByteArray());
      StringBuilder value = new StringBuilder();
      for (byte b : digest) value.append(String.format(java.util.Locale.ROOT, "%02x", b & 255));
      if (!SIGNER.equals(value.toString()))
        throw new SecurityException("Weather source signer mismatch");
    } catch (PackageManager.NameNotFoundException | NoSuchAlgorithmException error) {
      throw new SecurityException("Weather source could not be verified", error);
    }
  }

  static LiveWeather read(SharedPreferences prefs) {
    if (!prefs.getBoolean(LiveWeather.ENABLED, false)) return LiveWeather.NONE;
    return new LiveWeather(
        prefs.getInt("weather_code", -1),
        prefs.getLong("weather_observed_at", 0),
        prefs.getBoolean("weather_daytime", false));
  }

  static void clear(SharedPreferences.Editor edit) {
    edit.remove("weather_code").remove("weather_observed_at").remove("weather_daytime");
  }
}
