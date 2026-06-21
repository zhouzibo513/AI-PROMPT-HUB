package com.nuaa.ai_prompthub.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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

// 设计模式/职责说明：
// 操作日志实体（OperationLog）
// 责任：记录用户或系统操作相关的信息（方法名、请求地址、耗时、IP 等），用于审计和性能排查。
// 该实体映射到数据库表 ph_operation_log，由 AOP 或过滤器在业务层统一写入。
@Data
@NoArgsConstructor
@Entity
@Table(name = "ph_operation_log")
public class OperationLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    // 关联用户（可为空，系统操作或匿名操作时为 null）
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private AppUser user;

    // 操作人名称（冗余字段，避免懒加载问题）
    @Column(name = "operator_name", length = 50)
    private String operatorName;

    // 用户ID（用于前端展示，ID存储在代理对象中无需懒加载）
    @com.fasterxml.jackson.annotation.JsonProperty("userId")
    public Long getUserId() {
        return user != null ? user.getId() : null;
    }

    // 操作描述，例如 "创建 Prompt"、"删除评论"，便于在日志中快速定位业务含义
    @Column(length = 100)
    private String operation;

    // 触发该操作的方法全名（或控制器方法名），用于定位代码位点
    @Column(name = "method_name", length = 200)
    private String methodName;

    // 请求 URI，便于关联前端请求或 API 调用
    @Column(name = "request_uri")
    private String requestUri;

    // 触发请求的客户端 IP（可选）
    @Column(name = "ip_address", length = 50)
    private String ipAddress;

    // 执行耗时，单位毫秒(ms)，用于性能分析
    @Column(name = "execution_time")
    private Long executionTime;

    // 记录创建时间，数据库自动填充
    @CreationTimestamp
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Column(name = "create_time", updatable = false)
    private LocalDateTime createTime;
}

