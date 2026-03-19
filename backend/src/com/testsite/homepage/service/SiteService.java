package com.testsite.homepage.service;

import com.testsite.homepage.model.NavCategory;
import com.testsite.homepage.model.PageContent;
import com.testsite.homepage.model.SiteConfig;
import com.testsite.homepage.repository.SiteRepository;
import java.sql.SQLException;

public class SiteService {
 private final SiteRepository JH_gv_siteRepository;

 public SiteService(SiteRepository JH_lv_siteRepository) {
  JH_gv_siteRepository = JH_lv_siteRepository;
 }

 public SiteConfig getSiteConfig() throws SQLException {
  return JH_gv_siteRepository.getSiteConfig();
 }

 public PageContent getPage(String JH_lv_pageKey) throws SQLException {
  return JH_gv_siteRepository.getPage(JH_lv_pageKey);
 }

 public NavCategory createCategory(String JH_lv_slug, String JH_lv_label, String JH_lv_description, int JH_lv_sortOrder, boolean JH_lv_visible) throws SQLException {
  return JH_gv_siteRepository.createCategory(JH_lv_slug, JH_lv_label, JH_lv_description, JH_lv_sortOrder, JH_lv_visible);
 }

 public NavCategory updateCategory(long JH_lv_id, String JH_lv_slug, String JH_lv_label, String JH_lv_description, int JH_lv_sortOrder, boolean JH_lv_visible) throws SQLException {
  return JH_gv_siteRepository.updateCategory(JH_lv_id, JH_lv_slug, JH_lv_label, JH_lv_description, JH_lv_sortOrder, JH_lv_visible);
 }

 public void deleteCategory(long JH_lv_id) throws SQLException {
  JH_gv_siteRepository.deleteCategory(JH_lv_id);
 }

 public PageContent updatePage(String JH_lv_pageKey, String JH_lv_title, String JH_lv_subtitle, String JH_lv_body, String JH_lv_imageUrl, String JH_lv_highlight) throws SQLException {
  return JH_gv_siteRepository.updatePage(JH_lv_pageKey, JH_lv_title, JH_lv_subtitle, JH_lv_body, JH_lv_imageUrl, JH_lv_highlight);
 }
}
