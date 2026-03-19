package com.testsite.homepage.util;

import com.testsite.homepage.model.NavCategory;
import com.testsite.homepage.model.PageContent;
import com.testsite.homepage.model.SiteConfig;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class JsonUtil {
 private JsonUtil() {
 }

 public static String toJson(SiteConfig JH_lv_siteConfig) {
  StringBuilder JH_lv_builder = new StringBuilder();
  JH_lv_builder.append("{")
   .append(field("companyName", JH_lv_siteConfig.getCompanyName())).append(',')
   .append(field("heroTitle", JH_lv_siteConfig.getHeroTitle())).append(',')
   .append(field("heroSubtitle", JH_lv_siteConfig.getHeroSubtitle())).append(',')
   .append(field("heroImageUrl", JH_lv_siteConfig.getHeroImageUrl())).append(',')
   .append("\"categories\":").append(toJson(JH_lv_siteConfig.getCategories())).append(',')
   .append("\"pages\":").append(toJsonPages(JH_lv_siteConfig.getPages()))
   .append('}');
  return JH_lv_builder.toString();
 }

 public static String toJson(PageContent JH_lv_pageContent) {
  return "{" + field("pageKey", JH_lv_pageContent.getPageKey()) + ',' + field("title", JH_lv_pageContent.getTitle()) + ','
   + field("subtitle", JH_lv_pageContent.getSubtitle()) + ',' + field("body", JH_lv_pageContent.getBody()) + ','
   + field("imageUrl", JH_lv_pageContent.getImageUrl()) + ',' + field("highlight", JH_lv_pageContent.getHighlight()) + '}';
 }

 public static String toJson(NavCategory JH_lv_category) {
  return "{" + numberField("id", JH_lv_category.getId()) + ',' + field("slug", JH_lv_category.getSlug()) + ','
   + field("label", JH_lv_category.getLabel()) + ',' + field("description", JH_lv_category.getDescription()) + ','
   + numberField("sortOrder", JH_lv_category.getSortOrder()) + ',' + boolField("visible", JH_lv_category.isVisible()) + '}';
 }

 public static String toJson(List<NavCategory> JH_lv_categories) {
  StringBuilder JH_lv_builder = new StringBuilder("[");
  for (int JH_lv_index = 0; JH_lv_index < JH_lv_categories.size(); JH_lv_index++) {
   if (JH_lv_index > 0) {
    JH_lv_builder.append(',');
   }
   JH_lv_builder.append(toJson(JH_lv_categories.get(JH_lv_index)));
  }
  JH_lv_builder.append(']');
  return JH_lv_builder.toString();
 }

 private static String toJsonPages(Map<String, PageContent> JH_lv_pages) {
  StringBuilder JH_lv_builder = new StringBuilder("{");
  int JH_lv_index = 0;
  for (Map.Entry<String, PageContent> JH_lv_entry : JH_lv_pages.entrySet()) {
   if (JH_lv_index++ > 0) {
    JH_lv_builder.append(',');
   }
   JH_lv_builder.append(quote(JH_lv_entry.getKey())).append(':').append(toJson(JH_lv_entry.getValue()));
  }
  JH_lv_builder.append('}');
  return JH_lv_builder.toString();
 }

 public static String readString(String JH_lv_body, String JH_lv_key) {
  Matcher JH_lv_matcher = Pattern.compile("\\\"" + Pattern.quote(JH_lv_key) + "\\\"\\s*:\\s*\\\"(.*?)\\\"", Pattern.DOTALL).matcher(JH_lv_body);
  return JH_lv_matcher.find() ? unescape(JH_lv_matcher.group(1)) : "";
 }

 public static int readInt(String JH_lv_body, String JH_lv_key) {
  Matcher JH_lv_matcher = Pattern.compile("\\\"" + Pattern.quote(JH_lv_key) + "\\\"\\s*:\\s*(\\d+)").matcher(JH_lv_body);
  return JH_lv_matcher.find() ? Integer.parseInt(JH_lv_matcher.group(1)) : 0;
 }

 public static boolean readBoolean(String JH_lv_body, String JH_lv_key) {
  Matcher JH_lv_matcher = Pattern.compile("\\\"" + Pattern.quote(JH_lv_key) + "\\\"\\s*:\\s*(true|false)").matcher(JH_lv_body);
  return JH_lv_matcher.find() && Boolean.parseBoolean(JH_lv_matcher.group(1));
 }

 public static String error(String JH_lv_message) {
  return "{" + field("message", JH_lv_message) + '}';
 }

 private static String field(String JH_lv_key, String JH_lv_value) {
  return quote(JH_lv_key) + ':' + quote(JH_lv_value == null ? "" : JH_lv_value);
 }

 private static String numberField(String JH_lv_key, long JH_lv_value) {
  return quote(JH_lv_key) + ':' + JH_lv_value;
 }

 private static String boolField(String JH_lv_key, boolean JH_lv_value) {
  return quote(JH_lv_key) + ':' + JH_lv_value;
 }

 private static String quote(String JH_lv_value) {
  return '"' + escape(JH_lv_value) + '"';
 }

 private static String escape(String JH_lv_value) {
  return JH_lv_value
   .replace("\\", "\\\\")
   .replace("\"", "\\\"")
   .replace("\n", "\\n")
   .replace("\r", "")
   .replace("\t", "\\t");
 }

 private static String unescape(String JH_lv_value) {
  return JH_lv_value
   .replace("\\n", "\n")
   .replace("\\t", "\t")
   .replace("\\\"", "\"")
   .replace("\\\\", "\\");
 }
}
