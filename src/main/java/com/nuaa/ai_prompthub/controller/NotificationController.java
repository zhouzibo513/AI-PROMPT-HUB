package com.nuaa.ai_prompthub.controller;

import com.nuaa.ai_prompthub.common.Result;
import com.nuaa.ai_prompthub.entity.AppUser;
import com.nuaa.ai_prompthub.service.NotificationService;
import com.nuaa.ai_prompthub.vo.NotificationVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// 通知控制器，负责通知的查询和已读管理（观察者模式的用户界面层）
@RestController
@RequestMapping("/api/notifications")
@Tag(name = "通知管理", description = "用户通知的查询、已读标记等接口（观察者模式产出）")
@SecurityRequirement(name = "Bearer Authentication")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    // 分页查询通知列表
    @Operation(summary = "查询通知列表", description = "分页查询当前用户的通知，按时间从新到旧排列")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "查询成功"),
        @ApiResponse(responseCode = "401", description = "未登录")
    })
    @GetMapping
    public ResponseEntity<Result<Page<NotificationVO>>> listNotifications(
        @Parameter(description = "页码（从0开始）", example = "0")
        @RequestParam(defaultValue = "0") int page,

        @Parameter(description = "每页数量", example = "10")
        @RequestParam(defaultValue = "10") int size,

        @AuthenticationPrincipal AppUser currentUser) {

        Page<NotificationVO> result = notificationService.listNotifications(currentUser.getId(), page, size);
        return ResponseEntity.ok(Result.ok(result));
    }

    // 查询未读通知列表
    @Operation(summary = "查询未读通知", description = "获取当前用户所有未读的通知列表")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "查询成功"),
        @ApiResponse(responseCode = "401", description = "未登录")
    })
    @GetMapping("/unread")
    public ResponseEntity<Result<List<NotificationVO>>> listUnread(
        @AuthenticationPrincipal AppUser currentUser) {

        List<NotificationVO> result = notificationService.listUnreadNotifications(currentUser.getId());
        return ResponseEntity.ok(Result.ok(result));
    }

    // 统计未读通知数量
    @Operation(summary = "统计未读数量", description = "获取当前用户未读通知的数量")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "查询成功"),
        @ApiResponse(responseCode = "401", description = "未登录")
    })
    @GetMapping("/unread/count")
    public ResponseEntity<Result<Long>> countUnread(
        @AuthenticationPrincipal AppUser currentUser) {

        long count = notificationService.countUnread(currentUser.getId());
        return ResponseEntity.ok(Result.ok(count));
    }

    // 标记单条通知为已读
    @Operation(summary = "标记已读", description = "将指定通知标记为已读")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "标记成功"),
        @ApiResponse(responseCode = "403", description = "无权操作他人通知"),
        @ApiResponse(responseCode = "404", description = "通知不存在")
    })
    @PutMapping("/{id}/read")
    public ResponseEntity<Result<Void>> markAsRead(
        @Parameter(description = "通知ID", required = true, example = "1")
        @PathVariable Long id,

        @AuthenticationPrincipal AppUser currentUser) {

        notificationService.markAsRead(id, currentUser.getId());
        return ResponseEntity.ok(Result.ok("已读", null));
    }

    // 标记所有通知为已读
    @Operation(summary = "全部已读", description = "将当前用户所有未读通知标记为已读")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "操作成功"),
        @ApiResponse(responseCode = "401", description = "未登录")
    })
    @PutMapping("/read-all")
    public ResponseEntity<Result<Void>> markAllAsRead(
        @AuthenticationPrincipal AppUser currentUser) {

        notificationService.markAllAsRead(currentUser.getId());
        return ResponseEntity.ok(Result.ok("全部标记已读", null));
    }
}
