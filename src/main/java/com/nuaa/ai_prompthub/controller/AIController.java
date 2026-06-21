package com.nuaa.ai_prompthub.controller;

import com.nuaa.ai_prompthub.common.Result;
import com.nuaa.ai_prompthub.dto.ChatRequest;
import com.nuaa.ai_prompthub.dto.PromptAIRequest;
import com.nuaa.ai_prompthub.entity.AppUser;
import com.nuaa.ai_prompthub.proxy.AIService;
import com.nuaa.ai_prompthub.proxy.CachingAIServiceProxy;
import com.nuaa.ai_prompthub.proxy.RealAIService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

// AI 服务控制器（代理模式 + 装饰器模式 + 适配器模式）
// 责任：提供 AI 增强服务的 REST 接口。AI 调用经过装饰链（重试 → 限流 → 日志 → 缓存 → 真实服务）。
@RestController
@RequestMapping("/api/ai")
@Tag(name = "AI 服务", description = "Prompt AI 增强服务接口（装饰器模式：重试/限流/日志/缓存层层叠加）")
@SecurityRequirement(name = "Bearer Authentication")
public class AIController {

    // 装饰器模式：完整的装饰链（@Primary Bean）
    private final AIService aiService;
    // 缓存代理的直接引用（用于缓存管理操作）
    private final CachingAIServiceProxy aiServiceProxy;
    private final RealAIService realAIService;

    public AIController(AIService aiService,
                        CachingAIServiceProxy aiServiceProxy,
                        RealAIService realAIService) {
        this.aiService = aiService;
        this.aiServiceProxy = aiServiceProxy;
        this.realAIService = realAIService;
    }

    // 为指定 Prompt 生成优化建议
    @Operation(summary = "生成 Prompt 建议", description = "基于 Prompt 内容生成 AI 优化建议。可指定 provider 切换服务商。")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "生成成功"),
        @ApiResponse(responseCode = "400", description = "内容为空"),
        @ApiResponse(responseCode = "401", description = "未登录")
    })
    @PostMapping("/suggest")
    public ResponseEntity<Result<String>> suggest(
        @Parameter(description = "请求体（content 必填，provider 可选）", required = true)
        @Valid @RequestBody PromptAIRequest request,
        @AuthenticationPrincipal AppUser currentUser) {

        String suggestion = aiService.generateSuggestion(request.getContent(), request.getProvider());
        return ResponseEntity.ok(Result.ok(suggestion));
    }

    // 增强 Prompt 内容
    @Operation(summary = "增强 Prompt 内容", description = "对 Prompt 内容进行 AI 润色和结构化增强。可指定 provider 切换服务商。")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "增强成功"),
        @ApiResponse(responseCode = "400", description = "内容为空"),
        @ApiResponse(responseCode = "401", description = "未登录")
    })
    @PostMapping("/enhance")
    public ResponseEntity<Result<String>> enhance(
        @Parameter(description = "请求体（content 必填，provider 可选）", required = true)
        @Valid @RequestBody PromptAIRequest request,
        @AuthenticationPrincipal AppUser currentUser) {

        String enhanced = aiService.enhanceContent(request.getContent(), request.getProvider());
        return ResponseEntity.ok(Result.ok(enhanced));
    }

    // 自由对话（聊天）—— 不缓存，每次都是新对话
    @Operation(summary = "AI 自由对话", description = "与 AI 进行自由对话。传入消息内容和可选的 system prompt、provider。注意：聊天内容不缓存。")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "对话成功"),
        @ApiResponse(responseCode = "400", description = "消息内容为空"),
        @ApiResponse(responseCode = "401", description = "未登录")
    })
    @PostMapping("/chat")
    public ResponseEntity<Result<String>> chat(
        @Parameter(description = "对话请求（message 必填，systemPrompt/provider 可选）", required = true)
        @Valid @RequestBody ChatRequest request,
        @AuthenticationPrincipal AppUser currentUser) {

        String reply = aiService.chat(request.getSystemPrompt(), request.getMessage(), request.getProvider());
        return ResponseEntity.ok(Result.ok(reply));
    }

    // 查看缓存统计信息
    @Operation(summary = "查看缓存统计", description = "查看 AI 服务缓存代理的命中率、缓存大小等统计信息")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "查询成功")
    })
    @GetMapping("/cache-stats")
    public ResponseEntity<Result<Map<String, Object>>> cacheStats() {
        return ResponseEntity.ok(Result.ok(aiService.getCacheStats()));
    }

    // 清除缓存（管理员）
    @Operation(summary = "清除 AI 缓存", description = "清除所有 AI 服务缓存（管理员操作）")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "清除成功")
    })
    @DeleteMapping("/cache")
    public ResponseEntity<Result<String>> clearCache() {
        aiServiceProxy.clearCache();
        return ResponseEntity.ok(Result.ok("AI 缓存已清除"));
    }

    // 获取所有可用 AI 服务商
    @Operation(summary = "获取可用 AI 服务商列表", description = "返回所有已注册的 AI 服务商及其配置状态")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "查询成功")
    })
    @GetMapping("/providers")
    public ResponseEntity<Result<List<Map<String, Object>>>> getProviders() {
        return ResponseEntity.ok(Result.ok(realAIService.getAvailableProviders()));
    }

    // 获取当前使用的 AI 服务商
    @Operation(summary = "获取当前 AI 服务商", description = "返回当前正在使用的 AI 服务商信息")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "查询成功")
    })
    @GetMapping("/providers/current")
    public ResponseEntity<Result<Map<String, Object>>> getCurrentProvider() {
        return ResponseEntity.ok(Result.ok(realAIService.getCurrentProvider()));
    }

    // 切换 AI 服务商（运行时动态切换，无需重启）
    @Operation(summary = "切换 AI 服务商", description = "运行时动态切换 AI 服务商，无需重启服务。传入服务商名称如 'DeepSeek'、'Mimo'")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "切换成功"),
        @ApiResponse(responseCode = "400", description = "服务商名称无效或不支持")
    })
    @PutMapping("/providers/switch")
    public ResponseEntity<Result<Map<String, Object>>> switchProvider(
        @Parameter(description = "服务商名称（大小写不敏感），如 DeepSeek、Mimo", required = true)
        @RequestParam("name") String providerName) {

        Map<String, Object> result = realAIService.switchProvider(providerName);
        // 切换服务商后清除缓存，确保新请求使用新服务商
        aiServiceProxy.clearCache();
        result.put("cacheCleared", true);
        return ResponseEntity.ok(Result.ok(result));
    }
}
