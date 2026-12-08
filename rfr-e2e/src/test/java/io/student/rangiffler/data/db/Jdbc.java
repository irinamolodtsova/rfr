package io.student.rangiffler.data.db;

import org.springframework.core.io.ClassPathResource;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.transaction.support.TransactionTemplate;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

public final class Jdbc {

  private Jdbc() {
  }

  public static JdbcClient client(Databases database) {
    return JdbcClient.create(database.dataSource());
  }

  public static void inTransaction(Databases database, Runnable action) {
    new TransactionTemplate(database.transactionManager()).executeWithoutResult(status -> action.run());
  }

  public static String sql(Databases database, String name) {
    String path = "sql/" + database.name().toLowerCase(Locale.ROOT) + "/" + name + ".sql";
    try {
      return new ClassPathResource(path).getContentAsString(StandardCharsets.UTF_8).strip();
    } catch (IOException e) {
      throw new UncheckedIOException(String.format("Cannot read SQL resource %s", path), e);
    }
  }
}
