package com.testsite.homepage.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

public class AuthRepository {
 private final ConnectionFactory JH_gv_connectionFactory;

 public AuthRepository(ConnectionFactory JH_lv_connectionFactory) {
  JH_gv_connectionFactory = JH_lv_connectionFactory;
 }

 public String login(String JH_lv_username, String JH_lv_password) throws SQLException {
  try (
   Connection JH_lv_connection = JH_gv_connectionFactory.openSchemaConnection();
   PreparedStatement JH_lv_statement = JH_lv_connection.prepareStatement("SELECT username FROM admin_account WHERE username = ? AND password = ?")
  ) {
   JH_lv_statement.setString(1, JH_lv_username);
   JH_lv_statement.setString(2, JH_lv_password);
   try (ResultSet JH_lv_resultSet = JH_lv_statement.executeQuery()) {
    if (!JH_lv_resultSet.next()) {
     throw new IllegalArgumentException("관리자 계정 정보가 올바르지 않습니다.");
    }
   }
   String JH_lv_token = UUID.randomUUID().toString();
   try (PreparedStatement JH_lv_insertSession = JH_lv_connection.prepareStatement("INSERT INTO admin_session (token, username) VALUES (?, ?)")) {
    JH_lv_insertSession.setString(1, JH_lv_token);
    JH_lv_insertSession.setString(2, JH_lv_username);
    JH_lv_insertSession.executeUpdate();
   }
   return JH_lv_token;
  }
 }

 public void requireToken(String JH_lv_token) throws SQLException {
  if (JH_lv_token == null || JH_lv_token.isBlank()) {
   throw new IllegalArgumentException("관리자 인증이 필요합니다.");
  }
  try (
   Connection JH_lv_connection = JH_gv_connectionFactory.openSchemaConnection();
   PreparedStatement JH_lv_statement = JH_lv_connection.prepareStatement("SELECT token FROM admin_session WHERE token = ?")
  ) {
   JH_lv_statement.setString(1, JH_lv_token);
   try (ResultSet JH_lv_resultSet = JH_lv_statement.executeQuery()) {
    if (!JH_lv_resultSet.next()) {
     throw new IllegalArgumentException("관리자 인증이 필요합니다.");
    }
   }
  }
 }
}
