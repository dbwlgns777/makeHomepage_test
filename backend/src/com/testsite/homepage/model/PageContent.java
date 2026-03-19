package com.testsite.homepage.model;

public class PageContent {
 private String JH_gv_pageKey;
 private String JH_gv_title;
 private String JH_gv_subtitle;
 private String JH_gv_body;
 private String JH_gv_imageUrl;
 private String JH_gv_highlight;

 public PageContent() {
 }

 public PageContent(String JH_lv_pageKey, String JH_lv_title, String JH_lv_subtitle, String JH_lv_body, String JH_lv_imageUrl, String JH_lv_highlight) {
  JH_gv_pageKey = JH_lv_pageKey;
  JH_gv_title = JH_lv_title;
  JH_gv_subtitle = JH_lv_subtitle;
  JH_gv_body = JH_lv_body;
  JH_gv_imageUrl = JH_lv_imageUrl;
  JH_gv_highlight = JH_lv_highlight;
 }

 public String getPageKey() {
  return JH_gv_pageKey;
 }

 public void setPageKey(String JH_lv_pageKey) {
  JH_gv_pageKey = JH_lv_pageKey;
 }

 public String getTitle() {
  return JH_gv_title;
 }

 public void setTitle(String JH_lv_title) {
  JH_gv_title = JH_lv_title;
 }

 public String getSubtitle() {
  return JH_gv_subtitle;
 }

 public void setSubtitle(String JH_lv_subtitle) {
  JH_gv_subtitle = JH_lv_subtitle;
 }

 public String getBody() {
  return JH_gv_body;
 }

 public void setBody(String JH_lv_body) {
  JH_gv_body = JH_lv_body;
 }

 public String getImageUrl() {
  return JH_gv_imageUrl;
 }

 public void setImageUrl(String JH_lv_imageUrl) {
  JH_gv_imageUrl = JH_lv_imageUrl;
 }

 public String getHighlight() {
  return JH_gv_highlight;
 }

 public void setHighlight(String JH_lv_highlight) {
  JH_gv_highlight = JH_lv_highlight;
 }
}
