package com.testsite.homepage.service;

import com.testsite.homepage.model.NavCategory;
import com.testsite.homepage.model.PageContent;
import com.testsite.homepage.model.SiteConfig;
import com.testsite.homepage.repository.SiteRepository;
import java.sql.SQLException;

public class SiteService {
    private final SiteRepository siteRepository;

    public SiteService(SiteRepository siteRepository) {
        this.siteRepository = siteRepository;
    }

    public SiteConfig getSiteConfig() throws SQLException {
        return siteRepository.getSiteConfig();
    }

    public PageContent getPage(String pageKey) throws SQLException {
        return siteRepository.getPage(pageKey);
    }

    public NavCategory createCategory(String slug, String label, String description, int sortOrder, boolean visible) throws SQLException {
        return siteRepository.createCategory(slug, label, description, sortOrder, visible);
    }

    public NavCategory updateCategory(long id, String slug, String label, String description, int sortOrder, boolean visible) throws SQLException {
        return siteRepository.updateCategory(id, slug, label, description, sortOrder, visible);
    }

    public void deleteCategory(long id) throws SQLException {
        siteRepository.deleteCategory(id);
    }

    public PageContent updatePage(String pageKey, String title, String subtitle, String body, String imageUrl, String highlight) throws SQLException {
        return siteRepository.updatePage(pageKey, title, subtitle, body, imageUrl, highlight);
    }
}
