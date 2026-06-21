package com.nuaa.ai_prompthub.controller;

import com.nuaa.ai_prompthub.annotation.LogOperation;
import com.nuaa.ai_prompthub.common.Result;
import com.nuaa.ai_prompthub.dto.AuthRequest;
import com.nuaa.ai_prompthub.dto.AuthResponse;
import com.nuaa.ai_prompthub.dto.RegisterRequest;
import com.nuaa.ai_prompthub.dto.UpdateProfileRequest;
import com.nuaa.ai_prompthub.entity.AppUser;
import com.nuaa.ai_prompthub.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

// 认证控制器
// 责任：提供注册、登录、注销和修改密码的 REST 接口。
@RestController
@RequestMapping("/api/auth")
@Tag(name = "认证管理", description = "用户注册、登录、注销与修改密码接口")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    // 注册
    @LogOperation("用户注册")
    @Operation(summary = "注册新用户", description = "创建新用户并返回认证 token",
        responses = {
            @ApiResponse(responseCode = "200", description = "注册成功，返回 token",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = AuthResponse.class))),
            @ApiResponse(responseCode = "400", description = "参数校验失败或用户名已存在")
    })
    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse resp = authService.register(request);
        return ResponseEntity.ok(resp);
    }

    // 登录
    @LogOperation("用户登录")
    @Operation(summary = "用户登录", description = "根据用户名与密码登录，返回 JWT token",
        responses = {
            @ApiResponse(responseCode = "200", description = "登录成功，返回 token",
                content = @Content(mediaType = "application/json", schema = @Schema(implementation = AuthResponse.class))),
            @ApiResponse(responseCode = "401", description = "用户名或密码错误")
    })
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody AuthRequest request) {
        AuthResponse resp = authService.login(request);
        return ResponseEntity.ok(resp);
    }

    // 修改密码，从 JWT 中获取当前用户，不暴露 userId 参数
    @LogOperation("修改密码")
    @Operation(summary = "修改密码", description = "修改当前登录用户的密码",
        responses = {@ApiResponse(responseCode = "200", description = "密码修改成功"),
                     @ApiResponse(responseCode = "400", description = "参数错误或旧密码不正确"),
                     @ApiResponse(responseCode = "401", description = "未登录")})
    @PostMapping("/change-password")
    @SecurityRequirement(name = "Bearer Authentication")
    public ResponseEntity<Void> changePassword(@AuthenticationPrincipal AppUser currentUser,
                                               @RequestParam String oldPassword,
                                               @RequestParam String newPassword) {
        // 直接从 SecurityContext 中的 AppUser 获取用户 ID，无需额外查询
        authService.changePassword(currentUser.getId(), oldPassword, newPassword);
        return ResponseEntity.ok().build();
    }

    // 修改个人信息
    @LogOperation("修改个人信息")
    @Operation(summary = "修改个人信息", description = "修改当前登录用户的昵称、邮箱、头像、简介")
    @PutMapping("/profile")
    @SecurityRequirement(name = "Bearer Authentication")
    public ResponseEntity<Result<AuthResponse>> updateProfile(
            @AuthenticationPrincipal AppUser currentUser,
            @RequestBody UpdateProfileRequest request) {
        AuthResponse resp = authService.updateProfile(currentUser.getId(), request);
        return ResponseEntity.ok(Result.ok(resp));
    }
}


