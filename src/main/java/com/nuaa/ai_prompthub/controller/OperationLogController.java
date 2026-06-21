package com.nuaa.ai_prompthub.controller;

import com.nuaa.ai_prompthub.annotation.LogOperation;
import com.nuaa.ai_prompthub.common.Result;
import com.nuaa.ai_prompthub.entity.AppUser;
import com.nuaa.ai_prompthub.entity.OperationLog;
import com.nuaa.ai_prompthub.repository.OperationLogRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// 操作日志控制器，提供日志查询功能
@RestController
@RequestMapping("/api/logs")
@Tag(name = "操作日志管理", description = "系统操作日志查询接口（仅管理员可用）")
@SecurityRequirement(name = "Bearer Authentication")
public class OperationLogController {

    private final OperationLogRepository operationLogRepository;

    public OperationLogController(OperationLogRepository operationLogRepository) {
        this.operationLogRepository = operationLogRepository;
    }

    // 分页查询所有操作日志
    @LogOperation("查询操作日志")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "分页查询操作日志", description = "按时间倒序分页查询所有操作日志（需要管理员权限）")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "查询成功"),
        @ApiResponse(responseCode = "401", description = "未登录"),
        @ApiResponse(responseCode = "403", description = "无权限访问")
    })
    @Transactional
    @GetMapping
    public ResponseEntity<Result<Page<OperationLog>>> listLogs(
        @Parameter(description = "页码（从0开始）", example = "0")
        @RequestParam(defaultValue = "0") int page,
        
        @Parameter(description = "每页数量", example = "20")
        @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createTime"));
        Page<OperationLog> logs = operationLogRepository.findAllByOrderByCreateTimeDesc(pageable);
        return ResponseEntity.ok(Result.ok(logs));
    }

    // 查询指定用户的操作日志
    @LogOperation("查询用户操作日志")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "查询用户操作日志", description = "按时间倒序分页查询指定用户的操作日志")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "查询成功"),
        @ApiResponse(responseCode = "401", description = "未登录"),
        @ApiResponse(responseCode = "403", description = "无权限访问")
    })
    @Transactional
    @GetMapping("/user/{userId}")
    public ResponseEntity<Result<Page<OperationLog>>> listUserLogs(
        @Parameter(description = "用户ID", required = true, example = "1")
        @PathVariable Long userId,
        
        @Parameter(description = "页码（从0开始）", example = "0")
        @RequestParam(defaultValue = "0") int page,
        
        @Parameter(description = "每页数量", example = "20")
        @RequestParam(defaultValue = "20") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createTime"));
        Page<OperationLog> logs = operationLogRepository.findByUser_IdOrderByCreateTimeDesc(userId, pageable);
        return ResponseEntity.ok(Result.ok(logs));
    }

    // 查询当前用户的操作日志
    @LogOperation("查询我的操作日志")
    @Operation(summary = "查询我的操作日志", description = "获取当前登录用户的最近操作日志")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "查询成功"),
        @ApiResponse(responseCode = "401", description = "未登录")
    })
    @Transactional
    @GetMapping("/my")
    public ResponseEntity<Result<List<OperationLog>>> myLogs(
        @AuthenticationPrincipal AppUser currentUser) {
        
        List<OperationLog> logs = operationLogRepository.findTop100ByUser_IdOrderByCreateTimeDesc(currentUser.getId());
        return ResponseEntity.ok(Result.ok(logs));
    }

    // 查询最近的系统日志
    @LogOperation("查询系统日志")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "查询最近系统日志", description = "获取系统最近的100条操作日志")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "查询成功"),
        @ApiResponse(responseCode = "401", description = "未登录"),
        @ApiResponse(responseCode = "403", description = "无权限访问")
    })
    @Transactional
    @GetMapping("/recent")
    public ResponseEntity<Result<List<OperationLog>>> recentLogs() {
        
        List<OperationLog> logs = operationLogRepository.findTop100ByOrderByCreateTimeDesc();
        return ResponseEntity.ok(Result.ok(logs));
    }
}
