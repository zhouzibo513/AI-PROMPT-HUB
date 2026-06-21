package com.nuaa.ai_prompthub.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

// 敏感词/封禁词实体
// 责任：存储系统敏感词库，支持分类、等级和启用/禁用控制。
@Data
@NoArgsConstructor
@Entity
@Table(name = "ph_sensitive_word")
public class SensitiveWord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 敏感词内容（唯一，不区分大小写匹配由应用层处理）
    @Column(nullable = false, unique = true, length = 100)
    private String word;

    // 分类（如：政治、色情、暴力、广告、作弊 等）
    @Column(length = 50)
    private String category;

    // 严重等级：1=低（警告） 2=中（拦截） 3=高（封禁）
    @Column(nullable = false)
    private Integer level = 2;

    // 是否启用（false 则该词不参与审核）
    @Column(nullable = false)
    private Boolean enabled = true;

    // 备注说明
    @Column(length = 255)
    private String remark;

    // 创建时间
    @CreationTimestamp
    @Column(name = "create_time", updatable = false)
    private LocalDateTime createTime;
}
