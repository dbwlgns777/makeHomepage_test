package com.testsite.homepage.model;

public class NavCategory {
 private long JH_gv_id;
 private String JH_gv_slug;
 private String JH_gv_label;
 private String JH_gv_description;
 private int JH_gv_sortOrder;
 private boolean JH_gv_visible;

 public NavCategory() {
 }

 public NavCategory(long JH_lv_id, String JH_lv_slug, String JH_lv_label, String JH_lv_description, int JH_lv_sortOrder, boolean JH_lv_visible) {
  JH_gv_id = JH_lv_id;
  JH_gv_slug = JH_lv_slug;
  JH_gv_label = JH_lv_label;
  JH_gv_description = JH_lv_description;
  JH_gv_sortOrder = JH_lv_sortOrder;
  JH_gv_visible = JH_lv_visible;
 }

 public long getId() {
  return JH_gv_id;
 }

 public void setId(long JH_lv_id) {
  JH_gv_id = JH_lv_id;
 }

 public String getSlug() {
  return JH_gv_slug;
 }

 public void setSlug(String JH_lv_slug) {
  JH_gv_slug = JH_lv_slug;
 }

 public String getLabel() {
  return JH_gv_label;
 }

 public void setLabel(String JH_lv_label) {
  JH_gv_label = JH_lv_label;
 }

 public String getDescription() {
  return JH_gv_description;
 }

 public void setDescription(String JH_lv_description) {
  JH_gv_description = JH_lv_description;
 }

 public int getSortOrder() {
  return JH_gv_sortOrder;
 }

 public void setSortOrder(int JH_lv_sortOrder) {
  JH_gv_sortOrder = JH_lv_sortOrder;
 }

 public boolean isVisible() {
  return JH_gv_visible;
 }

 public void setVisible(boolean JH_lv_visible) {
  JH_gv_visible = JH_lv_visible;
 }
}
