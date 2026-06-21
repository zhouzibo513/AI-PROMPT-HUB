package com.nuaa.ai_prompthub.entity;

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

// 登录日志实体（LoginLog）
// 责任：记录登录行为的相关信息，便于安全审计与异常登录检测。
@Data
@NoArgsConstructor
@Entity
@Table(name = "ph_login_log")
public class LoginLog {

    // 主键：登录日志ID
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 关联用户（如果存在）
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private AppUser user;

    // 登录时提交的用户名
    @Column(length = 50)
    private String username;

    // 登录 IP
    @Column(name = "login_ip", length = 50)
    private String loginIp;

    // 登录状态，例如 SUCCESS/FAIL
    @Column(name = "login_status", length = 20)
    private String loginStatus;

    // 登录时间
    @CreationTimestamp
    @Column(name = "login_time", updatable = false)
    private LocalDateTime loginTime;
}
