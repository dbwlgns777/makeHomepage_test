package com.testsite.homepage.model;

import java.io.Serializable;

public class NavCategory implements Serializable {
    private long id;
    private String slug;
    private String label;
    private String description;
    private int sortOrder;
    private boolean visible;

    public NavCategory() {
    }

    public NavCategory(long id, String slug, String label, String description, int sortOrder, boolean visible) {
        this.id = id;
        this.slug = slug;
        this.label = label;
        this.description = description;
        this.sortOrder = sortOrder;
        this.visible = visible;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getSlug() { return slug; }
    public void setSlug(String slug) { this.slug = slug; }
    public String getLabel() { return label; }
    public void setLabel(String label) { this.label = label; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public int getSortOrder() { return sortOrder; }
    public void setSortOrder(int sortOrder) { this.sortOrder = sortOrder; }
    public boolean isVisible() { return visible; }
    public void setVisible(boolean visible) { this.visible = visible; }
}
