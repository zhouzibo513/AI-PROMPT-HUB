package com.nuaa.ai_prompthub.mq;

import com.nuaa.ai_prompthub.entity.NotificationType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

// RabbitMQ 通知消息体：Producer 发送、Consumer 接收的序列化对象
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NotificationMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    // 通知类型（枚举，类型安全模式）
    private NotificationType type;

    // 接收通知的用户 ID
    private Long recipientUserId;

    // 通知标题
    private String title;

    // 通知内容
    private String content;

    // 触发通知的用户名（可选，用于展示）
    private String actorUsername;

    // 关联的 Prompt ID（可选）
    private Long promptId;
}
