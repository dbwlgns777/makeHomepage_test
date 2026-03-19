package com.testsite.homepage.controller;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.testsite.homepage.model.NavCategory;
import com.testsite.homepage.model.PageContent;
import com.testsite.homepage.service.AuthService;
import com.testsite.homepage.service.SiteService;
import com.testsite.homepage.util.JsonUtil;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;

public class ApiHandler implements HttpHandler {
    private final SiteService siteService;
    private final AuthService authService;

    public ApiHandler(SiteService siteService, AuthService authService) {
        this.siteService = siteService;
        this.authService = authService;
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        addCors(exchange);
        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            send(exchange, 204, "");
            return;
        }

        String path = exchange.getRequestURI().getPath();
        try {
            if ("GET".equalsIgnoreCase(exchange.getRequestMethod()) && "/api/public/site-config".equals(path)) {
                send(exchange, 200, JsonUtil.toJson(siteService.getSiteConfig()));
                return;
            }
            if ("GET".equalsIgnoreCase(exchange.getRequestMethod()) && path.startsWith("/api/public/pages/")) {
                PageContent page = siteService.getPage(path.substring("/api/public/pages/".length()));
                send(exchange, 200, JsonUtil.toJson(page));
                return;
            }
            if ("POST".equalsIgnoreCase(exchange.getRequestMethod()) && "/api/admin/login".equals(path)) {
                String body = readBody(exchange);
                String token = authService.login(JsonUtil.readString(body, "username"), JsonUtil.readString(body, "password"));
                send(exchange, 200, "{\"token\":\"" + token + "\",\"username\":\"admin\"}");
                return;
            }

            authService.requireToken(exchange.getRequestHeaders().getFirst("X-Admin-Token"));

            if ("GET".equalsIgnoreCase(exchange.getRequestMethod()) && "/api/admin/site-config".equals(path)) {
                send(exchange, 200, JsonUtil.toJson(siteService.getSiteConfig()));
                return;
            }
            if ("POST".equalsIgnoreCase(exchange.getRequestMethod()) && "/api/admin/categories".equals(path)) {
                String body = readBody(exchange);
                NavCategory category = siteService.createCategory(
                        JsonUtil.readString(body, "slug"),
                        JsonUtil.readString(body, "label"),
                        JsonUtil.readString(body, "description"),
                        JsonUtil.readInt(body, "sortOrder"),
                        JsonUtil.readBoolean(body, "visible")
                );
                send(exchange, 200, JsonUtil.toJson(category));
                return;
            }
            if ("PUT".equalsIgnoreCase(exchange.getRequestMethod()) && path.startsWith("/api/admin/categories/")) {
                String body = readBody(exchange);
                NavCategory category = siteService.updateCategory(
                        Long.parseLong(path.substring("/api/admin/categories/".length())),
                        JsonUtil.readString(body, "slug"),
                        JsonUtil.readString(body, "label"),
                        JsonUtil.readString(body, "description"),
                        JsonUtil.readInt(body, "sortOrder"),
                        JsonUtil.readBoolean(body, "visible")
                );
                send(exchange, 200, JsonUtil.toJson(category));
                return;
            }
            if ("DELETE".equalsIgnoreCase(exchange.getRequestMethod()) && path.startsWith("/api/admin/categories/")) {
                siteService.deleteCategory(Long.parseLong(path.substring("/api/admin/categories/".length())));
                send(exchange, 200, "{\"success\":true}");
                return;
            }
            if ("PUT".equalsIgnoreCase(exchange.getRequestMethod()) && path.startsWith("/api/admin/pages/")) {
                String body = readBody(exchange);
                PageContent pageContent = siteService.updatePage(
                        path.substring("/api/admin/pages/".length()),
                        JsonUtil.readString(body, "title"),
                        JsonUtil.readString(body, "subtitle"),
                        JsonUtil.readString(body, "body"),
                        JsonUtil.readString(body, "imageUrl"),
                        JsonUtil.readString(body, "highlight")
                );
                send(exchange, 200, JsonUtil.toJson(pageContent));
                return;
            }

            send(exchange, 404, JsonUtil.error("요청 경로를 찾을 수 없습니다."));
        } catch (IllegalArgumentException exception) {
            send(exchange, 400, JsonUtil.error(exception.getMessage()));
        } catch (SQLException exception) {
            send(exchange, 500, JsonUtil.error("MySQL 처리 중 오류가 발생했습니다. 연결 정보와 드라이버를 확인해 주세요."));
        }
    }

    private String readBody(HttpExchange exchange) throws IOException {
        try (InputStream inputStream = exchange.getRequestBody()) {
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private void send(HttpExchange exchange, int statusCode, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        exchange.getResponseBody().write(bytes);
        exchange.close();
    }

    private void addCors(HttpExchange exchange) {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type, X-Admin-Token");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
    }
}
