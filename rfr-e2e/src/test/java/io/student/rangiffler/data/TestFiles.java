package io.student.rangiffler.data;

import java.net.URISyntaxException;
import java.nio.file.Path;
import java.util.Objects;

public final class TestFiles {

  public static final Path AVATAR = fromClasspath("/images/avatar.png");

  private TestFiles() {
  }

  public static Path fromClasspath(String resource) {
    try {
      return Path.of(Objects.requireNonNull(
          TestFiles.class.getResource(resource), resource + " is not found").toURI()).toAbsolutePath();
    } catch (URISyntaxException e) {
      throw new IllegalStateException("Cannot resolve " + resource, e);
    }
  }
}
