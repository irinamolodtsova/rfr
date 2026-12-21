package io.student.rangiffler.data.db;

import com.zaxxer.hikari.HikariDataSource;
import io.student.rangiffler.config.TestConfig;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;

import javax.sql.DataSource; import java.util.Locale;

public enum Databases {

  AUTH(TestConfig.authJdbcUrl()),
  API(TestConfig.apiJdbcUrl());

  private final DataSource dataSource;
  private final DataSourceTransactionManager transactionManager;

  Databases(String jdbcUrl) {
    HikariDataSource pool = new HikariDataSource();
    pool.setJdbcUrl(jdbcUrl);
    pool.setUsername(TestConfig.dbUsername());
    pool.setPassword(TestConfig.dbPassword());
    pool.setMaximumPoolSize(4);
    pool.setPoolName("rfr-e2e-" + name().toLowerCase(Locale.ROOT));
    this.dataSource = pool;
    this.transactionManager = new DataSourceTransactionManager(pool);
  }

  public DataSource dataSource() {
    return dataSource;
  }

  public DataSourceTransactionManager transactionManager() {
    return transactionManager;
  }
}
