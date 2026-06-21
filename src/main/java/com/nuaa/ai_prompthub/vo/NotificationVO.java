package com.nuaa.ai_prompthub.vo;

import com.nuaa.ai_prompthub.entity.Notification;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.time.LocalDateTime;

// 通知视图对象（VO）
@Data
@Schema(description = "通知信息")
public class NotificationVO {

    @Schema(description = "通知ID", example = "1")
    private Long id;

    @Schema(description = "通知类型", example = "FOLLOW")
    private String notificationType;

    @Schema(description = "通知标题", example = "新粉丝关注")
    private String title;

    @Schema(description = "通知内容", example = "用户 testuser 关注了您")
    private String content;

    @Schema(description = "是否已读", example = "false")
    private Boolean isRead;

    @Schema(description = "创建时间", example = "2026-06-10T10:00:00")
    private LocalDateTime createTime;

    // ==================== 建造者模式 ====================
    public static Builder builder() { return new Builder(); }

    public static NotificationVO fromEntity(Notification n) {
        return builder()
            .id(n.getId())
            .notificationType(n.getNotificationType() != null
                ? n.getNotificationType().getCode() : "SYSTEM")
            .title(n.getTitle() != null ? n.getTitle() : "")
            .content(n.getContent() != null ? n.getContent() : "")
            .isRead(n.getIsRead() != null ? n.getIsRead() : false)
            .createTime(n.getCreateTime())
            .build();
    }

    public static class Builder {
        private final NotificationVO vo = new NotificationVO();
        public Builder id(Long v) { vo.setId(v); return this; }
        public Builder notificationType(String v) { vo.setNotificationType(v); return this; }
        public Builder title(String v) { vo.setTitle(v); return this; }
        public Builder content(String v) { vo.setContent(v); return this; }
        public Builder isRead(Boolean v) { vo.setIsRead(v); return this; }
        public Builder createTime(LocalDateTime v) { vo.setCreateTime(v); return this; }
        public NotificationVO build() { return vo; }
    }
}
