package com.nuaa.ai_prompthub.vo;

import com.nuaa.ai_prompthub.entity.Comment;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

// 评论视图对象（VO）
@Data
@Schema(description = "评论信息")
public class CommentVO {

    @Schema(description = "评论ID", example = "1")
    private Long id;

    @Schema(description = "Prompt ID", example = "1")
    private Long promptId;

    @Schema(description = "评论内容", example = "这个 Prompt 很有用！")
    private String content;

    @Schema(description = "评论用户ID", example = "1")
    private Long userId;

    @Schema(description = "评论用户名", example = "admin")
    private String username;

    @Schema(description = "评论用户昵称", example = "系统管理员")
    private String nickname;

    @Schema(description = "评论用户头像", example = "https://example.com/avatar.jpg")
    private String avatar;

    @Schema(description = "评论时间", example = "2026-06-03T10:00:00")
    private LocalDateTime createTime;

    // ==================== 建造者模式 ====================
    public static Builder builder() { return new Builder(); }

    public static CommentVO fromEntity(Comment c) {
        Builder b = builder()
            .id(c.getId())
            .promptId(c.getPrompt().getId())
            .content(c.getContent())
            .userId(c.getUser().getId())
            .username(c.getUser().getUsername())
            .nickname(c.getUser().getNickname())
            .avatar(c.getUser().getAvatar())
            .createTime(c.getCreateTime());
        return b.build();
    }

    public static class Builder {
        private final CommentVO vo = new CommentVO();
        public Builder id(Long v) { vo.setId(v); return this; }
        public Builder promptId(Long v) { vo.setPromptId(v); return this; }
        public Builder content(String v) { vo.setContent(v); return this; }
        public Builder userId(Long v) { vo.setUserId(v); return this; }
        public Builder username(String v) { vo.setUsername(v); return this; }
        public Builder nickname(String v) { vo.setNickname(v); return this; }
        public Builder avatar(String v) { vo.setAvatar(v); return this; }
        public Builder createTime(LocalDateTime v) { vo.setCreateTime(v); return this; }
        public CommentVO build() { return vo; }
    }
}
