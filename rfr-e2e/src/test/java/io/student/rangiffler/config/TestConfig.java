package io.student.rangiffler.config;

import java.util.Locale;
import java.util.Optional;

public final class TestConfig {

  private TestConfig() {
  }

  public static String frontUrl() {
    return value("front.url", "http://localhost:3001");
  }

  public static String authUrl() {
    return value("auth.url", "http://localhost:9001");
  }

  private static String value(String key, String fallback) {
    return Optional.ofNullable(System.getProperty("rfr." + key))
        .or(() -> Optional.ofNullable(System.getenv("RFR_" + key.toUpperCase(Locale.ROOT).replace('.', '_'))))
        .orElse(fallback);
  }
}
