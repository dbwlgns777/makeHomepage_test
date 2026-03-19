package com.testsite.homepage.model;

import java.io.Serializable;

public class PageContent implements Serializable {
    private String pageKey;
    private String title;
    private String subtitle;
    private String body;
    private String imageUrl;
    private String highlight;

    public PageContent() {
    }

    public PageContent(String pageKey, String title, String subtitle, String body, String imageUrl, String highlight) {
        this.pageKey = pageKey;
        this.title = title;
        this.subtitle = subtitle;
        this.body = body;
        this.imageUrl = imageUrl;
        this.highlight = highlight;
    }

    public String getPageKey() { return pageKey; }
    public void setPageKey(String pageKey) { this.pageKey = pageKey; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getSubtitle() { return subtitle; }
    public void setSubtitle(String subtitle) { this.subtitle = subtitle; }
    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public String getHighlight() { return highlight; }
    public void setHighlight(String highlight) { this.highlight = highlight; }
}
