package io.student.rangiffler.data.db;

import io.student.rangiffler.config.TestConfig;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import javax.sql.DataSource;

public enum Databases {

  AUTH(new DriverManagerDataSource(TestConfig.authJdbcUrl(), TestConfig.dbUsername(), TestConfig.dbPassword())),
  API(new DriverManagerDataSource(TestConfig.apiJdbcUrl(), TestConfig.dbUsername(), TestConfig.dbPassword()));

  private final DataSource dataSource;
  private final DataSourceTransactionManager transactionManager;

  Databases(DataSource dataSource) {
    this.dataSource = dataSource;
    this.transactionManager = new DataSourceTransactionManager(dataSource);
  }

  public DataSource dataSource() {
    return dataSource;
  }

  public DataSourceTransactionManager transactionManager() {
    return transactionManager;
  }
}
