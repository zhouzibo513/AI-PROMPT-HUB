package com.nuaa.ai_prompthub.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

// 通知实体（Notification）
// 责任：保存推送给用户的系统或业务通知。
@Data
@NoArgsConstructor
@Entity
@Table(name = "ph_notification")
public class Notification {

    // 主键：通知ID
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 接收通知的用户
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private AppUser user;

    // 通知类型（枚举，类型安全模式）
    @Enumerated(EnumType.STRING)
    @Column(name = "notification_type", length = 30)
    private NotificationType notificationType;

    // 通知标题
    @Column(length = 200)
    private String title;

    // 通知内容
    @Column(length = 1000)
    private String content;

    // 是否已读
    @Column(name = "is_read", nullable = false)
    private Boolean isRead = Boolean.FALSE;

    // 创建时间
    @CreationTimestamp
    @Column(name = "create_time", updatable = false)
    private LocalDateTime createTime;
}

