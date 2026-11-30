package site.yuqi.admin.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import site.yuqi.admin.adapter.NormalizedContent;
import site.yuqi.admin.domain.JobStatus;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ContentListItemDto {
    private String sourceType;
    private String sourceId;
    private String title;
    private String summary;
    private String category;
    private List<String> tags;
    private String url;
    private Integer latestVersion;
    private JobStatus ragStatus;
    private JobStatus searchStatus;
    private Object updatedAt;     // populated from version row when present
    private SearchProjection search;
    private String period;
    private boolean requireLogin;
    /** PUBLISHED or DRAFT, so readers of a list can exclude drafts without a detail read. */
    private String status;

    public static ContentListItemDto fromNormalized(NormalizedContent c) {
        return ContentListItemDto.builder()
                .sourceType(c.getSourceType().name())
                .sourceId(c.getSourceId())
                .title(c.getTitle())
                .summary(c.getSummary())
                .category(c.getCategory())
                .tags(c.getTags())
                .url(c.getUrl())
                .requireLogin(SearchProjection.requiresLogin(c))
                .status(SearchProjection.status(c))
                .period(c.getSourceType() == site.yuqi.admin.domain.SourceType.EXPERIENCE && c.getRaw() != null
                        && c.getRaw().get("date") != null ? String.valueOf(c.getRaw().get("date")) : null)
                .build();
    }
}
