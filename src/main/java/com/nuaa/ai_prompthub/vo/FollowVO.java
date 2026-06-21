package com.nuaa.ai_prompthub.vo;

import com.nuaa.ai_prompthub.entity.Follow;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

// 关注视图对象（VO）
@Data
@Schema(description = "关注信息")
public class FollowVO {

    @Schema(description = "关注ID", example = "1")
    private Long id;

    @Schema(description = "被关注者ID", example = "2")
    private Long authorId;

    @Schema(description = "被关注者用户名", example = "admin")
    private String authorUsername;

    @Schema(description = "被关注者昵称", example = "系统管理员")
    private String authorNickname;

    @Schema(description = "被关注者头像", example = "https://example.com/avatar.jpg")
    private String authorAvatar;

    @Schema(description = "关注时间", example = "2026-06-03T10:00:00")
    private LocalDateTime createTime;

    // ==================== 建造者模式 ====================
    public static Builder builder() { return new Builder(); }

    public static FollowVO fromEntity(Follow f) {
        return builder()
            .id(f.getId())
            .authorId(f.getAuthor().getId())
            .authorUsername(f.getAuthor().getUsername())
            .authorNickname(f.getAuthor().getNickname())
            .authorAvatar(f.getAuthor().getAvatar())
            .createTime(f.getCreateTime())
            .build();
    }

    public static class Builder {
        private final FollowVO vo = new FollowVO();
        public Builder id(Long v) { vo.setId(v); return this; }
        public Builder authorId(Long v) { vo.setAuthorId(v); return this; }
        public Builder authorUsername(String v) { vo.setAuthorUsername(v); return this; }
        public Builder authorNickname(String v) { vo.setAuthorNickname(v); return this; }
        public Builder authorAvatar(String v) { vo.setAuthorAvatar(v); return this; }
        public Builder createTime(LocalDateTime v) { vo.setCreateTime(v); return this; }
        public FollowVO build() { return vo; }
    }
}
