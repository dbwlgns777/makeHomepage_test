package com.testsite.homepage.repository;

import com.testsite.homepage.config.DatabaseConfig;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionFactory {
    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ignored) {
        }
    }

    public Connection openRootConnection() throws SQLException {
        return DriverManager.getConnection(DatabaseConfig.rootJdbcUrl(), DatabaseConfig.USERNAME, DatabaseConfig.PASSWORD);
    }

    public Connection openSchemaConnection() throws SQLException {
        return DriverManager.getConnection(DatabaseConfig.schemaJdbcUrl(), DatabaseConfig.USERNAME, DatabaseConfig.PASSWORD);
    }
}
