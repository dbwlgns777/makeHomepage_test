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
    public static void main(String[] args) throws IOException, SQLException {
        ConnectionFactory connectionFactory = new ConnectionFactory();
        new DatabaseInitializer(connectionFactory).initialize();

        SiteService siteService = new SiteService(new SiteRepository(connectionFactory));
        AuthService authService = new AuthService(new AuthRepository(connectionFactory));

        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        server.createContext("/api/", new ApiHandler(siteService, authService));
        server.setExecutor(null);
        server.start();

        System.out.println("Test homepage API server started on http://localhost:8080");
    }
}
