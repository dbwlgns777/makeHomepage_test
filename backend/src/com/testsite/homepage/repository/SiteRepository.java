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
    private final ConnectionFactory connectionFactory;

    public SiteRepository(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    public SiteConfig getSiteConfig() throws SQLException {
        try (Connection connection = connectionFactory.openSchemaConnection()) {
            SiteConfig siteConfig = readSiteConfig(connection);
            List<NavCategory> categories = readCategories(connection);
            siteConfig.setCategories(categories);
            siteConfig.setPages(readPages(connection, categories));
            return siteConfig;
        }
    }

    public PageContent getPage(String pageKey) throws SQLException {
        try (Connection connection = connectionFactory.openSchemaConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT page_key, title, subtitle, body, image_url, highlight FROM page_content WHERE page_key = ?")) {
            statement.setString(1, pageKey);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new IllegalArgumentException("페이지를 찾을 수 없습니다.");
                }
                return mapPage(resultSet);
            }
        }
    }

    public NavCategory createCategory(String slug, String label, String description, int sortOrder, boolean visible) throws SQLException {
        validateSlug(slug, -1L);
        try (Connection connection = connectionFactory.openSchemaConnection()) {
            try (PreparedStatement statement = connection.prepareStatement("""
                    INSERT INTO nav_category (slug, label, description, sort_order, visible)
                    VALUES (?, ?, ?, ?, ?)
                    """, PreparedStatement.RETURN_GENERATED_KEYS)) {
                statement.setString(1, slug);
                statement.setString(2, label);
                statement.setString(3, description);
                statement.setInt(4, sortOrder);
                statement.setBoolean(5, visible);
                statement.executeUpdate();
                long id;
                try (ResultSet generatedKeys = statement.getGeneratedKeys()) {
                    generatedKeys.next();
                    id = generatedKeys.getLong(1);
                }
                createDefaultPage(connection, slug, label, description);
                return new NavCategory(id, slug, label, description, sortOrder, visible);
            }
        }
    }

    public NavCategory updateCategory(long id, String slug, String label, String description, int sortOrder, boolean visible) throws SQLException {
        validateSlug(slug, id);
        try (Connection connection = connectionFactory.openSchemaConnection()) {
            String currentSlug = readCategorySlug(connection, id);
            try (PreparedStatement statement = connection.prepareStatement("""
                    UPDATE nav_category
                    SET slug = ?, label = ?, description = ?, sort_order = ?, visible = ?
                    WHERE id = ?
                    """)) {
                statement.setString(1, slug);
                statement.setString(2, label);
                statement.setString(3, description);
                statement.setInt(4, sortOrder);
                statement.setBoolean(5, visible);
                statement.setLong(6, id);
                if (statement.executeUpdate() == 0) {
                    throw new IllegalArgumentException("카테고리를 찾을 수 없습니다.");
                }
            }
            if (!currentSlug.equals(slug)) {
                try (PreparedStatement statement = connection.prepareStatement("UPDATE page_content SET page_key = ? WHERE page_key = ?")) {
                    statement.setString(1, slug);
                    statement.setString(2, currentSlug);
                    statement.executeUpdate();
                }
            }
            return new NavCategory(id, slug, label, description, sortOrder, visible);
        }
    }

    public void deleteCategory(long id) throws SQLException {
        try (Connection connection = connectionFactory.openSchemaConnection()) {
            String slug = readCategorySlug(connection, id);
            try (PreparedStatement deleteCategory = connection.prepareStatement("DELETE FROM nav_category WHERE id = ?");
                 PreparedStatement deletePage = connection.prepareStatement("DELETE FROM page_content WHERE page_key = ?")) {
                deleteCategory.setLong(1, id);
                deleteCategory.executeUpdate();
                deletePage.setString(1, slug);
                deletePage.executeUpdate();
            }
        }
    }

    public PageContent updatePage(String pageKey, String title, String subtitle, String body, String imageUrl, String highlight) throws SQLException {
        try (Connection connection = connectionFactory.openSchemaConnection();
             PreparedStatement statement = connection.prepareStatement("""
                     UPDATE page_content
                     SET title = ?, subtitle = ?, body = ?, image_url = ?, highlight = ?
                     WHERE page_key = ?
                     """)) {
            statement.setString(1, title);
            statement.setString(2, subtitle);
            statement.setString(3, body);
            statement.setString(4, imageUrl);
            statement.setString(5, highlight);
            statement.setString(6, pageKey);
            if (statement.executeUpdate() == 0) {
                throw new IllegalArgumentException("페이지를 찾을 수 없습니다.");
            }
            return new PageContent(pageKey, title, subtitle, body, imageUrl, highlight);
        }
    }

    private SiteConfig readSiteConfig(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT company_name, hero_title, hero_subtitle, hero_image_url FROM site_config ORDER BY id ASC LIMIT 1");
             ResultSet resultSet = statement.executeQuery()) {
            if (!resultSet.next()) {
                throw new IllegalArgumentException("사이트 기본 설정을 찾을 수 없습니다.");
            }
            SiteConfig siteConfig = new SiteConfig();
            siteConfig.setCompanyName(resultSet.getString("company_name"));
            siteConfig.setHeroTitle(resultSet.getString("hero_title"));
            siteConfig.setHeroSubtitle(resultSet.getString("hero_subtitle"));
            siteConfig.setHeroImageUrl(resultSet.getString("hero_image_url"));
            return siteConfig;
        }
    }

    private List<NavCategory> readCategories(Connection connection) throws SQLException {
        List<NavCategory> categories = new ArrayList<>();
        try (PreparedStatement statement = connection.prepareStatement("SELECT id, slug, label, description, sort_order, visible FROM nav_category ORDER BY sort_order ASC, id ASC");
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                categories.add(new NavCategory(
                        resultSet.getLong("id"),
                        resultSet.getString("slug"),
                        resultSet.getString("label"),
                        resultSet.getString("description"),
                        resultSet.getInt("sort_order"),
                        resultSet.getBoolean("visible")
                ));
            }
        }
        return categories;
    }

    private Map<String, PageContent> readPages(Connection connection, List<NavCategory> categories) throws SQLException {
        Map<String, PageContent> pages = new LinkedHashMap<>();
        try (PreparedStatement homeStatement = connection.prepareStatement("SELECT page_key, title, subtitle, body, image_url, highlight FROM page_content WHERE page_key = 'home'");
             ResultSet homeResult = homeStatement.executeQuery()) {
            if (homeResult.next()) {
                PageContent home = mapPage(homeResult);
                pages.put(home.getPageKey(), home);
            }
        }
        try (PreparedStatement statement = connection.prepareStatement("SELECT page_key, title, subtitle, body, image_url, highlight FROM page_content WHERE page_key = ?")) {
            for (NavCategory category : categories) {
                statement.setString(1, category.getSlug());
                try (ResultSet resultSet = statement.executeQuery()) {
                    if (resultSet.next()) {
                        PageContent pageContent = mapPage(resultSet);
                        pages.put(pageContent.getPageKey(), pageContent);
                    }
                }
            }
        }
        return pages;
    }

    private String readCategorySlug(Connection connection, long id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("SELECT slug FROM nav_category WHERE id = ?")) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new IllegalArgumentException("카테고리를 찾을 수 없습니다.");
                }
                return resultSet.getString("slug");
            }
        }
    }

    private void createDefaultPage(Connection connection, String slug, String label, String description) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("""
                INSERT INTO page_content (page_key, title, subtitle, body, image_url, highlight)
                VALUES (?, ?, ?, ?, ?, ?)
                """)) {
            statement.setString(1, slug);
            statement.setString(2, label);
            statement.setString(3, description);
            statement.setString(4, "새 카테고리 본문을 입력해 주세요.");
            statement.setString(5, "https://images.unsplash.com/photo-1520607162513-77705c0f0d4a?auto=format&fit=crop&w=1200&q=80");
            statement.setString(6, "새로운 카테고리");
            statement.executeUpdate();
        }
    }

    private void validateSlug(String slug, long currentId) throws SQLException {
        if ("home".equals(slug)) {
            throw new IllegalArgumentException("사용할 수 없는 slug 입니다.");
        }
        try (Connection connection = connectionFactory.openSchemaConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT id FROM nav_category WHERE slug = ?")) {
            statement.setString(1, slug);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next() && resultSet.getLong("id") != currentId) {
                    throw new IllegalArgumentException("사용할 수 없는 slug 입니다.");
                }
            }
        }
    }

    private PageContent mapPage(ResultSet resultSet) throws SQLException {
        return new PageContent(
                resultSet.getString("page_key"),
                resultSet.getString("title"),
                resultSet.getString("subtitle"),
                resultSet.getString("body"),
                resultSet.getString("image_url"),
                resultSet.getString("highlight")
        );
    }
}
