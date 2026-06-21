package com.nuaa.ai_prompthub.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

// 认证响应 DTO（注册和登录共用）
@Data
@Schema(description = "认证响应，包含 JWT Token 和用户基本信息")
public class AuthResponse {

    @Schema(description = "JWT Token（含 Bearer 前缀）", example = "Bearer eyJhbGciOiJIUzI1NiJ9...")
    private String token;

    @Schema(description = "用户ID", example = "1")
    private Long userId;

    @Schema(description = "用户名", example = "admin")
    private String username;

    @Schema(description = "角色", example = "ROLE_USER")
    private String role;

    @Schema(description = "昵称", example = "系统管理员")
    private String nickname;

    @Schema(description = "邮箱", example = "admin@prompthub.com")
    private String email;

    @Schema(description = "头像 URL")
    private String avatar;

    @Schema(description = "个人简介")
    private String bio;
}
