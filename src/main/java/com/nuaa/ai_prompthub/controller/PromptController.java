package com.nuaa.ai_prompthub.controller;

import com.nuaa.ai_prompthub.annotation.LogOperation;
import com.nuaa.ai_prompthub.command.AdminCommandInvoker;
import com.nuaa.ai_prompthub.command.OfflinePromptCommand;
import com.nuaa.ai_prompthub.command.PublishPromptCommand;
import com.nuaa.ai_prompthub.command.RejectPromptCommand;
import com.nuaa.ai_prompthub.common.Result;
import com.nuaa.ai_prompthub.dto.PromptCreateDTO;
import com.nuaa.ai_prompthub.dto.PromptUpdateDTO;
import com.nuaa.ai_prompthub.entity.AppUser;
import com.nuaa.ai_prompthub.facade.PromptFacade;
import com.nuaa.ai_prompthub.service.PromptService;
import com.nuaa.ai_prompthub.vo.PromptVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

// Prompt 控制器，负责 Prompt 的增删改查和状态管理
// 外观模式：通过 PromptFacade 统一访问 CRUD、查询、状态管理子系统
@RestController
@RequestMapping("/api/prompts")
@Tag(name = "Prompt管理", description = "Prompt 创建、编辑、删除、查询及状态管理接口")
@SecurityRequirement(name = "Bearer Authentication")
public class PromptController {

    private final PromptFacade promptFacade;
    private final PromptService promptService;
    private final AdminCommandInvoker commandInvoker;

    public PromptController(PromptFacade promptFacade,
                            PromptService promptService,
                            AdminCommandInvoker commandInvoker) {
        this.promptFacade = promptFacade;
        this.promptService = promptService;
        this.commandInvoker = commandInvoker;
    }

