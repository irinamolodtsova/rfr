package io.student.rangiffler.data;

import io.student.rangiffler.data.db.Databases;
import io.student.rangiffler.model.TestUser;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;

import java.nio.ByteBuffer;
import java.util.List;
import java.util.UUID;

import static io.student.rangiffler.data.db.Databases.API;
import static io.student.rangiffler.data.db.Databases.AUTH;
import static io.student.rangiffler.data.db.Jdbc.client;
import static io.student.rangiffler.data.db.Jdbc.inTransaction;
import static io.student.rangiffler.data.db.Jdbc.sql;

public final class UserFixture implements AutoCloseable {

  private final TestUser user;

  public UserFixture(TestUser user) {
    this.user = user;
  }

  public TestUser user() {
    return user;
  }

  public void create() {
    byte[] id = bytes(UUID.randomUUID());
    inTransaction(AUTH, () -> {
      client(AUTH)
          .sql(sql(AUTH, "create-user"))
          .param("id", id)
          .param("username", user.username())
          .param("password", PasswordEncoderFactories.createDelegatingPasswordEncoder().encode(user.password()))
          .update();
      client(AUTH)
          .sql(sql(AUTH, "create-authorities"))
          .param("id", id)
          .update();
    });
    inTransaction(API, () -> {
      int inserted = client(API)
          .sql(sql(API, "create-user"))
          .param("id", bytes(UUID.randomUUID()))
          .param("username", user.username())
          .update();
      if (inserted != 1) {
        throw new IllegalStateException(String.format("Cannot create api user %s because country 'ru' is missing", user.username()));
      }
    });
  }

  @Override
  public void close() {
    RuntimeException failure = null;
    for (Databases database : List.of(API, AUTH)) {
      try {
        inTransaction(database, () -> delete(database));
      } catch (RuntimeException e) {
        if (failure == null) {
          failure = e;
        } else {
          failure.addSuppressed(e);
        }
      }
    }
    if (failure != null) {
      throw failure;
    }
  }

  private void delete(Databases database) {
    List<String> statements = switch (database) {
      case API -> List.of("delete-friendships", "delete-user");
      case AUTH -> List.of("delete-authorities", "delete-user");
    };
    statements.forEach(name -> client(database)
        .sql(sql(database, name))
        .param("username", user.username())
        .update());
  }

  private byte[] bytes(UUID uuid) {
    return ByteBuffer.allocate(16)
        .putLong(uuid.getMostSignificantBits())
        .putLong(uuid.getLeastSignificantBits())
        .array();
  }
}
