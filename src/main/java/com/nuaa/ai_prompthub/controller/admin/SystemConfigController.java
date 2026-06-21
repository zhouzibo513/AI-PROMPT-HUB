package com.nuaa.ai_prompthub.controller.admin;

import com.nuaa.ai_prompthub.command.AdminCommandInvoker;
import com.nuaa.ai_prompthub.command.GenericAdminCommand;
import com.nuaa.ai_prompthub.common.Result;
import com.nuaa.ai_prompthub.entity.AppUser;
import com.nuaa.ai_prompthub.entity.SystemConfig;
import com.nuaa.ai_prompthub.service.SystemConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

// 系统配置管理控制器（管理员专用）
// 管理 AI 审核提示词等系统级可配置项，修改后即时生效（自动刷新缓存）。
@RestController
@RequestMapping("/api/admin/system-configs")
@Tag(name = "系统配置管理", description = "管理系统级可配置项（AI 审核提示词等），修改后即时生效")
@PreAuthorize("hasRole('ADMIN')")
public class SystemConfigController {

    private final SystemConfigService systemConfigService;
    private final AdminCommandInvoker commandInvoker;

    public SystemConfigController(SystemConfigService systemConfigService,
                                   AdminCommandInvoker commandInvoker) {
        this.systemConfigService = systemConfigService;
        this.commandInvoker = commandInvoker;
    }

    // 查询所有配置
    @Operation(summary = "查询所有配置", description = "获取系统中所有可配置项的列表")
    @GetMapping
    public ResponseEntity<Result<List<SystemConfig>>> listAll() {
        return ResponseEntity.ok(Result.ok(systemConfigService.listAll()));
    }

    // 根据 key 查询单个配置的值
    @Operation(summary = "查询单个配置", description = "根据配置键查询配置值")
    @GetMapping("/{configKey}")
    public ResponseEntity<Result<String>> getByKey(@PathVariable String configKey) {
        return ResponseEntity.ok(Result.ok(systemConfigService.getConfigValue(configKey, "(未配置)")));
    }

    // 新增或更新配置
    @Operation(summary = "新增/更新配置", description = "保存配置项（key 存在则更新，不存在则新增），保存后即时生效")
    @PostMapping
    public ResponseEntity<Result<SystemConfig>> save(
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal AppUser currentUser) {

        String configKey = body.get("configKey");
        String configValue = body.get("configValue");
        String description = body.getOrDefault("description", "");

        GenericAdminCommand<SystemConfig> command = new GenericAdminCommand<>(
                "SaveSystemConfig",
                String.format("保存系统配置 [%s]", configKey),
                () -> systemConfigService.saveOrUpdate(configKey, configValue, description)
        );
        SystemConfig saved = commandInvoker.execute(command, currentUser.getUsername());
        return ResponseEntity.ok(Result.ok("保存成功", saved));
    }

    // 删除配置
    @Operation(summary = "删除配置", description = "删除指定 ID 的配置项")
    @DeleteMapping("/{id}")
    public ResponseEntity<Result<Void>> delete(
            @PathVariable Long id,
            @AuthenticationPrincipal AppUser currentUser) {

        GenericAdminCommand<Void> command = new GenericAdminCommand<>(
                "DeleteSystemConfig",
                "删除系统配置 #" + id,
                () -> {
                    systemConfigService.delete(id);
                    return null;
                }
        );
        commandInvoker.execute(command, currentUser.getUsername());
        return ResponseEntity.ok(Result.ok("删除成功", null));
    }

    // 手动刷新缓存
    @Operation(summary = "刷新缓存", description = "手动刷新系统配置的内存缓存")
    @PostMapping("/refresh-cache")
    public ResponseEntity<Result<Void>> refreshCache(
            @AuthenticationPrincipal AppUser currentUser) {

        GenericAdminCommand<Void> command = new GenericAdminCommand<>(
                "RefreshSystemConfigCache",
                "手动刷新系统配置缓存",
                () -> {
                    systemConfigService.refreshCache();
                    return null;
                }
        );
        commandInvoker.execute(command, currentUser.getUsername());
        return ResponseEntity.ok(Result.ok("缓存已刷新", null));
    }
}