    // 创建新的 Prompt，默认状态为草稿
    @LogOperation("创建 Prompt")
    @Operation(summary = "创建 Prompt", description = "用户创建一条新的 Prompt，创建后状态默认为 DRAFT（草稿）")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "创建成功，返回 Prompt 详情"),
        @ApiResponse(responseCode = "400", description = "请求参数校验失败"),
        @ApiResponse(responseCode = "401", description = "未登录")
    })
    @PostMapping
    public ResponseEntity<Result<PromptVO>> create(
        @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "Prompt 创建参数（标题和内容必填）", required = true)
        @Valid @RequestBody PromptCreateDTO dto,
        @AuthenticationPrincipal AppUser currentUser) {
        
        PromptVO vo = promptFacade.createPrompt(dto, currentUser.getId());
        return ResponseEntity.ok(Result.ok(vo));
    }

    // 根据 ID 查询 Prompt 详情，包含作者信息和标签列表（作者和管理员可查看非发布状态的 Prompt）
    @Operation(summary = "查询 Prompt 详情", description = "根据 Prompt ID 查询详细信息，同时返回作者信息和标签列表。作者和管理员可查看非发布状态的 Prompt。")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "查询成功，返回 Prompt 详情"),
        @ApiResponse(responseCode = "404", description = "Prompt 不存在或已删除")
    })
    @GetMapping("/{id}")
    public ResponseEntity<Result<PromptVO>> getById(
        @Parameter(description = "Prompt ID", required = true, example = "1")
        @PathVariable Long id,
        @AuthenticationPrincipal AppUser currentUser) {

        Long userId = currentUser != null ? currentUser.getId() : null;
        PromptVO vo = promptFacade.getPromptById(id, userId);
        return ResponseEntity.ok(Result.ok(vo));
    }

    // 查询 Prompt 增强详情（装饰器模式：字数统计+关键词提取+内容预览）
    @LogOperation("查询 Prompt 增强详情")
    @Operation(summary = "查询 Prompt 增强详情", description = "返回 Prompt 详情及装饰器增强属性（字数统计、关键词、内容预览、质量评分）")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "查询成功"),
        @ApiResponse(responseCode = "404", description = "Prompt 不存在")
    })
    @GetMapping("/{id}/detail")
    public ResponseEntity<Result<PromptVO>> getDetail(
        @Parameter(description = "Prompt ID", required = true, example = "1")
        @PathVariable Long id,
        @AuthenticationPrincipal AppUser currentUser) {

        Long userId = currentUser != null ? currentUser.getId() : null;
        PromptVO vo = promptFacade.getPromptDetail(id, userId);
        return ResponseEntity.ok(Result.ok(vo));
    }

    // 按条件分页查询已发布的 Prompt 列表，支持排序
    @Operation(summary = "分页查询 Prompt", description = "按分类筛选和关键词搜索已发布的 Prompt，支持分页和多种排序方式（最新/热度/评分）")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "查询成功"),
        @ApiResponse(responseCode = "400", description = "参数格式错误或不支持的排序策略")
    })
    @GetMapping
    public ResponseEntity<Result<Page<PromptVO>>> list(
        @Parameter(description = "分类ID（可选，不传则查询全部）", example = "1")
        @RequestParam(required = false) Long categoryId,
        
        @Parameter(description = "搜索关键词（可选，匹配标题和摘要）", example = "Spring")
        @RequestParam(required = false) String keyword,
        
        @Parameter(description = "排序策略（LATEST=最新, POPULARITY=热度, RATING=评分，默认 LATEST）", example = "LATEST")
        @RequestParam(required = false, defaultValue = "LATEST") String sortBy,
        
        @Parameter(description = "页码（从0开始）", required = true, example = "0")
        @RequestParam(defaultValue = "0") int page,
        
        @Parameter(description = "每页数量", required = true, example = "10")
        @RequestParam(defaultValue = "10") int size) {
        
        Page<PromptVO> result = promptFacade.listPrompts(categoryId, keyword, sortBy, page, size);
        return ResponseEntity.ok(Result.ok(result));
    }

    // 编辑现有 Prompt，仅作者可编辑自己的 Prompt
    @LogOperation("编辑 Prompt")
    @Operation(summary = "编辑 Prompt", description = "修改 Prompt 标题、内容等信息，只有作者本人可编辑")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "编辑成功"),
        @ApiResponse(responseCode = "400", description = "参数校验失败"),
        @ApiResponse(responseCode = "403", description = "无权编辑他人的 Prompt"),
        @ApiResponse(responseCode = "404", description = "Prompt 不存在")
    })
    @PutMapping("/{id}")
    public ResponseEntity<Result<PromptVO>> update(
        @Parameter(description = "Prompt ID", required = true, example = "1")
        @PathVariable Long id,
        
        @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "修改内容（只传需要修改的字段）", required = true)
        @Valid @RequestBody PromptUpdateDTO dto,
        
        @AuthenticationPrincipal AppUser currentUser) {
        
        PromptVO vo = promptFacade.updatePrompt(id, dto, currentUser.getId());
        return ResponseEntity.ok(Result.ok(vo));
    }

    // 删除指定 Prompt（逻辑删除），仅作者或管理员可操作
    @LogOperation("删除 Prompt")
    @Operation(summary = "删除 Prompt", description = "逻辑删除 Prompt，仅作者本人或管理员可操作")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "删除成功"),
        @ApiResponse(responseCode = "403", description = "无权删除"),
        @ApiResponse(responseCode = "404", description = "Prompt 不存在")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Result<Void>> delete(
        @Parameter(description = "Prompt ID", required = true, example = "1")
        @PathVariable Long id,
        
        @AuthenticationPrincipal AppUser currentUser) {
        
        promptFacade.deletePrompt(id, currentUser.getId());
        return ResponseEntity.ok(Result.ok("删除成功", null));
    }

    // 查询当前用户的 Prompt 列表
    @Operation(summary = "查询我的 Prompt", description = "分页查询当前登录用户创建的所有 Prompt")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "查询成功"),
        @ApiResponse(responseCode = "401", description = "未登录")
    })
    @GetMapping("/my")
    public ResponseEntity<Result<Page<PromptVO>>> myPrompts(
        @Parameter(description = "页码（从0开始）", example = "0")
        @RequestParam(defaultValue = "0") int page,
        
        @Parameter(description = "每页数量", example = "10")
        @RequestParam(defaultValue = "10") int size,
        
        @AuthenticationPrincipal AppUser currentUser) {
        
        Page<PromptVO> result = promptFacade.listUserPrompts(currentUser.getId(), page, size);
        return ResponseEntity.ok(Result.ok(result));
    }

    // 管理员查询所有 Prompt 列表（支持状态过滤）
    @PreAuthorize("hasRole('ADMIN')")
    @LogOperation("管理员查询 Prompt 列表")
    @Operation(summary = "管理员查询 Prompt", description = "管理员分页查询所有 Prompt，支持按状态过滤")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "查询成功"),
        @ApiResponse(responseCode = "403", description = "无管理员权限")
    })
    @GetMapping("/admin")
    public ResponseEntity<Result<Page<PromptVO>>> adminList(
        @Parameter(description = "状态过滤（可选：DRAFT/PENDING/PUBLISHED/OFFLINE）")
        @RequestParam(required = false) String status,
        
        @Parameter(description = "页码（从0开始）", example = "0")
        @RequestParam(defaultValue = "0") int page,
        
        @Parameter(description = "每页数量", example = "15")
        @RequestParam(defaultValue = "15") int size) {
        
        Page<PromptVO> result = promptFacade.adminListPrompts(status, page, size);
        return ResponseEntity.ok(Result.ok(result));
    }
    
    // 状态管理相关接口（状态模式）
    
    // 提交审核：DRAFT → PENDING，只有作者可以操作
    @LogOperation("提交 Prompt 审核")
    @Operation(summary = "提交审核", description = "将草稿状态的 Prompt 提交审核，状态变为 PENDING，等待管理员审核")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "提交成功"),
        @ApiResponse(responseCode = "400", description = "状态不允许提交（如已经是待审核或已发布状态）"),
        @ApiResponse(responseCode = "403", description = "无权限操作（非作者）"),
        @ApiResponse(responseCode = "404", description = "Prompt 不存在")
    })
    @PostMapping("/{id}/submit")
    public ResponseEntity<Result<Void>> submitForReview(
        @Parameter(description = "Prompt ID", required = true, example = "1")
        @PathVariable Long id,
        @AuthenticationPrincipal AppUser currentUser) {
        
        promptFacade.submitForReview(id, currentUser.getId());
        return ResponseEntity.ok(Result.ok(null));
    }
    
    // 发布 Prompt：PENDING → PUBLISHED，只有管理员可以操作
    @LogOperation("发布 Prompt")
    @Operation(summary = "发布 Prompt", description = "管理员审核通过后发布 Prompt，状态变为 PUBLISHED，设置发布时间")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "发布成功"),
        @ApiResponse(responseCode = "400", description = "状态不允许发布（如不是待审核状态）"),
        @ApiResponse(responseCode = "403", description = "无权限操作（需要管理员角色）"),
        @ApiResponse(responseCode = "404", description = "Prompt 不存在")
    })
    @PostMapping("/{id}/publish")
    public ResponseEntity<Result<Void>> publishPrompt(
        @Parameter(description = "Prompt ID", required = true, example = "1")
        @PathVariable Long id,

        @Parameter(description = "审核意见（可选）")
        @RequestParam(required = false) String comment,

        @AuthenticationPrincipal AppUser currentUser) {

        // 命令模式：创建发布命令，通过 Invoker 统一执行并持久化审计记录
        PublishPromptCommand command = new PublishPromptCommand(
                promptService, id, currentUser.getId(), comment);
        commandInvoker.execute(command, currentUser.getUsername());
        return ResponseEntity.ok(Result.ok(null));
    }
    
    // 下架 Prompt：PUBLISHED → OFFLINE，作者或管理员可以操作
    @LogOperation("下架 Prompt")
    @Operation(summary = "下架 Prompt", description = "将已发布的 Prompt 下架，状态变为 OFFLINE，不再对外展示")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "下架成功"),
        @ApiResponse(responseCode = "400", description = "状态不允许下架（如不是已发布状态）"),
        @ApiResponse(responseCode = "403", description = "无权限操作（非作者且非管理员）"),
        @ApiResponse(responseCode = "404", description = "Prompt 不存在")
    })
    @PostMapping("/{id}/offline")
    public ResponseEntity<Result<Void>> offlinePrompt(
        @Parameter(description = "Prompt ID", required = true, example = "1")
        @PathVariable Long id,
        
        @Parameter(description = "下架原因（可选）")
        @RequestParam(required = false) String comment,
        
        @AuthenticationPrincipal AppUser currentUser) {
        
        // 命令模式：创建下架命令，通过 Invoker 统一执行并持久化审计记录
        OfflinePromptCommand command = new OfflinePromptCommand(
                promptService, id, currentUser.getId(), comment);
        commandInvoker.execute(command, currentUser.getUsername());
        return ResponseEntity.ok(Result.ok(null));
    }
    
    // 拒绝审核：PENDING → DRAFT，只有管理员可以操作
    @LogOperation("拒绝 Prompt 审核")
    @Operation(summary = "拒绝审核", description = "管理员拒绝审核，Prompt 返回草稿状态，作者可以重新编辑后再次提交")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "拒绝成功"),
        @ApiResponse(responseCode = "400", description = "状态不允许拒绝（如不是待审核状态）"),
        @ApiResponse(responseCode = "403", description = "无权限操作（需要管理员角色）"),
        @ApiResponse(responseCode = "404", description = "Prompt 不存在")
    })
    @PostMapping("/{id}/reject")
    public ResponseEntity<Result<Void>> rejectPrompt(
        @Parameter(description = "Prompt ID", required = true, example = "1")
        @PathVariable Long id,
        
        @Parameter(description = "拒绝原因")
        @RequestParam(required = false) String comment,
        
        @AuthenticationPrincipal AppUser currentUser) {
        
        // 命令模式：创建拒绝命令，通过 Invoker 统一执行并持久化审计记录
        RejectPromptCommand command = new RejectPromptCommand(
                promptService, id, currentUser.getId(), comment);
        commandInvoker.execute(command, currentUser.getUsername());
        return ResponseEntity.ok(Result.ok(null));
    }
    
    // 重新编辑：OFFLINE → DRAFT，只有作者可以操作
    @LogOperation("重新编辑 Prompt")
    @Operation(summary = "重新编辑", description = "将下架的 Prompt 恢复为草稿状态，作者可以重新编辑后再次提交审核")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "操作成功"),
        @ApiResponse(responseCode = "400", description = "状态不允许操作（如不是下架状态）"),
        @ApiResponse(responseCode = "403", description = "无权限操作（非作者）"),
        @ApiResponse(responseCode = "404", description = "Prompt 不存在")
    })
    @PostMapping("/{id}/revert")
    public ResponseEntity<Result<Void>> revertToDraft(
        @Parameter(description = "Prompt ID", required = true, example = "1")
        @PathVariable Long id,
        @AuthenticationPrincipal AppUser currentUser) {
        
        promptFacade.revertToDraft(id, currentUser.getId());
        return ResponseEntity.ok(Result.ok(null));
    }
}
