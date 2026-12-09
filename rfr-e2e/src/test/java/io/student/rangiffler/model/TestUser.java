package io.student.rangiffler.model;

public record TestUser(String username, String password) {

  @Override
  public String toString() {
    return "TestUser[username=" + username + ", password=<redacted>]";
  }
}
