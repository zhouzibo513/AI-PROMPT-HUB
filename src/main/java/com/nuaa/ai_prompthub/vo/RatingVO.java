package com.nuaa.ai_prompthub.vo;

import com.nuaa.ai_prompthub.entity.Rating;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

// 评分视图对象（VO）
@Data
@Schema(description = "评分信息")
public class RatingVO {

    @Schema(description = "评分ID", example = "1")
    private Long id;

    @Schema(description = "Prompt ID", example = "1")
    private Long promptId;

    @Schema(description = "Prompt 标题", example = "Spring Boot 单元测试模板")
    private String promptTitle;

    @Schema(description = "评分分数（1-5）", example = "5")
    private Integer score;

    @Schema(description = "评分用户ID", example = "1")
    private Long userId;

    @Schema(description = "评分用户名", example = "admin")
    private String username;

    @Schema(description = "评分用户昵称", example = "系统管理员")
    private String nickname;

    @Schema(description = "评分时间", example = "2026-06-03T10:00:00")
    private LocalDateTime createTime;

    // ==================== 建造者模式 ====================
    public static Builder builder() { return new Builder(); }

    public static RatingVO fromEntity(Rating r) {
        return builder()
            .id(r.getId())
            .promptId(r.getPrompt().getId())
            .promptTitle(r.getPrompt().getTitle())
            .score(r.getScore())
            .userId(r.getUser().getId())
            .username(r.getUser().getUsername())
            .nickname(r.getUser().getNickname())
            .createTime(r.getCreateTime())
            .build();
    }

    public static class Builder {
        private final RatingVO vo = new RatingVO();
        public Builder id(Long v) { vo.setId(v); return this; }
        public Builder promptId(Long v) { vo.setPromptId(v); return this; }
        public Builder promptTitle(String v) { vo.setPromptTitle(v); return this; }
        public Builder score(Integer v) { vo.setScore(v); return this; }
        public Builder userId(Long v) { vo.setUserId(v); return this; }
        public Builder username(String v) { vo.setUsername(v); return this; }
        public Builder nickname(String v) { vo.setNickname(v); return this; }
        public Builder createTime(LocalDateTime v) { vo.setCreateTime(v); return this; }
        public RatingVO build() { return vo; }
    }
}
