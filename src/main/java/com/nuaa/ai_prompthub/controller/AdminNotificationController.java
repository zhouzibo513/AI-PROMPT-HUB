package com.nuaa.ai_prompthub.controller;

import com.nuaa.ai_prompthub.command.AdminCommandInvoker;
import com.nuaa.ai_prompthub.command.BroadcastNotificationCommand;
import com.nuaa.ai_prompthub.command.CommandRecord;
import com.nuaa.ai_prompthub.common.Result;
import com.nuaa.ai_prompthub.dto.BroadcastNotificationRequest;
import com.nuaa.ai_prompthub.entity.AppUser;
import com.nuaa.ai_prompthub.mq.NotificationProducer;
import com.nuaa.ai_prompthub.repository.AppUserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

// 管理员通知控制器：通过命令模式（Command Pattern）统一调度管理员操作
@RestController
@RequestMapping("/api/admin/notifications")
@Tag(name = "管理员通知", description = "管理员广播通知接口（命令模式）")
@SecurityRequirement(name = "Bearer Authentication")
@PreAuthorize("hasRole('ADMIN')")
public class AdminNotificationController {

    private final NotificationProducer notificationProducer;
    private final AppUserRepository userRepository;
    private final AdminCommandInvoker commandInvoker;

    public AdminNotificationController(NotificationProducer notificationProducer,
                                       AppUserRepository userRepository,
                                       AdminCommandInvoker commandInvoker) {
        this.notificationProducer = notificationProducer;
        this.userRepository = userRepository;
        this.commandInvoker = commandInvoker;
    }

    // 广播通知：通过命令模式封装，自动记录审计日志
    @Operation(summary = "广播通知", description = "向所有注册用户发送系统通知（命令模式，仅管理员可用）")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "通知发送成功"),
        @ApiResponse(responseCode = "403", description = "非管理员无权操作")
    })
    @PostMapping("/broadcast")
    public ResponseEntity<Result<Map<String, Object>>> broadcast(
            @Valid @RequestBody BroadcastNotificationRequest request,
            @AuthenticationPrincipal AppUser currentUser) {

        // 创建命令对象，通过 Invoker 统一执行并记录审计
        BroadcastNotificationCommand command = new BroadcastNotificationCommand(
                notificationProducer,
                userRepository,
                request.getTitle(),
                request.getContent()
        );

        Map<String, Object> result = commandInvoker.execute(command, currentUser.getUsername());
        return ResponseEntity.ok(Result.ok("通知已发送", result));
    }

    // 查看命令执行历史（审计追踪）
    @Operation(summary = "命令历史", description = "查看最近的管理员命令执行记录")
    @GetMapping("/command-history")
    public ResponseEntity<Result<List<CommandRecord>>> getCommandHistory(
            @RequestParam(defaultValue = "20") int limit) {
        return ResponseEntity.ok(Result.ok(commandInvoker.getHistory().getRecent(limit)));
    }
}
