package com.nuaa.ai_prompthub.controller;

import com.nuaa.ai_prompthub.annotation.LogOperation;
import com.nuaa.ai_prompthub.common.Result;
import com.nuaa.ai_prompthub.entity.AppUser;
import com.nuaa.ai_prompthub.service.FollowService;
import com.nuaa.ai_prompthub.vo.FollowVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// 关注控制器，负责用户的关注管理
@RestController
@RequestMapping("/api/follows")
@Tag(name = "关注管理", description = "用户之间的关注关系接口")
@SecurityRequirement(name = "Bearer Authentication")
public class FollowController {

    private final FollowService followService;

    public FollowController(FollowService followService) {
        this.followService = followService;
    }

    // 关注作者
    @LogOperation("关注作者")
    @Operation(summary = "关注作者", description = "关注指定的作者")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "关注成功"),
        @ApiResponse(responseCode = "400", description = "已经关注或不能关注自己"),
        @ApiResponse(responseCode = "401", description = "未登录")
    })
    @PostMapping("/{authorId}")
    public ResponseEntity<Result<FollowVO>> followAuthor(
        @Parameter(description = "作者ID", required = true, example = "2")
        @PathVariable Long authorId,
        
        @AuthenticationPrincipal AppUser currentUser) {
        
        FollowVO vo = followService.followAuthor(currentUser.getId(), authorId);
        return ResponseEntity.ok(Result.ok(vo));
    }

    // 取消关注
    @LogOperation("取消关注")
    @Operation(summary = "取消关注", description = "取消对指定作者的关注")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "取消关注成功"),
        @ApiResponse(responseCode = "400", description = "未关注该作者"),
        @ApiResponse(responseCode = "401", description = "未登录")
    })
    @DeleteMapping("/{authorId}")
    public ResponseEntity<Result<Void>> unfollowAuthor(
        @Parameter(description = "作者ID", required = true, example = "2")
        @PathVariable Long authorId,
        
        @AuthenticationPrincipal AppUser currentUser) {
        
        followService.unfollowAuthor(currentUser.getId(), authorId);
        return ResponseEntity.ok(Result.ok("取消关注成功", null));
    }

    // 查询我关注的作者
    @Operation(summary = "查询我关注的", description = "获取当前用户关注的所有作者列表")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "查询成功"),
        @ApiResponse(responseCode = "401", description = "未登录")
    })
    @GetMapping("/following")
    public ResponseEntity<Result<List<FollowVO>>> myFollowing(
        @AuthenticationPrincipal AppUser currentUser) {
        
        List<FollowVO> result = followService.listFollowing(currentUser.getId());
        return ResponseEntity.ok(Result.ok(result));
    }

    // 查询我的粉丝
    @Operation(summary = "查询我的粉丝", description = "获取当前用户的粉丝列表")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "查询成功"),
        @ApiResponse(responseCode = "401", description = "未登录")
    })
    @GetMapping("/followers")
    public ResponseEntity<Result<List<FollowVO>>> myFollowers(
        @AuthenticationPrincipal AppUser currentUser) {
        
        List<FollowVO> result = followService.listFollowers(currentUser.getId());
        return ResponseEntity.ok(Result.ok(result));
    }

    // 检查是否已关注
    @Operation(summary = "检查关注状态", description = "检查是否已关注指定作者")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "查询成功"),
        @ApiResponse(responseCode = "401", description = "未登录")
    })
    @GetMapping("/check/{authorId}")
    public ResponseEntity<Result<Boolean>> checkFollow(
        @Parameter(description = "作者ID", required = true, example = "2")
        @PathVariable Long authorId,
        
        @AuthenticationPrincipal AppUser currentUser) {
        
        boolean isFollowing = followService.isFollowing(currentUser.getId(), authorId);
        return ResponseEntity.ok(Result.ok(isFollowing));
    }
}
