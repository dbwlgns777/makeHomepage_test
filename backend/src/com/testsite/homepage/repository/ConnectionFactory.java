package com.testsite.homepage.repository;

import com.testsite.homepage.config.DatabaseConfig;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionFactory {
 static {
  try {
   Class.forName("com.mysql.cj.jdbc.Driver");
  } catch (ClassNotFoundException JH_lv_exception) {
  }
 }

 public Connection openRootConnection() throws SQLException {
  return DriverManager.getConnection(DatabaseConfig.rootJdbcUrl(), DatabaseConfig.JH_gv_USERNAME, DatabaseConfig.JH_gv_PASSWORD);
 }

 public Connection openSchemaConnection() throws SQLException {
  return DriverManager.getConnection(DatabaseConfig.schemaJdbcUrl(), DatabaseConfig.JH_gv_USERNAME, DatabaseConfig.JH_gv_PASSWORD);
 }
}
