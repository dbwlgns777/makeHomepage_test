package com.testsite.homepage.config;

public final class DatabaseConfig {
 public static final String JH_gv_HOST = "localhost";
 public static final int JH_gv_PORT = 3306;
 public static final String JH_gv_SCHEMA = "test_homepage";
 public static final String JH_gv_USERNAME = "jihun";
 public static final String JH_gv_PASSWORD = "1234567";
 public static final String JH_gv_ADMIN_USERNAME = "admin";
 public static final String JH_gv_ADMIN_PASSWORD = "test1234!";

 private DatabaseConfig() {
 }

 public static String rootJdbcUrl() {
  return baseUrl("/");
 }

 public static String schemaJdbcUrl() {
  return baseUrl('/' + JH_gv_SCHEMA);
 }

 private static String baseUrl(String JH_lv_path) {
  return "jdbc:mysql://" + JH_gv_HOST + ':' + JH_gv_PORT + JH_lv_path
   + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&characterEncoding=UTF-8";
 }
}
