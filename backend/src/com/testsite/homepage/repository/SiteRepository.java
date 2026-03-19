package com.testsite.homepage.repository;

import com.testsite.homepage.model.NavCategory;
import com.testsite.homepage.model.PageContent;
import com.testsite.homepage.model.SiteConfig;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SiteRepository {
 private final ConnectionFactory JH_gv_connectionFactory;

 public SiteRepository(ConnectionFactory JH_lv_connectionFactory) {
  JH_gv_connectionFactory = JH_lv_connectionFactory;
 }

 public SiteConfig getSiteConfig() throws SQLException {
  try (Connection JH_lv_connection = JH_gv_connectionFactory.openSchemaConnection()) {
   SiteConfig JH_lv_siteConfig = readSiteConfig(JH_lv_connection);
   List<NavCategory> JH_lv_categories = readCategories(JH_lv_connection);
   JH_lv_siteConfig.setCategories(JH_lv_categories);
   JH_lv_siteConfig.setPages(readPages(JH_lv_connection, JH_lv_categories));
   return JH_lv_siteConfig;
  }
 }

 public PageContent getPage(String JH_lv_pageKey) throws SQLException {
  try (
   Connection JH_lv_connection = JH_gv_connectionFactory.openSchemaConnection();
   PreparedStatement JH_lv_statement = JH_lv_connection.prepareStatement("SELECT page_key, title, subtitle, body, image_url, highlight FROM page_content WHERE page_key = ?")
  ) {
   JH_lv_statement.setString(1, JH_lv_pageKey);
   try (ResultSet JH_lv_resultSet = JH_lv_statement.executeQuery()) {
    if (!JH_lv_resultSet.next()) {
     throw new IllegalArgumentException("페이지를 찾을 수 없습니다.");
    }
    return mapPage(JH_lv_resultSet);
   }
  }
 }

 public NavCategory createCategory(String JH_lv_slug, String JH_lv_label, String JH_lv_description, int JH_lv_sortOrder, boolean JH_lv_visible) throws SQLException {
  validateSlug(JH_lv_slug, -1L);
  try (Connection JH_lv_connection = JH_gv_connectionFactory.openSchemaConnection()) {
   try (PreparedStatement JH_lv_statement = JH_lv_connection.prepareStatement("""
INSERT INTO nav_category (slug, label, description, sort_order, visible)
VALUES (?, ?, ?, ?, ?)
""", PreparedStatement.RETURN_GENERATED_KEYS)) {
    JH_lv_statement.setString(1, JH_lv_slug);
    JH_lv_statement.setString(2, JH_lv_label);
    JH_lv_statement.setString(3, JH_lv_description);
    JH_lv_statement.setInt(4, JH_lv_sortOrder);
    JH_lv_statement.setBoolean(5, JH_lv_visible);
    JH_lv_statement.executeUpdate();
    long JH_lv_id;
    try (ResultSet JH_lv_generatedKeys = JH_lv_statement.getGeneratedKeys()) {
     JH_lv_generatedKeys.next();
     JH_lv_id = JH_lv_generatedKeys.getLong(1);
    }
    createDefaultPage(JH_lv_connection, JH_lv_slug, JH_lv_label, JH_lv_description);
    return new NavCategory(JH_lv_id, JH_lv_slug, JH_lv_label, JH_lv_description, JH_lv_sortOrder, JH_lv_visible);
   }
  }
 }

 public NavCategory updateCategory(long JH_lv_id, String JH_lv_slug, String JH_lv_label, String JH_lv_description, int JH_lv_sortOrder, boolean JH_lv_visible) throws SQLException {
  validateSlug(JH_lv_slug, JH_lv_id);
  try (Connection JH_lv_connection = JH_gv_connectionFactory.openSchemaConnection()) {
   String JH_lv_currentSlug = readCategorySlug(JH_lv_connection, JH_lv_id);
   try (PreparedStatement JH_lv_statement = JH_lv_connection.prepareStatement("""
UPDATE nav_category
SET slug = ?, label = ?, description = ?, sort_order = ?, visible = ?
WHERE id = ?
""")) {
    JH_lv_statement.setString(1, JH_lv_slug);
    JH_lv_statement.setString(2, JH_lv_label);
    JH_lv_statement.setString(3, JH_lv_description);
    JH_lv_statement.setInt(4, JH_lv_sortOrder);
    JH_lv_statement.setBoolean(5, JH_lv_visible);
    JH_lv_statement.setLong(6, JH_lv_id);
    if (JH_lv_statement.executeUpdate() == 0) {
     throw new IllegalArgumentException("카테고리를 찾을 수 없습니다.");
    }
   }
   if (!JH_lv_currentSlug.equals(JH_lv_slug)) {
    try (PreparedStatement JH_lv_statement = JH_lv_connection.prepareStatement("UPDATE page_content SET page_key = ? WHERE page_key = ?")) {
     JH_lv_statement.setString(1, JH_lv_slug);
     JH_lv_statement.setString(2, JH_lv_currentSlug);
     JH_lv_statement.executeUpdate();
    }
   }
   return new NavCategory(JH_lv_id, JH_lv_slug, JH_lv_label, JH_lv_description, JH_lv_sortOrder, JH_lv_visible);
  }
 }

 public void deleteCategory(long JH_lv_id) throws SQLException {
  try (Connection JH_lv_connection = JH_gv_connectionFactory.openSchemaConnection()) {
   String JH_lv_slug = readCategorySlug(JH_lv_connection, JH_lv_id);
   try (
    PreparedStatement JH_lv_deleteCategory = JH_lv_connection.prepareStatement("DELETE FROM nav_category WHERE id = ?");
    PreparedStatement JH_lv_deletePage = JH_lv_connection.prepareStatement("DELETE FROM page_content WHERE page_key = ?")
   ) {
    JH_lv_deleteCategory.setLong(1, JH_lv_id);
    JH_lv_deleteCategory.executeUpdate();
    JH_lv_deletePage.setString(1, JH_lv_slug);
    JH_lv_deletePage.executeUpdate();
   }
  }
 }

 public PageContent updatePage(String JH_lv_pageKey, String JH_lv_title, String JH_lv_subtitle, String JH_lv_body, String JH_lv_imageUrl, String JH_lv_highlight) throws SQLException {
  try (
   Connection JH_lv_connection = JH_gv_connectionFactory.openSchemaConnection();
   PreparedStatement JH_lv_statement = JH_lv_connection.prepareStatement("""
UPDATE page_content
SET title = ?, subtitle = ?, body = ?, image_url = ?, highlight = ?
WHERE page_key = ?
""")
  ) {
   JH_lv_statement.setString(1, JH_lv_title);
   JH_lv_statement.setString(2, JH_lv_subtitle);
   JH_lv_statement.setString(3, JH_lv_body);
   JH_lv_statement.setString(4, JH_lv_imageUrl);
   JH_lv_statement.setString(5, JH_lv_highlight);
   JH_lv_statement.setString(6, JH_lv_pageKey);
   if (JH_lv_statement.executeUpdate() == 0) {
    throw new IllegalArgumentException("페이지를 찾을 수 없습니다.");
   }
   return new PageContent(JH_lv_pageKey, JH_lv_title, JH_lv_subtitle, JH_lv_body, JH_lv_imageUrl, JH_lv_highlight);
  }
 }

 private SiteConfig readSiteConfig(Connection JH_lv_connection) throws SQLException {
  try (
   PreparedStatement JH_lv_statement = JH_lv_connection.prepareStatement("SELECT company_name, hero_title, hero_subtitle, hero_image_url FROM site_config ORDER BY id ASC LIMIT 1");
   ResultSet JH_lv_resultSet = JH_lv_statement.executeQuery()
  ) {
   if (!JH_lv_resultSet.next()) {
    throw new IllegalArgumentException("사이트 기본 설정을 찾을 수 없습니다.");
   }
   SiteConfig JH_lv_siteConfig = new SiteConfig();
   JH_lv_siteConfig.setCompanyName(JH_lv_resultSet.getString("company_name"));
   JH_lv_siteConfig.setHeroTitle(JH_lv_resultSet.getString("hero_title"));
   JH_lv_siteConfig.setHeroSubtitle(JH_lv_resultSet.getString("hero_subtitle"));
   JH_lv_siteConfig.setHeroImageUrl(JH_lv_resultSet.getString("hero_image_url"));
   return JH_lv_siteConfig;
  }
 }

 private List<NavCategory> readCategories(Connection JH_lv_connection) throws SQLException {
  List<NavCategory> JH_lv_categories = new ArrayList<>();
  try (
   PreparedStatement JH_lv_statement = JH_lv_connection.prepareStatement("SELECT id, slug, label, description, sort_order, visible FROM nav_category ORDER BY sort_order ASC, id ASC");
   ResultSet JH_lv_resultSet = JH_lv_statement.executeQuery()
  ) {
   while (JH_lv_resultSet.next()) {
    JH_lv_categories.add(new NavCategory(
     JH_lv_resultSet.getLong("id"),
     JH_lv_resultSet.getString("slug"),
     JH_lv_resultSet.getString("label"),
     JH_lv_resultSet.getString("description"),
     JH_lv_resultSet.getInt("sort_order"),
     JH_lv_resultSet.getBoolean("visible")
    ));
   }
  }
  return JH_lv_categories;
 }

 private Map<String, PageContent> readPages(Connection JH_lv_connection, List<NavCategory> JH_lv_categories) throws SQLException {
  Map<String, PageContent> JH_lv_pages = new LinkedHashMap<>();
  try (
   PreparedStatement JH_lv_homeStatement = JH_lv_connection.prepareStatement("SELECT page_key, title, subtitle, body, image_url, highlight FROM page_content WHERE page_key = 'home'");
   ResultSet JH_lv_homeResult = JH_lv_homeStatement.executeQuery()
  ) {
   if (JH_lv_homeResult.next()) {
    PageContent JH_lv_home = mapPage(JH_lv_homeResult);
    JH_lv_pages.put(JH_lv_home.getPageKey(), JH_lv_home);
   }
  }
  try (PreparedStatement JH_lv_statement = JH_lv_connection.prepareStatement("SELECT page_key, title, subtitle, body, image_url, highlight FROM page_content WHERE page_key = ?")) {
   for (NavCategory JH_lv_category : JH_lv_categories) {
    JH_lv_statement.setString(1, JH_lv_category.getSlug());
    try (ResultSet JH_lv_resultSet = JH_lv_statement.executeQuery()) {
     if (JH_lv_resultSet.next()) {
      PageContent JH_lv_pageContent = mapPage(JH_lv_resultSet);
      JH_lv_pages.put(JH_lv_pageContent.getPageKey(), JH_lv_pageContent);
     }
    }
   }
  }
  return JH_lv_pages;
 }

 private String readCategorySlug(Connection JH_lv_connection, long JH_lv_id) throws SQLException {
  try (PreparedStatement JH_lv_statement = JH_lv_connection.prepareStatement("SELECT slug FROM nav_category WHERE id = ?")) {
   JH_lv_statement.setLong(1, JH_lv_id);
   try (ResultSet JH_lv_resultSet = JH_lv_statement.executeQuery()) {
    if (!JH_lv_resultSet.next()) {
     throw new IllegalArgumentException("카테고리를 찾을 수 없습니다.");
    }
    return JH_lv_resultSet.getString("slug");
   }
  }
 }

 private void createDefaultPage(Connection JH_lv_connection, String JH_lv_slug, String JH_lv_label, String JH_lv_description) throws SQLException {
  try (PreparedStatement JH_lv_statement = JH_lv_connection.prepareStatement("""
INSERT INTO page_content (page_key, title, subtitle, body, image_url, highlight)
VALUES (?, ?, ?, ?, ?, ?)
""")) {
   JH_lv_statement.setString(1, JH_lv_slug);
   JH_lv_statement.setString(2, JH_lv_label);
   JH_lv_statement.setString(3, JH_lv_description);
   JH_lv_statement.setString(4, "새 카테고리 본문을 입력해 주세요.");
   JH_lv_statement.setString(5, "https://images.unsplash.com/photo-1520607162513-77705c0f0d4a?auto=format&fit=crop&w=1200&q=80");
   JH_lv_statement.setString(6, "새로운 카테고리");
   JH_lv_statement.executeUpdate();
  }
 }

 private void validateSlug(String JH_lv_slug, long JH_lv_currentId) throws SQLException {
  if ("home".equals(JH_lv_slug)) {
   throw new IllegalArgumentException("사용할 수 없는 slug 입니다.");
  }
  try (
   Connection JH_lv_connection = JH_gv_connectionFactory.openSchemaConnection();
   PreparedStatement JH_lv_statement = JH_lv_connection.prepareStatement("SELECT id FROM nav_category WHERE slug = ?")
  ) {
   JH_lv_statement.setString(1, JH_lv_slug);
   try (ResultSet JH_lv_resultSet = JH_lv_statement.executeQuery()) {
    if (JH_lv_resultSet.next() && JH_lv_resultSet.getLong("id") != JH_lv_currentId) {
     throw new IllegalArgumentException("사용할 수 없는 slug 입니다.");
    }
   }
  }
 }

 private PageContent mapPage(ResultSet JH_lv_resultSet) throws SQLException {
  return new PageContent(
   JH_lv_resultSet.getString("page_key"),
   JH_lv_resultSet.getString("title"),
   JH_lv_resultSet.getString("subtitle"),
   JH_lv_resultSet.getString("body"),
   JH_lv_resultSet.getString("image_url"),
   JH_lv_resultSet.getString("highlight")
  );
 }
}
