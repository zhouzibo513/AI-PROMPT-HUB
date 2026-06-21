package com.nuaa.ai_prompthub.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

// 用户实体（AppUser）
// 责任：映射 ph_user 表，存储用户基础信息与状态（用户名/密码/角色/最后登录时间等）。
// 注意：实体仅保存持久化字段，不包含业务方法。
@Data
@NoArgsConstructor
@Entity
@Table(name = "ph_user")
public class AppUser {

    // 主键：用户ID
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 登录用户名（唯一）
    @Column(nullable = false, unique = true, length = 50)
    private String username;

    // 密码（已加密），长度根据加密算法预留
    @Column(nullable = false)
    private String password;

    // 昵称，可为空
    @Column(length = 100)
    private String nickname;

    // 邮箱（唯一），用于通知/找回密码
    @Column(length = 100, unique = true)
    private String email;

    // 用户头像 URL
    @Column
    private String avatar;

    // 个人简介
    @Column(length = 500)
    private String bio;

    // 角色，例如 ROLE_USER / ROLE_ADMIN
    @Column(nullable = false, length = 20)
    private String role = "ROLE_USER";

    // 是否启用账户
    @Column(name = "enabled", nullable = false)
    private boolean isEnabled = true;

    // 最后登录时间
    @Column(name = "last_login_time")
    private LocalDateTime lastLoginTime;

    // 创建时间，由数据库或 Hibernate 填充
    @CreationTimestamp
    @Column(name = "create_time", updatable = false)
    private LocalDateTime createTime;

    // 更新时间，由 Hibernate 自动维护
    @UpdateTimestamp
    @Column(name = "update_time")
    private LocalDateTime updateTime;
}



