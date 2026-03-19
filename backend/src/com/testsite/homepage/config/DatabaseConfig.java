package com.testsite.homepage.config;

public final class DatabaseConfig {
    public static final String HOST = "localhost";
    public static final int PORT = 3306;
    public static final String SCHEMA = "test_homepage";
    public static final String USERNAME = "jihun";
    public static final String PASSWORD = "1234567";
    public static final String ADMIN_USERNAME = "admin";
    public static final String ADMIN_PASSWORD = "test1234!";

    private DatabaseConfig() {
    }

    public static String rootJdbcUrl() {
        return baseUrl("/");
    }

    public static String schemaJdbcUrl() {
        return baseUrl('/' + SCHEMA);
    }

    private static String baseUrl(String path) {
        return "jdbc:mysql://" + HOST + ':' + PORT + path
                + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8";
    }
}
