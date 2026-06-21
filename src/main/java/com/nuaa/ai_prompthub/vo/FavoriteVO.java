package com.nuaa.ai_prompthub.vo;

import com.nuaa.ai_prompthub.entity.Favorite;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

// 收藏视图对象（VO）
@Data
@Schema(description = "收藏信息")
public class FavoriteVO {

    @Schema(description = "收藏ID", example = "1")
    private Long id;

    @Schema(description = "Prompt ID", example = "1")
    private Long promptId;

    @Schema(description = "Prompt 标题", example = "Spring Boot 单元测试模板")
    private String promptTitle;

    @Schema(description = "Prompt 摘要", example = "生成 Spring Boot 单元测试")
    private String promptSummary;

    @Schema(description = "Prompt 类型", example = "CODE")
    private String promptType;

    @Schema(description = "作者用户名", example = "admin")
    private String authorUsername;

    @Schema(description = "作者昵称", example = "系统管理员")
    private String authorNickname;

    @Schema(description = "收藏时间", example = "2026-06-03T10:00:00")
    private LocalDateTime createTime;

    // ==================== 建造者模式 ====================
    public static Builder builder() { return new Builder(); }

    public static FavoriteVO fromEntity(Favorite f) {
        return builder()
            .id(f.getId())
            .promptId(f.getPrompt().getId())
            .promptTitle(f.getPrompt().getTitle())
            .promptSummary(f.getPrompt().getSummary())
            .promptType(f.getPrompt().getPromptType())
            .authorUsername(f.getPrompt().getAuthor().getUsername())
            .authorNickname(f.getPrompt().getAuthor().getNickname())
            .createTime(f.getCreateTime())
            .build();
    }

    public static class Builder {
        private final FavoriteVO vo = new FavoriteVO();
        public Builder id(Long v) { vo.setId(v); return this; }
        public Builder promptId(Long v) { vo.setPromptId(v); return this; }
        public Builder promptTitle(String v) { vo.setPromptTitle(v); return this; }
        public Builder promptSummary(String v) { vo.setPromptSummary(v); return this; }
        public Builder promptType(String v) { vo.setPromptType(v); return this; }
        public Builder authorUsername(String v) { vo.setAuthorUsername(v); return this; }
        public Builder authorNickname(String v) { vo.setAuthorNickname(v); return this; }
        public Builder createTime(LocalDateTime v) { vo.setCreateTime(v); return this; }
        public FavoriteVO build() { return vo; }
    }
}
