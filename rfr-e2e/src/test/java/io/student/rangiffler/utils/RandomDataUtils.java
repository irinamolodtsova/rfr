package io.student.rangiffler.utils;

import java.util.UUID;

public final class RandomDataUtils {

  private RandomDataUtils() {
  }

  public static String randomUsername() {
    return "lynx." + UUID.randomUUID().toString().substring(0, 11);
  }

  public static String randomPassword() {
    return UUID.randomUUID().toString().substring(0, 5) + "zR";
  }

  public static String randomFirstname() {
    return "Ivan" + suffix();
  }

  public static String randomSurname() {
    return "Petrov" + suffix();
  }

  private static String suffix() {
    return UUID.randomUUID().toString().substring(0, 8);
  }
}
