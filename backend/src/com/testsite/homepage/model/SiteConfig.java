package com.testsite.homepage.model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SiteConfig {
    private String companyName;
    private String heroTitle;
    private String heroSubtitle;
    private String heroImageUrl;
    private List<NavCategory> categories;
    private Map<String, PageContent> pages = new LinkedHashMap<>();

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public String getHeroTitle() { return heroTitle; }
    public void setHeroTitle(String heroTitle) { this.heroTitle = heroTitle; }
    public String getHeroSubtitle() { return heroSubtitle; }
    public void setHeroSubtitle(String heroSubtitle) { this.heroSubtitle = heroSubtitle; }
    public String getHeroImageUrl() { return heroImageUrl; }
    public void setHeroImageUrl(String heroImageUrl) { this.heroImageUrl = heroImageUrl; }
    public List<NavCategory> getCategories() { return categories; }
    public void setCategories(List<NavCategory> categories) { this.categories = categories; }
    public Map<String, PageContent> getPages() { return pages; }
    public void setPages(Map<String, PageContent> pages) { this.pages = pages; }
}
