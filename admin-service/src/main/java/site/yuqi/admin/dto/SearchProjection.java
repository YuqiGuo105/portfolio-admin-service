package site.yuqi.admin.dto;

import org.jsoup.Jsoup;
import site.yuqi.admin.adapter.NormalizedContent;
import site.yuqi.admin.domain.SourceType;

/** Internal, authenticated batch projection. Public APIs must not serialize text. */
public record SearchProjection(int schemaVersion, String text, boolean requiresLogin, boolean truncated) {
    public static SearchProjection from(NormalizedContent content) {
        String body = Jsoup.parse(content.getContent() == null ? "" : content.getContent()).text();
        int limit = 40000;
        return new SearchProjection(1, body.substring(0, Math.min(limit, body.length())), requiresLogin(content), body.length() > limit);
    }

    /** Only projects have a draft state; every other source table holds published rows. */
    public static String status(NormalizedContent content) {
        if (content.getSourceType() != SourceType.PROJECT) return "PUBLISHED";
        Object status = content.getRaw() == null ? null : content.getRaw().get("publication_status");
        return status == null ? "DRAFT" : String.valueOf(status).trim().toUpperCase(java.util.Locale.ROOT);
    }

    public static boolean published(NormalizedContent content) {
        return "PUBLISHED".equals(status(content));
    }

    public static boolean requiresLogin(NormalizedContent content) {
        Object access = content.getRaw() == null ? null : content.getRaw().get("require_login");
        return content.getSourceType() == SourceType.LIFE_BLOG && !Boolean.FALSE.equals(access);
    }
}
