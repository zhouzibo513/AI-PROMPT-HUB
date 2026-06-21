package com.nuaa.ai_prompthub.service;

import com.nuaa.ai_prompthub.dto.AuthRequest;
import com.nuaa.ai_prompthub.dto.AuthResponse;
import com.nuaa.ai_prompthub.dto.RegisterRequest;
import com.nuaa.ai_prompthub.dto.UpdateProfileRequest;

// 认证服务接口
public interface AuthService {

    // 用户注册
    AuthResponse register(RegisterRequest request);

    // 用户登录
    AuthResponse login(AuthRequest request);

    // 修改密码（通过用户ID）
    void changePassword(Long userId, String oldPassword, String newPassword);

    // 修改密码（通过用户名，用于 Controller 从 SecurityContext 获取当前用户后调用）
    void changePasswordByUsername(String username, String oldPassword, String newPassword);

    // 修改个人信息（昵称、邮箱、头像、简介）
    AuthResponse updateProfile(Long userId, UpdateProfileRequest request);
}

