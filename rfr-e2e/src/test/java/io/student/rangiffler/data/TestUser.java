package io.student.rangiffler.data;

public record TestUser(String username, String password) {

  @Override
  public String toString() {
    return "TestUser[username=" + username + ", password=<redacted>]";
  }
}
