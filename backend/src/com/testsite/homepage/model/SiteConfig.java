package com.testsite.homepage.model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SiteConfig {
 private String JH_gv_companyName;
 private String JH_gv_heroTitle;
 private String JH_gv_heroSubtitle;
 private String JH_gv_heroImageUrl;
 private List<NavCategory> JH_gv_categories;
 private Map<String, PageContent> JH_gv_pages = new LinkedHashMap<>();

 public String getCompanyName() {
  return JH_gv_companyName;
 }

 public void setCompanyName(String JH_lv_companyName) {
  JH_gv_companyName = JH_lv_companyName;
 }

 public String getHeroTitle() {
  return JH_gv_heroTitle;
 }

 public void setHeroTitle(String JH_lv_heroTitle) {
  JH_gv_heroTitle = JH_lv_heroTitle;
 }

 public String getHeroSubtitle() {
  return JH_gv_heroSubtitle;
 }

 public void setHeroSubtitle(String JH_lv_heroSubtitle) {
  JH_gv_heroSubtitle = JH_lv_heroSubtitle;
 }

 public String getHeroImageUrl() {
  return JH_gv_heroImageUrl;
 }

 public void setHeroImageUrl(String JH_lv_heroImageUrl) {
  JH_gv_heroImageUrl = JH_lv_heroImageUrl;
 }

 public List<NavCategory> getCategories() {
  return JH_gv_categories;
 }

 public void setCategories(List<NavCategory> JH_lv_categories) {
  JH_gv_categories = JH_lv_categories;
 }

 public Map<String, PageContent> getPages() {
  return JH_gv_pages;
 }

 public void setPages(Map<String, PageContent> JH_lv_pages) {
  JH_gv_pages = JH_lv_pages;
 }
}
