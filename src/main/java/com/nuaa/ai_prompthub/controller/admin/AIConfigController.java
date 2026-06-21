package com.nuaa.ai_prompthub.controller.admin;

import com.nuaa.ai_prompthub.command.AdminCommandInvoker;
import com.nuaa.ai_prompthub.command.GenericAdminCommand;
import com.nuaa.ai_prompthub.common.Result;
import com.nuaa.ai_prompthub.entity.AppUser;
import com.nuaa.ai_prompthub.service.AIConfigService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * AI 配置管理控制器（管理员专用）
 * <p>
 * 管理 AI 服务商参数（API Key、模型、温度、最大 token）和限流阈值。
 * 修改后即时生效，无需重启应用。
 * <p>
 * 配置键格式：ai.{provider}.{param}，如 ai.deepseek.api-key
 */
@RestController
@RequestMapping("/api/admin/ai-configs")
@Tag(name = "AI 配置管理", description = "管理 AI 服务商参数和限流阈值，修改后即时生效")
@PreAuthorize("hasRole('ADMIN')")
public class AIConfigController {

    private final AIConfigService aiConfigService;
    private final AdminCommandInvoker commandInvoker;

    public AIConfigController(AIConfigService aiConfigService,
                               AdminCommandInvoker commandInvoker) {
        this.aiConfigService = aiConfigService;
        this.commandInvoker = commandInvoker;
    }

    /**
     * 查询所有 AI 配置项（含当前生效值、默认值、说明）
     */
    @Operation(summary = "查询所有 AI 配置", description = "获取所有 AI 服务商配置项，含当前值和默认值")
    @GetMapping
    public ResponseEntity<Result<List<Map<String, String>>>> listAll() {
        return ResponseEntity.ok(Result.ok(aiConfigService.listAllConfigs()));
    }

    /**
     * 保存单个 AI 配置项
     */
    @Operation(summary = "保存 AI 配置", description = "保存指定 AI 配置项，修改后即时生效")
    @PostMapping
    public ResponseEntity<Result<Map<String, String>>> save(
            @RequestBody Map<String, String> body,
            @AuthenticationPrincipal AppUser currentUser) {

        String configKey = body.get("configKey");
        String configValue = body.get("configValue");

        GenericAdminCommand<Map<String, String>> command = new GenericAdminCommand<>(
                "SaveAIConfig",
                String.format("保存 AI 配置 [%s]", configKey),
                () -> aiConfigService.saveConfig(configKey, configValue)
        );
        Map<String, String> result = commandInvoker.execute(command, currentUser.getUsername());
        return ResponseEntity.ok(Result.ok("AI 配置已保存", result));
    }

    /**
     * 批量保存 AI 配置
     */
    @Operation(summary = "批量保存 AI 配置", description = "批量保存多个 AI 配置项，修改后即时生效")
    @PostMapping("/batch")
    public ResponseEntity<Result<List<Map<String, String>>>> batchSave(
            @RequestBody Map<String, String> configs,
            @AuthenticationPrincipal AppUser currentUser) {

        GenericAdminCommand<List<Map<String, String>>> command = new GenericAdminCommand<>(
                "BatchSaveAIConfig",
                String.format("批量保存 AI 配置 [%d 项]", configs.size()),
                () -> aiConfigService.batchSaveConfigs(configs)
        );
        List<Map<String, String>> results = commandInvoker.execute(command, currentUser.getUsername());
        return ResponseEntity.ok(Result.ok("批量保存完成", results));
    }

    /**
     * 重置为默认值
     */
    @Operation(summary = "重置 AI 配置", description = "将指定配置项重置为 application.yml 中的默认值")
    @PostMapping("/reset/{configKey}")
    public ResponseEntity<Result<Map<String, String>>> reset(
            @PathVariable String configKey,
            @AuthenticationPrincipal AppUser currentUser) {

        GenericAdminCommand<Map<String, String>> command = new GenericAdminCommand<>(
                "ResetAIConfig",
                String.format("重置 AI 配置 [%s]", configKey),
                () -> aiConfigService.resetConfig(configKey)
        );
        Map<String, String> result = commandInvoker.execute(command, currentUser.getUsername());
        return ResponseEntity.ok(Result.ok("已恢复默认值", result));
    }
}
