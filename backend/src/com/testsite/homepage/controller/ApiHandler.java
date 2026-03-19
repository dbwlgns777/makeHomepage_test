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
 private final SiteService JH_gv_siteService;
 private final AuthService JH_gv_authService;

 public ApiHandler(SiteService JH_lv_siteService, AuthService JH_lv_authService) {
  JH_gv_siteService = JH_lv_siteService;
  JH_gv_authService = JH_lv_authService;
 }

 @Override
 public void handle(HttpExchange JH_lv_exchange) throws IOException {
  addCors(JH_lv_exchange);
  if ("OPTIONS".equalsIgnoreCase(JH_lv_exchange.getRequestMethod())) {
   send(JH_lv_exchange, 204, "");
   return;
  }

  String JH_lv_path = JH_lv_exchange.getRequestURI().getPath();
  try {
   if ("GET".equalsIgnoreCase(JH_lv_exchange.getRequestMethod()) && "/api/public/site-config".equals(JH_lv_path)) {
    send(JH_lv_exchange, 200, JsonUtil.toJson(JH_gv_siteService.getSiteConfig()));
    return;
   }
   if ("GET".equalsIgnoreCase(JH_lv_exchange.getRequestMethod()) && JH_lv_path.startsWith("/api/public/pages/")) {
    PageContent JH_lv_page = JH_gv_siteService.getPage(JH_lv_path.substring("/api/public/pages/".length()));
    send(JH_lv_exchange, 200, JsonUtil.toJson(JH_lv_page));
    return;
   }
   if ("POST".equalsIgnoreCase(JH_lv_exchange.getRequestMethod()) && "/api/admin/login".equals(JH_lv_path)) {
    String JH_lv_body = readBody(JH_lv_exchange);
    String JH_lv_token = JH_gv_authService.login(JsonUtil.readString(JH_lv_body, "username"), JsonUtil.readString(JH_lv_body, "password"));
    send(JH_lv_exchange, 200, "{\"token\":\"" + JH_lv_token + "\",\"username\":\"admin\"}");
    return;
   }

   JH_gv_authService.requireToken(JH_lv_exchange.getRequestHeaders().getFirst("X-Admin-Token"));

   if ("GET".equalsIgnoreCase(JH_lv_exchange.getRequestMethod()) && "/api/admin/site-config".equals(JH_lv_path)) {
    send(JH_lv_exchange, 200, JsonUtil.toJson(JH_gv_siteService.getSiteConfig()));
    return;
   }
   if ("POST".equalsIgnoreCase(JH_lv_exchange.getRequestMethod()) && "/api/admin/categories".equals(JH_lv_path)) {
    String JH_lv_body = readBody(JH_lv_exchange);
    NavCategory JH_lv_category = JH_gv_siteService.createCategory(
     JsonUtil.readString(JH_lv_body, "slug"),
     JsonUtil.readString(JH_lv_body, "label"),
     JsonUtil.readString(JH_lv_body, "description"),
     JsonUtil.readInt(JH_lv_body, "sortOrder"),
     JsonUtil.readBoolean(JH_lv_body, "visible")
    );
    send(JH_lv_exchange, 200, JsonUtil.toJson(JH_lv_category));
    return;
   }
   if ("PUT".equalsIgnoreCase(JH_lv_exchange.getRequestMethod()) && JH_lv_path.startsWith("/api/admin/categories/")) {
    String JH_lv_body = readBody(JH_lv_exchange);
    NavCategory JH_lv_category = JH_gv_siteService.updateCategory(
     Long.parseLong(JH_lv_path.substring("/api/admin/categories/".length())),
     JsonUtil.readString(JH_lv_body, "slug"),
     JsonUtil.readString(JH_lv_body, "label"),
     JsonUtil.readString(JH_lv_body, "description"),
     JsonUtil.readInt(JH_lv_body, "sortOrder"),
     JsonUtil.readBoolean(JH_lv_body, "visible")
    );
    send(JH_lv_exchange, 200, JsonUtil.toJson(JH_lv_category));
    return;
   }
   if ("DELETE".equalsIgnoreCase(JH_lv_exchange.getRequestMethod()) && JH_lv_path.startsWith("/api/admin/categories/")) {
    JH_gv_siteService.deleteCategory(Long.parseLong(JH_lv_path.substring("/api/admin/categories/".length())));
    send(JH_lv_exchange, 200, "{\"success\":true}");
    return;
   }
   if ("PUT".equalsIgnoreCase(JH_lv_exchange.getRequestMethod()) && JH_lv_path.startsWith("/api/admin/pages/")) {
    String JH_lv_body = readBody(JH_lv_exchange);
    PageContent JH_lv_pageContent = JH_gv_siteService.updatePage(
     JH_lv_path.substring("/api/admin/pages/".length()),
     JsonUtil.readString(JH_lv_body, "title"),
     JsonUtil.readString(JH_lv_body, "subtitle"),
     JsonUtil.readString(JH_lv_body, "body"),
     JsonUtil.readString(JH_lv_body, "imageUrl"),
     JsonUtil.readString(JH_lv_body, "highlight")
    );
    send(JH_lv_exchange, 200, JsonUtil.toJson(JH_lv_pageContent));
    return;
   }

   send(JH_lv_exchange, 404, JsonUtil.error("요청 경로를 찾을 수 없습니다."));
  } catch (IllegalArgumentException JH_lv_exception) {
   send(JH_lv_exchange, 400, JsonUtil.error(JH_lv_exception.getMessage()));
  } catch (SQLException JH_lv_exception) {
   send(JH_lv_exchange, 500, JsonUtil.error("MySQL 처리 중 오류가 발생했습니다. 연결 정보와 드라이버를 확인해 주세요."));
  }
 }

 private String readBody(HttpExchange JH_lv_exchange) throws IOException {
  try (InputStream JH_lv_inputStream = JH_lv_exchange.getRequestBody()) {
   return new String(JH_lv_inputStream.readAllBytes(), StandardCharsets.UTF_8);
  }
 }

 private void send(HttpExchange JH_lv_exchange, int JH_lv_statusCode, String JH_lv_body) throws IOException {
  byte[] JH_lv_bytes = JH_lv_body.getBytes(StandardCharsets.UTF_8);
  JH_lv_exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
  JH_lv_exchange.sendResponseHeaders(JH_lv_statusCode, JH_lv_bytes.length);
  JH_lv_exchange.getResponseBody().write(JH_lv_bytes);
  JH_lv_exchange.close();
 }

 private void addCors(HttpExchange JH_lv_exchange) {
  JH_lv_exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
  JH_lv_exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type, X-Admin-Token");
  JH_lv_exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
 }
}
