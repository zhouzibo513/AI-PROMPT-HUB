package com.nuaa.ai_prompthub.vo;

import com.nuaa.ai_prompthub.entity.Prompt;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

// Prompt 视图对象（VO）
@Data
@Schema(description = "Prompt 详细信息")
public class PromptVO {

    @Schema(description = "Prompt ID", example = "1")
    private Long id;

    @Schema(description = "标题", example = "Spring Boot 单元测试模板")
    private String title;

    @Schema(description = "内容", example = "请帮我写一个...")
    private String content;

    @Schema(description = "摘要", example = "生成 Spring Boot 单元测试")
    private String summary;

    @Schema(description = "Pipeline 增强后的描述")
    private String description;

    @Schema(description = "Prompt 类型", example = "CUSTOM")
    private String promptType;

    @Schema(description = "状态", example = "PUBLISHED")
    private String status;

    @Schema(description = "作者ID", example = "1")
    private Long authorId;

    @Schema(description = "作者用户名", example = "admin")
    private String authorUsername;

    @Schema(description = "作者昵称", example = "系统管理员")
    private String authorNickname;

    @Schema(description = "作者头像", example = "https://example.com/avatar.jpg")
    private String authorAvatar;

    @Schema(description = "分类ID", example = "1")
    private Long categoryId;

    @Schema(description = "分类名称", example = "编程")
    private String categoryName;

    @Schema(description = "标签列表")
    private List<TagSimpleVO> tags;

    @Schema(description = "浏览量", example = "100")
    private Integer viewCount;

    @Schema(description = "收藏数", example = "20")
    private Integer favoriteCount;

    @Schema(description = "评论数", example = "5")
    private Integer commentCount;

    @Schema(description = "平均评分", example = "4.50")
    private BigDecimal ratingAvg;

    @Schema(description = "发布时间", example = "2026-06-01T10:00:00")
    private LocalDateTime publishTime;

    @Schema(description = "创建时间", example = "2026-06-01T09:00:00")
    private LocalDateTime createTime;

    @Schema(description = "更新时间", example = "2026-06-01T10:00:00")
    private LocalDateTime updateTime;

    @Schema(description = "Pipeline 增强属性（字数统计、关键词、内容预览等）")
    private Map<String, Object> enhancements;

    // 简化的标签 VO
    @Data
    @Schema(description = "标签简要信息")
    public static class TagSimpleVO {
        @Schema(description = "标签ID", example = "1")
        private Long id;

        @Schema(description = "标签名称", example = "Java")
        private String name;
    }

    // ==================== 建造者模式 ====================
    // 责任：提供链式 API 逐步构建 PromptVO，并封装 Entity→VO 的转换逻辑。

    public static Builder builder() {
        return new Builder();
    }

    // 从 Prompt 实体快速构建 VO（建造者模式 + 工厂方法）
    public static PromptVO fromEntity(Prompt prompt) {
        Builder b = new Builder()
            .id(prompt.getId())
            .title(prompt.getTitle())
            .content(prompt.getContent())
            .summary(prompt.getSummary())
            .promptType(prompt.getPromptType())
            .status(prompt.getStatus())
            .viewCount(prompt.getViewCount())
            .favoriteCount(prompt.getFavoriteCount())
            .commentCount(prompt.getCommentCount())
            .ratingAvg(prompt.getRatingAvg())
            .publishTime(prompt.getPublishTime())
            .createTime(prompt.getCreateTime())
            .updateTime(prompt.getUpdateTime());

        // 作者信息
        if (prompt.getAuthor() != null) {
            b.authorId(prompt.getAuthor().getId())
             .authorUsername(prompt.getAuthor().getUsername())
             .authorNickname(prompt.getAuthor().getNickname())
             .authorAvatar(prompt.getAuthor().getAvatar());
        }

        // 分类信息
        if (prompt.getCategory() != null) {
            b.categoryId(prompt.getCategory().getId())
             .categoryName(prompt.getCategory().getName());
        }

        // 标签信息
        if (prompt.getTags() != null && !prompt.getTags().isEmpty()) {
            List<TagSimpleVO> tagVOs = prompt.getTags().stream()
                .map(tag -> {
                    TagSimpleVO tv = new TagSimpleVO();
                    tv.setId(tag.getId());
                    tv.setName(tag.getName());
                    return tv;
                })
                .collect(Collectors.toList());
            b.tags(tagVOs);
        }

        return b.build();
    }

    public static class Builder {
        private final PromptVO vo = new PromptVO();

        public Builder id(Long id) { vo.setId(id); return this; }
        public Builder title(String title) { vo.setTitle(title); return this; }
        public Builder content(String content) { vo.setContent(content); return this; }
        public Builder summary(String summary) { vo.setSummary(summary); return this; }
        public Builder promptType(String promptType) { vo.setPromptType(promptType); return this; }
        public Builder status(String status) { vo.setStatus(status); return this; }
        public Builder authorId(Long authorId) { vo.setAuthorId(authorId); return this; }
        public Builder authorUsername(String v) { vo.setAuthorUsername(v); return this; }
        public Builder authorNickname(String v) { vo.setAuthorNickname(v); return this; }
        public Builder authorAvatar(String v) { vo.setAuthorAvatar(v); return this; }
        public Builder categoryId(Long categoryId) { vo.setCategoryId(categoryId); return this; }
        public Builder categoryName(String v) { vo.setCategoryName(v); return this; }
        public Builder tags(List<TagSimpleVO> tags) { vo.setTags(tags); return this; }
        public Builder viewCount(Integer v) { vo.setViewCount(v); return this; }
        public Builder favoriteCount(Integer v) { vo.setFavoriteCount(v); return this; }
        public Builder commentCount(Integer v) { vo.setCommentCount(v); return this; }
        public Builder ratingAvg(BigDecimal v) { vo.setRatingAvg(v); return this; }
        public Builder publishTime(LocalDateTime v) { vo.setPublishTime(v); return this; }
        public Builder createTime(LocalDateTime v) { vo.setCreateTime(v); return this; }
        public Builder updateTime(LocalDateTime v) { vo.setUpdateTime(v); return this; }
        public Builder enhancements(Map<String, Object> v) { vo.setEnhancements(v); return this; }
        public Builder description(String v) { vo.setDescription(v); return this; }

        public PromptVO build() { return vo; }
    }
}
