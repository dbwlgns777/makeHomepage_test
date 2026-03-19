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

    public static String toJson(SiteConfig siteConfig) {
        StringBuilder builder = new StringBuilder();
        builder.append("{")
                .append(field("companyName", siteConfig.getCompanyName())).append(',')
                .append(field("heroTitle", siteConfig.getHeroTitle())).append(',')
                .append(field("heroSubtitle", siteConfig.getHeroSubtitle())).append(',')
                .append(field("heroImageUrl", siteConfig.getHeroImageUrl())).append(',')
                .append("\"categories\":").append(toJson(siteConfig.getCategories())).append(',')
                .append("\"pages\":").append(toJsonPages(siteConfig.getPages()))
                .append('}');
        return builder.toString();
    }

    public static String toJson(PageContent pageContent) {
        return "{" + field("pageKey", pageContent.getPageKey()) + ',' + field("title", pageContent.getTitle()) + ','
                + field("subtitle", pageContent.getSubtitle()) + ',' + field("body", pageContent.getBody()) + ','
                + field("imageUrl", pageContent.getImageUrl()) + ',' + field("highlight", pageContent.getHighlight()) + '}';
    }

    public static String toJson(NavCategory category) {
        return "{" + numberField("id", category.getId()) + ',' + field("slug", category.getSlug()) + ','
                + field("label", category.getLabel()) + ',' + field("description", category.getDescription()) + ','
                + numberField("sortOrder", category.getSortOrder()) + ',' + boolField("visible", category.isVisible()) + '}';
    }

    public static String toJson(List<NavCategory> categories) {
        StringBuilder builder = new StringBuilder("[");
        for (int i = 0; i < categories.size(); i++) {
            if (i > 0) {
                builder.append(',');
            }
            builder.append(toJson(categories.get(i)));
        }
        builder.append(']');
        return builder.toString();
    }

    private static String toJsonPages(Map<String, PageContent> pages) {
        StringBuilder builder = new StringBuilder("{");
        int index = 0;
        for (Map.Entry<String, PageContent> entry : pages.entrySet()) {
            if (index++ > 0) {
                builder.append(',');
            }
            builder.append(quote(entry.getKey())).append(':').append(toJson(entry.getValue()));
        }
        builder.append('}');
        return builder.toString();
    }

    public static String readString(String body, String key) {
        Matcher matcher = Pattern.compile("\\\"" + Pattern.quote(key) + "\\\"\\s*:\\s*\\\"(.*?)\\\"", Pattern.DOTALL).matcher(body);
        return matcher.find() ? unescape(matcher.group(1)) : "";
    }

    public static int readInt(String body, String key) {
        Matcher matcher = Pattern.compile("\\\"" + Pattern.quote(key) + "\\\"\\s*:\\s*(\\d+)").matcher(body);
        return matcher.find() ? Integer.parseInt(matcher.group(1)) : 0;
    }

    public static boolean readBoolean(String body, String key) {
        Matcher matcher = Pattern.compile("\\\"" + Pattern.quote(key) + "\\\"\\s*:\\s*(true|false)").matcher(body);
        return matcher.find() && Boolean.parseBoolean(matcher.group(1));
    }

    public static String error(String message) {
        return "{" + field("message", message) + '}';
    }

    private static String field(String key, String value) {
        return quote(key) + ':' + quote(value == null ? "" : value);
    }

    private static String numberField(String key, long value) {
        return quote(key) + ':' + value;
    }

    private static String boolField(String key, boolean value) {
        return quote(key) + ':' + value;
    }

    private static String quote(String value) {
        return '"' + escape(value) + '"';
    }

    private static String escape(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "")
                .replace("\t", "\\t");
    }

    private static String unescape(String value) {
        return value
                .replace("\\n", "\n")
                .replace("\\t", "\t")
                .replace("\\\"", "\"")
                .replace("\\\\", "\\");
    }
}
