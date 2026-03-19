package com.testsite.homepage.service;

import com.testsite.homepage.repository.AuthRepository;
import java.sql.SQLException;

public class AuthService {
 private final AuthRepository JH_gv_authRepository;

 public AuthService(AuthRepository JH_lv_authRepository) {
  JH_gv_authRepository = JH_lv_authRepository;
 }

 public String login(String JH_lv_username, String JH_lv_password) throws SQLException {
  return JH_gv_authRepository.login(JH_lv_username, JH_lv_password);
 }

 public void requireToken(String JH_lv_token) throws SQLException {
  JH_gv_authRepository.requireToken(JH_lv_token);
 }
}
