package com.nuaa.ai_prompthub.controller;

import com.nuaa.ai_prompthub.command.AdminCommandInvoker;
import com.nuaa.ai_prompthub.command.RunReviewChainCommand;
import com.nuaa.ai_prompthub.common.Result;
import com.nuaa.ai_prompthub.entity.AppUser;
import com.nuaa.ai_prompthub.entity.PromptReview;
import com.nuaa.ai_prompthub.review.ReviewResult;
import com.nuaa.ai_prompthub.service.PromptService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// 审核控制器（责任链模式的用户界面层）
// 命令模式：运行审核链通过 RunReviewChainCommand 封装，统一审计
@RestController
@RequestMapping("/api/reviews")
@Tag(name = "审核管理", description = "Prompt 审核链运行与审核历史查询接口（责任链模式）")
@SecurityRequirement(name = "Bearer Authentication")
public class ReviewController {

    private final PromptService promptService;
    private final AdminCommandInvoker commandInvoker;

    public ReviewController(PromptService promptService, AdminCommandInvoker commandInvoker) {
        this.promptService = promptService;
        this.commandInvoker = commandInvoker;
    }

    // 手动运行审核责任链（管理员）
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "运行审核链", description = "对指定 Prompt 运行完整的审核责任链（敏感词→内容质量→AI→终审）")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "审核完成"),
        @ApiResponse(responseCode = "404", description = "Prompt 不存在")
    })
    @PostMapping("/run/{promptId}")
    public ResponseEntity<Result<ReviewResult>> runReviewChain(
        @Parameter(description = "Prompt ID", required = true, example = "1")
        @PathVariable Long promptId,
        @AuthenticationPrincipal AppUser currentUser) {

        // 命令模式：创建审核链运行命令，通过 Invoker 统一执行并持久化审计记录
        RunReviewChainCommand command = new RunReviewChainCommand(promptService, promptId);
        ReviewResult result = commandInvoker.execute(command, currentUser.getUsername());
        return ResponseEntity.ok(Result.ok(result));
    }

    // 查询 Prompt 审核历史
    @Operation(summary = "查询审核历史", description = "获取指定 Prompt 的全部审核记录，按时间倒序")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "查询成功")
    })
    @GetMapping("/history/{promptId}")
    public ResponseEntity<Result<List<PromptReview>>> getReviewHistory(
        @Parameter(description = "Prompt ID", required = true, example = "1")
        @PathVariable Long promptId) {

        List<PromptReview> history = promptService.getReviewHistory(promptId);
        return ResponseEntity.ok(Result.ok(history));
    }
}
