package com.nuaa.ai_prompthub.controller;

import com.nuaa.ai_prompthub.annotation.LogOperation;
import com.nuaa.ai_prompthub.common.Result;
import com.nuaa.ai_prompthub.dto.CommentDTO;
import com.nuaa.ai_prompthub.entity.AppUser;
import com.nuaa.ai_prompthub.service.CommentService;
import com.nuaa.ai_prompthub.vo.CommentVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

// 评论控制器，负责用户的评论管理
@RestController
@RequestMapping("/api/comments")
@Tag(name = "评论管理", description = "用户对 Prompt 的评论相关接口")
@SecurityRequirement(name = "Bearer Authentication")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    // 发布评论
    @LogOperation("发布评论")
    @Operation(summary = "发布评论", description = "对指定的 Prompt 发表评论")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "评论成功"),
        @ApiResponse(responseCode = "400", description = "评论内容为空或 Prompt 不存在"),
        @ApiResponse(responseCode = "401", description = "未登录")
    })
    @PostMapping("/{promptId}")
    public ResponseEntity<Result<CommentVO>> addComment(
        @Parameter(description = "Prompt ID", required = true, example = "1")
        @PathVariable Long promptId,
        
        @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "评论内容", required = true)
        @Valid @RequestBody CommentDTO dto,
        
        @AuthenticationPrincipal AppUser currentUser) {
        
        CommentVO vo = commentService.addComment(currentUser.getId(), promptId, dto);
        return ResponseEntity.ok(Result.ok(vo));
    }

    // 删除评论
    @LogOperation("删除评论")
    @Operation(summary = "删除评论", description = "删除指定的评论（仅作者或管理员）")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "删除成功"),
        @ApiResponse(responseCode = "403", description = "无权删除"),
        @ApiResponse(responseCode = "404", description = "评论不存在")
    })
    @DeleteMapping("/{commentId}")
    public ResponseEntity<Result<Void>> deleteComment(
        @Parameter(description = "评论ID", required = true, example = "1")
        @PathVariable Long commentId,
        
        @AuthenticationPrincipal AppUser currentUser) {
        
        commentService.deleteComment(commentId, currentUser.getId());
        return ResponseEntity.ok(Result.ok("删除成功", null));
    }

    // 查询某 Prompt 的评论列表（分页）
    @Operation(summary = "查询 Prompt 的评论", description = "获取指定 Prompt 的评论列表（分页）")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "查询成功"),
        @ApiResponse(responseCode = "400", description = "Prompt 不存在")
    })
    @GetMapping("/prompt/{promptId}")
    public ResponseEntity<Result<Page<CommentVO>>> listPromptComments(
        @Parameter(description = "Prompt ID", required = true, example = "1")
        @PathVariable Long promptId,
        
        @Parameter(description = "页码（从0开始）", example = "0")
        @RequestParam(defaultValue = "0") int page,
        
        @Parameter(description = "每页数量", example = "10")
        @RequestParam(defaultValue = "10") int size) {
        
        Page<CommentVO> result = commentService.listPromptComments(promptId, page, size);
        return ResponseEntity.ok(Result.ok(result));
    }

    // 查询当前用户的评论历史
    @Operation(summary = "查询我的评论", description = "获取当前用户发表的所有评论")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "查询成功"),
        @ApiResponse(responseCode = "401", description = "未登录")
    })
    @GetMapping("/my")
    public ResponseEntity<Result<Page<CommentVO>>> myComments(
        @Parameter(description = "页码（从0开始）", example = "0")
        @RequestParam(defaultValue = "0") int page,
        
        @Parameter(description = "每页数量", example = "10")
        @RequestParam(defaultValue = "10") int size,
        
        @AuthenticationPrincipal AppUser currentUser) {
        
        Page<CommentVO> result = commentService.listUserComments(currentUser.getId(), page, size);
        return ResponseEntity.ok(Result.ok(result));
    }
}
