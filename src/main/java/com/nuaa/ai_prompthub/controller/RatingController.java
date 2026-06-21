package com.nuaa.ai_prompthub.controller;

import com.nuaa.ai_prompthub.annotation.LogOperation;
import com.nuaa.ai_prompthub.common.Result;
import com.nuaa.ai_prompthub.dto.RatingDTO;
import com.nuaa.ai_prompthub.entity.AppUser;
import com.nuaa.ai_prompthub.service.RatingService;
import com.nuaa.ai_prompthub.vo.RatingVO;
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

// 评分控制器，负责用户的评分管理
@RestController
@RequestMapping("/api/ratings")
@Tag(name = "评分管理", description = "用户对 Prompt 的评分相关接口")
@SecurityRequirement(name = "Bearer Authentication")
public class RatingController {

    private final RatingService ratingService;

    public RatingController(RatingService ratingService) {
        this.ratingService = ratingService;
    }

    // 给指定 Prompt 评分（首次或修改）
    @LogOperation("给 Prompt 评分")
    @Operation(summary = "给 Prompt 评分", description = "对指定的 Prompt 进行评分（1-5分），如果已评分则更新分数")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "评分成功"),
        @ApiResponse(responseCode = "400", description = "评分参数错误或 Prompt 不存在"),
        @ApiResponse(responseCode = "401", description = "未登录")
    })
    @PostMapping("/{promptId}")
    public ResponseEntity<Result<RatingVO>> ratePrompt(
        @Parameter(description = "Prompt ID", required = true, example = "1")
        @PathVariable Long promptId,
        
        @io.swagger.v3.oas.annotations.parameters.RequestBody(
            description = "评分参数（score: 1-5）", required = true)
        @Valid @RequestBody RatingDTO dto,
        
        @AuthenticationPrincipal AppUser currentUser) {
        
        RatingVO vo = ratingService.ratePrompt(currentUser.getId(), promptId, dto);
        return ResponseEntity.ok(Result.ok(vo));
    }

    // 查询某 Prompt 的所有评分列表
    @Operation(summary = "查询 Prompt 的评分", description = "获取指定 Prompt 的所有用户评分列表")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "查询成功"),
        @ApiResponse(responseCode = "400", description = "Prompt 不存在")
    })
    @GetMapping("/prompt/{promptId}")
    public ResponseEntity<Result<List<RatingVO>>> listPromptRatings(
        @Parameter(description = "Prompt ID", required = true, example = "1")
        @PathVariable Long promptId) {
        
        List<RatingVO> result = ratingService.listPromptRatings(promptId);
        return ResponseEntity.ok(Result.ok(result));
    }

    // 查询当前用户的评分历史
    @Operation(summary = "查询我的评分", description = "获取当前用户的所有评分记录")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "查询成功"),
        @ApiResponse(responseCode = "401", description = "未登录")
    })
    @GetMapping("/my")
    public ResponseEntity<Result<List<RatingVO>>> myRatings(
        @AuthenticationPrincipal AppUser currentUser) {
        
        List<RatingVO> result = ratingService.listUserRatings(currentUser.getId());
        return ResponseEntity.ok(Result.ok(result));
    }

    // 检查是否已评分
    @Operation(summary = "检查评分状态", description = "检查当前用户是否已对指定 Prompt 评分")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "查询成功，返回布尔值"),
        @ApiResponse(responseCode = "401", description = "未登录")
    })
    @GetMapping("/check/{promptId}")
    public ResponseEntity<Result<Boolean>> checkRating(
        @Parameter(description = "Prompt ID", required = true, example = "1")
        @PathVariable Long promptId,
        
        @AuthenticationPrincipal AppUser currentUser) {
        
        boolean hasRated = ratingService.hasRated(currentUser.getId(), promptId);
        return ResponseEntity.ok(Result.ok(hasRated));
    }
}
