package com.testsite.homepage.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

public class AuthRepository {
    private final ConnectionFactory connectionFactory;

    public AuthRepository(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    public String login(String username, String password) throws SQLException {
        try (Connection connection = connectionFactory.openSchemaConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT username FROM admin_account WHERE username = ? AND password = ?")) {
            statement.setString(1, username);
            statement.setString(2, password);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new IllegalArgumentException("관리자 계정 정보가 올바르지 않습니다.");
                }
            }
            String token = UUID.randomUUID().toString();
            try (PreparedStatement insertSession = connection.prepareStatement("INSERT INTO admin_session (token, username) VALUES (?, ?)")) {
                insertSession.setString(1, token);
                insertSession.setString(2, username);
                insertSession.executeUpdate();
            }
            return token;
        }
    }

    public void requireToken(String token) throws SQLException {
        if (token == null || token.isBlank()) {
            throw new IllegalArgumentException("관리자 인증이 필요합니다.");
        }
        try (Connection connection = connectionFactory.openSchemaConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT token FROM admin_session WHERE token = ?")) {
            statement.setString(1, token);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new IllegalArgumentException("관리자 인증이 필요합니다.");
                }
            }
        }
    }
}
