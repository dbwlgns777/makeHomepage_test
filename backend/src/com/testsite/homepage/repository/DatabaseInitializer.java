package com.testsite.homepage.repository;

import com.testsite.homepage.config.DatabaseConfig;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {
    private final ConnectionFactory connectionFactory;

    public DatabaseInitializer(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    public void initialize() throws SQLException {
        createSchema();
        createTables();
        seedSiteConfig();
        seedCategories();
        seedPages();
        seedAdminAccount();
    }

    private void createSchema() throws SQLException {
        try (Connection connection = connectionFactory.openRootConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DatabaseConfig.SCHEMA + " CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
        }
    }

    private void createTables() throws SQLException {
        try (Connection connection = connectionFactory.openSchemaConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS site_config (
                        id BIGINT NOT NULL AUTO_INCREMENT,
                        company_name VARCHAR(100) NOT NULL,
                        hero_title VARCHAR(200) NOT NULL,
                        hero_subtitle VARCHAR(500) NOT NULL,
                        hero_image_url VARCHAR(500) NOT NULL,
                        created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                        PRIMARY KEY (id)
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
                    """);
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS nav_category (
                        id BIGINT NOT NULL AUTO_INCREMENT,
                        slug VARCHAR(100) NOT NULL,
                        label VARCHAR(100) NOT NULL,
                        description VARCHAR(500) NOT NULL,
                        sort_order INT NOT NULL,
                        visible BOOLEAN NOT NULL DEFAULT TRUE,
                        created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                        PRIMARY KEY (id),
                        UNIQUE KEY uk_nav_category_slug (slug)
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
                    """);
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS page_content (
                        page_key VARCHAR(100) NOT NULL,
                        title VARCHAR(200) NOT NULL,
                        subtitle VARCHAR(500) NOT NULL,
                        body TEXT NOT NULL,
                        image_url VARCHAR(500) NOT NULL,
                        highlight VARCHAR(200) NOT NULL,
                        created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                        PRIMARY KEY (page_key)
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
                    """);
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS admin_account (
                        id BIGINT NOT NULL AUTO_INCREMENT,
                        username VARCHAR(50) NOT NULL,
                        password VARCHAR(100) NOT NULL,
                        display_name VARCHAR(100) NOT NULL,
                        created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                        PRIMARY KEY (id),
                        UNIQUE KEY uk_admin_account_username (username)
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
                    """);
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS admin_session (
                        token VARCHAR(100) NOT NULL,
                        username VARCHAR(50) NOT NULL,
                        created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                        PRIMARY KEY (token)
                    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci
                    """);
        }
    }

    private void seedSiteConfig() throws SQLException {
        try (Connection connection = connectionFactory.openSchemaConnection()) {
            if (hasRows(connection, "SELECT COUNT(*) FROM site_config")) {
                return;
            }
            try (PreparedStatement statement = connection.prepareStatement("""
                    INSERT INTO site_config (company_name, hero_title, hero_subtitle, hero_image_url)
                    VALUES (?, ?, ?, ?)
                    """)) {
                statement.setString(1, "(주)테스트");
                statement.setString(2, "정밀 제조의 신뢰를 설계하는 기업");
                statement.setString(3, "메인 홈페이지, 회사소개, 제품소개, 고객센터를 유연하게 확장할 수 있는 기업 사이트 예시입니다.");
                statement.setString(4, "https://images.unsplash.com/photo-1497366754035-f200968a6e72?auto=format&fit=crop&w=1600&q=80");
                statement.executeUpdate();
            }
        }
    }

    private void seedCategories() throws SQLException {
        try (Connection connection = connectionFactory.openSchemaConnection()) {
            if (hasRows(connection, "SELECT COUNT(*) FROM nav_category")) {
                return;
            }
            insertCategory(connection, "company", "회사소개", "기업 비전과 핵심 역량을 소개합니다.", 1, true);
            insertCategory(connection, "products", "제품소개", "주요 제품군과 기술 경쟁력을 안내합니다.", 2, true);
            insertCategory(connection, "support", "고객센터", "문의 채널과 지원 절차를 제공합니다.", 3, true);
        }
    }

    private void seedPages() throws SQLException {
        try (Connection connection = connectionFactory.openSchemaConnection()) {
            if (hasRows(connection, "SELECT COUNT(*) FROM page_content")) {
                return;
            }
            insertPage(connection, "home", "스마트 생산의 기준을 세우는 메인 홈페이지", "제조 경쟁력, 회사 신뢰, 제품 소개를 한 화면에 담은 첫 인상 페이지입니다.",
                    "(주)테스트는 정밀 가공, 품질 관리, 고객 맞춤 대응을 중심으로 산업 현장의 요구에 맞는 생산 파트너십을 제공합니다. 현재 구조는 관리자에서 소개 문구와 메뉴를 즉시 수정할 수 있게 설계되어 추후 사업영역이나 자료실 메뉴도 쉽게 늘릴 수 있습니다.",
                    "https://images.unsplash.com/photo-1504384308090-c894fdcc538d?auto=format&fit=crop&w=1200&q=80", "현장 중심 생산관리");
            insertPage(connection, "company", "회사소개", "기술과 책임으로 신뢰를 쌓는 제조 파트너",
                    "기업 연혁, 비전, 핵심 가치, 품질 방침 같은 내용을 관리자에서 자유롭게 수정할 수 있도록 구성했습니다. 예시 이미지는 무료 이미지 링크를 사용하고 있어 언제든 다른 자료로 교체할 수 있습니다.",
                    "https://images.unsplash.com/photo-1517048676732-d65bc937f952?auto=format&fit=crop&w=1200&q=80", "책임 있는 품질 문화");
            insertPage(connection, "products", "제품소개", "고객 산업별로 확장 가능한 정밀 제품 라인업",
                    "산업용 부품, 주문형 가공품, 테스트용 모듈, 신규 사업 품목 등을 손쉽게 추가할 수 있는 예시 페이지입니다. 카테고리를 새로 만들면 해당 slug에 맞는 페이지가 자동 생성되어 관리 효율을 높입니다.",
                    "https://images.unsplash.com/photo-1581092160607-ee22731d8d3d?auto=format&fit=crop&w=1200&q=80", "맞춤형 제품 확장성");
            insertPage(connection, "support", "고객센터", "문의부터 사후지원까지 빠르게 연결되는 접점",
                    "대표 문의처, 이메일, 운영시간, FAQ, 유지보수 안내 등 고객 응대 중심 정보를 담을 수 있습니다. 관리자가 텍스트와 이미지 주소를 바로 수정하면 사용자 페이지에 즉시 반영됩니다.",
                    "https://images.unsplash.com/photo-1516321318423-f06f85e504b3?auto=format&fit=crop&w=1200&q=80", "빠른 응대 프로세스");
        }
    }

    private void seedAdminAccount() throws SQLException {
        try (Connection connection = connectionFactory.openSchemaConnection()) {
            if (hasRows(connection, "SELECT COUNT(*) FROM admin_account")) {
                return;
            }
            try (PreparedStatement statement = connection.prepareStatement("""
                    INSERT INTO admin_account (username, password, display_name)
                    VALUES (?, ?, ?)
                    """)) {
                statement.setString(1, DatabaseConfig.ADMIN_USERNAME);
                statement.setString(2, DatabaseConfig.ADMIN_PASSWORD);
                statement.setString(3, "테스트 관리자");
                statement.executeUpdate();
            }
        }
    }

    private void insertCategory(Connection connection, String slug, String label, String description, int sortOrder, boolean visible) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("""
                INSERT INTO nav_category (slug, label, description, sort_order, visible)
                VALUES (?, ?, ?, ?, ?)
                """)) {
            statement.setString(1, slug);
            statement.setString(2, label);
            statement.setString(3, description);
            statement.setInt(4, sortOrder);
            statement.setBoolean(5, visible);
            statement.executeUpdate();
        }
    }

    private void insertPage(Connection connection, String pageKey, String title, String subtitle, String body, String imageUrl, String highlight) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("""
                INSERT INTO page_content (page_key, title, subtitle, body, image_url, highlight)
                VALUES (?, ?, ?, ?, ?, ?)
                """)) {
            statement.setString(1, pageKey);
            statement.setString(2, title);
            statement.setString(3, subtitle);
            statement.setString(4, body);
            statement.setString(5, imageUrl);
            statement.setString(6, highlight);
            statement.executeUpdate();
        }
    }

    private boolean hasRows(Connection connection, String sql) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            resultSet.next();
            return resultSet.getInt(1) > 0;
        }
    }
}
