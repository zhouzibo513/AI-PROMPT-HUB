package com.nuaa.ai_prompthub.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

// 系统配置实体（SystemConfig）
// 责任：存储系统级别的可配置项（AI 审核提示词、各类阈值等），支持运行时动态修改而无需重启。
// 区别于 application.yml：application.yml 改后需重启，此处配置改后即时生效（带缓存刷新）。
@Data
@NoArgsConstructor
@Entity
@Table(name = "ph_system_config")
public class SystemConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 配置键（唯一标识，如 "ai.review.system_prompt"）
    @Column(name = "config_key", nullable = false, unique = true, length = 100)
    private String configKey;

    // 配置值（支持长文本，如 AI 审核提示词）
    @Column(name = "config_value", nullable = false, columnDefinition = "TEXT")
    private String configValue;

    // 配置说明
    @Column(length = 500)
    private String description;

    // 创建时间
    @CreationTimestamp
    @Column(name = "create_time", updatable = false)
    private LocalDateTime createTime;

    // 更新时间
    @UpdateTimestamp
    @Column(name = "update_time")
    private LocalDateTime updateTime;
}
