package com.nuaa.ai_prompthub.controller;

import com.nuaa.ai_prompthub.command.AdminCommandInvoker;
import com.nuaa.ai_prompthub.command.GenericAdminCommand;
import com.nuaa.ai_prompthub.common.Result;
import com.nuaa.ai_prompthub.entity.AppUser;
import com.nuaa.ai_prompthub.entity.SensitiveWord;
import com.nuaa.ai_prompthub.service.SensitiveWordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// 敏感词管理控制器（管理员专用）
// 命令模式：所有管理员写操作通过 GenericAdminCommand 封装，由 AdminCommandInvoker 统一执行和审计
@RestController
@RequestMapping("/api/admin/sensitive-words")
@Tag(name = "敏感词管理", description = "封禁词/敏感词的增删改查、批量导入、启用禁用管理")
@PreAuthorize("hasRole('ADMIN')")
public class SensitiveWordController {

    private final SensitiveWordService sensitiveWordService;
    private final AdminCommandInvoker commandInvoker;

    public SensitiveWordController(SensitiveWordService sensitiveWordService,
                                    AdminCommandInvoker commandInvoker) {
        this.sensitiveWordService = sensitiveWordService;
        this.commandInvoker = commandInvoker;
    }

    // 分页查询敏感词列表
    @Operation(summary = "查询敏感词列表", description = "管理员分页查询敏感词，支持按关键词搜索（匹配词/分类/备注）")
    @GetMapping
    public ResponseEntity<Result<Page<SensitiveWord>>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(Result.ok(sensitiveWordService.list(keyword, page, size)));
    }

    // 获取所有分类列表
    @Operation(summary = "查询分类列表", description = "获取敏感词库中所有已使用的分类")
    @GetMapping("/categories")
    public ResponseEntity<Result<List<String>>> categories() {
        return ResponseEntity.ok(Result.ok(sensitiveWordService.listCategories()));
    }

    // 新增单个敏感词
    @Operation(summary = "新增敏感词", description = "添加一条敏感词记录，词内容不可重复")
    @PostMapping
    public ResponseEntity<Result<SensitiveWord>> create(@RequestBody SensitiveWord word,
                                                         @AuthenticationPrincipal AppUser currentUser) {
        GenericAdminCommand<SensitiveWord> command = new GenericAdminCommand<>(
                "CreateSensitiveWord",
                "新增敏感词「" + word.getWord() + "」",
                () -> sensitiveWordService.create(word)
        );
        SensitiveWord result = commandInvoker.execute(command, currentUser.getUsername());
        return ResponseEntity.ok(Result.ok("添加成功", result));
    }

    // 批量新增敏感词
    @Operation(summary = "批量新增", description = "批量添加敏感词，自动跳过已存在的词")
    @PostMapping("/batch")
    public ResponseEntity<Result<Map<String, Object>>> batchCreate(
            @RequestBody BatchCreateRequest request,
            @AuthenticationPrincipal AppUser currentUser) {

        GenericAdminCommand<int[]> command = new GenericAdminCommand<>(
                "BatchCreateSensitiveWord",
                "批量新增敏感词（" + (request.getWords() != null ? request.getWords().size() : 0) + " 个）",
                () -> sensitiveWordService.batchCreate(
                        request.getWords(), request.getCategory(), request.getLevel())
        );
        int[] result = commandInvoker.execute(command, currentUser.getUsername());

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("created", result[0]);
        data.put("skipped", result[1]);
        return ResponseEntity.ok(Result.ok("批量添加完成", data));
    }

    // 更新敏感词
    @Operation(summary = "更新敏感词", description = "修改敏感词内容、分类、等级、备注等字段")
    @PutMapping("/{id}")
    public ResponseEntity<Result<SensitiveWord>> update(
            @PathVariable Long id,
            @RequestBody SensitiveWord word,
            @AuthenticationPrincipal AppUser currentUser) {

        GenericAdminCommand<SensitiveWord> command = new GenericAdminCommand<>(
                "UpdateSensitiveWord",
                "更新敏感词 #" + id,
                () -> sensitiveWordService.update(id, word)
        );
        SensitiveWord result = commandInvoker.execute(command, currentUser.getUsername());
        return ResponseEntity.ok(Result.ok("更新成功", result));
    }

    // 删除敏感词
    @Operation(summary = "删除敏感词", description = "物理删除一条敏感词记录")
    @DeleteMapping("/{id}")
    public ResponseEntity<Result<Void>> delete(@PathVariable Long id,
                                                @AuthenticationPrincipal AppUser currentUser) {
        GenericAdminCommand<Void> command = new GenericAdminCommand<>(
                "DeleteSensitiveWord",
                "删除敏感词 #" + id,
                () -> {
                    sensitiveWordService.delete(id);
                    return null;
                }
        );
        commandInvoker.execute(command, currentUser.getUsername());
        return ResponseEntity.ok(Result.ok("删除成功", null));
    }

    // 切换启用/禁用状态
    @Operation(summary = "启用/禁用", description = "切换敏感词的启用状态，禁用后不参与审核")
    @PutMapping("/{id}/toggle")
    public ResponseEntity<Result<SensitiveWord>> toggleEnabled(@PathVariable Long id,
                                                                @AuthenticationPrincipal AppUser currentUser) {
        GenericAdminCommand<SensitiveWord> command = new GenericAdminCommand<>(
                "ToggleSensitiveWord",
                "切换敏感词 #" + id + " 启用状态",
                () -> sensitiveWordService.toggleEnabled(id)
        );
        SensitiveWord word = commandInvoker.execute(command, currentUser.getUsername());
        String msg = word.getEnabled() ? "已启用" : "已禁用";
        return ResponseEntity.ok(Result.ok(msg, word));
    }

    // 手动刷新缓存
    @Operation(summary = "刷新缓存", description = "手动刷新敏感词内存缓存，通常数据变更后自动刷新")
    @PostMapping("/refresh-cache")
    public ResponseEntity<Result<Void>> refreshCache(@AuthenticationPrincipal AppUser currentUser) {
        GenericAdminCommand<Void> command = new GenericAdminCommand<>(
                "RefreshSensitiveWordCache",
                "手动刷新敏感词缓存",
                () -> {
                    sensitiveWordService.refreshCache();
                    return null;
                }
        );
        commandInvoker.execute(command, currentUser.getUsername());
        return ResponseEntity.ok(Result.ok("缓存已刷新", null));
    }

    // 批量新增请求体
    @lombok.Data
    public static class BatchCreateRequest {
        private List<String> words;
        private String category;
        private Integer level;
    }
}
