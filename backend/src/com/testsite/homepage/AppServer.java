package com.testsite.homepage;

import com.sun.net.httpserver.HttpServer;
import com.testsite.homepage.controller.ApiHandler;
import com.testsite.homepage.repository.AuthRepository;
import com.testsite.homepage.repository.ConnectionFactory;
import com.testsite.homepage.repository.DatabaseInitializer;
import com.testsite.homepage.repository.SiteRepository;
import com.testsite.homepage.service.AuthService;
import com.testsite.homepage.service.SiteService;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.sql.SQLException;

public class AppServer {
 public static void main(String[] JH_lv_args) throws IOException, SQLException {
  ConnectionFactory JH_lv_connectionFactory = new ConnectionFactory();
  DatabaseInitializer JH_lv_databaseInitializer = new DatabaseInitializer(JH_lv_connectionFactory);
  SiteService JH_lv_siteService = new SiteService(new SiteRepository(JH_lv_connectionFactory));
  AuthService JH_lv_authService = new AuthService(new AuthRepository(JH_lv_connectionFactory));
  HttpServer JH_lv_server;

  JH_lv_databaseInitializer.initialize();
  JH_lv_server = HttpServer.create(new InetSocketAddress(8080), 0);
  JH_lv_server.createContext("/api/", new ApiHandler(JH_lv_siteService, JH_lv_authService));
  JH_lv_server.setExecutor(null);
  JH_lv_server.start();

  System.out.println("Test homepage API server started on http://localhost:8080");
 }
}
