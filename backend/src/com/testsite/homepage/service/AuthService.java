package com.testsite.homepage.service;

import com.testsite.homepage.repository.AuthRepository;
import java.sql.SQLException;

public class AuthService {
    private final AuthRepository authRepository;

    public AuthService(AuthRepository authRepository) {
        this.authRepository = authRepository;
    }

    public String login(String username, String password) throws SQLException {
        return authRepository.login(username, password);
    }

    public void requireToken(String token) throws SQLException {
        authRepository.requireToken(token);
    }
}
