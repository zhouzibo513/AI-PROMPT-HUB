package com.nuaa.ai_prompthub.controller;

import com.nuaa.ai_prompthub.annotation.LogOperation;
import com.nuaa.ai_prompthub.common.Result;
import com.nuaa.ai_prompthub.entity.AppUser;
import com.nuaa.ai_prompthub.service.FavoriteService;
import com.nuaa.ai_prompthub.vo.FavoriteVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

// 收藏控制器，负责用户的收藏管理
@RestController
@RequestMapping("/api/favorites")
@Tag(name = "收藏管理", description = "用户收藏 Prompt 的相关接口")
@SecurityRequirement(name = "Bearer Authentication")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    // 收藏指定 Prompt
    @LogOperation("收藏 Prompt")
    @Operation(summary = "收藏 Prompt", description = "将指定的 Prompt 加入收藏列表")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "收藏成功"),
        @ApiResponse(responseCode = "400", description = "已经收藏过或 Prompt 不存在"),
        @ApiResponse(responseCode = "401", description = "未登录")
    })
    @PostMapping("/{promptId}")
    public ResponseEntity<Result<FavoriteVO>> addFavorite(
        @Parameter(description = "Prompt ID", required = true, example = "1")
        @PathVariable Long promptId,
        @AuthenticationPrincipal AppUser currentUser) {
        
        FavoriteVO vo = favoriteService.addFavorite(currentUser.getId(), promptId);
        return ResponseEntity.ok(Result.ok(vo));
    }

    // 取消收藏指定 Prompt
    @LogOperation("取消收藏")
    @Operation(summary = "取消收藏", description = "从收藏列表中移除指定的 Prompt")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "取消收藏成功"),
        @ApiResponse(responseCode = "400", description = "未收藏该 Prompt"),
        @ApiResponse(responseCode = "401", description = "未登录")
    })
    @DeleteMapping("/{promptId}")
    public ResponseEntity<Result<Void>> removeFavorite(
        @Parameter(description = "Prompt ID", required = true, example = "1")
        @PathVariable Long promptId,
        
        @AuthenticationPrincipal AppUser currentUser) {
        
        favoriteService.removeFavorite(currentUser.getId(), promptId);
        return ResponseEntity.ok(Result.ok("取消收藏成功", null));
    }

    // 查询当前用户的收藏列表（分页）
    @Operation(summary = "查询我的收藏", description = "分页查询当前用户收藏的所有 Prompt")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "查询成功"),
        @ApiResponse(responseCode = "401", description = "未登录")
    })
    @GetMapping("/my")
    public ResponseEntity<Result<Page<FavoriteVO>>> myFavorites(
        @Parameter(description = "页码（从0开始）", example = "0")
        @RequestParam(defaultValue = "0") int page,
        
        @Parameter(description = "每页数量", example = "10")
        @RequestParam(defaultValue = "10") int size,
        
        @AuthenticationPrincipal AppUser currentUser) {
        
        Page<FavoriteVO> result = favoriteService.listUserFavorites(currentUser.getId(), page, size);
        return ResponseEntity.ok(Result.ok(result));
    }

    // 检查是否已收藏某 Prompt
    @Operation(summary = "检查收藏状态", description = "检查当前用户是否已收藏指定的 Prompt")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "查询成功，返回布尔值"),
        @ApiResponse(responseCode = "401", description = "未登录")
    })
    @GetMapping("/check/{promptId}")
    public ResponseEntity<Result<Boolean>> checkFavorite(
        @Parameter(description = "Prompt ID", required = true, example = "1")
        @PathVariable Long promptId,
        
        @AuthenticationPrincipal AppUser currentUser) {
        
        boolean isFavorited = favoriteService.isFavorited(currentUser.getId(), promptId);
        return ResponseEntity.ok(Result.ok(isFavorited));
    }
}
