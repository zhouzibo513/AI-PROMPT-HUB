package com.nuaa.ai_prompthub.controller;

import com.nuaa.ai_prompthub.common.Result;
import com.nuaa.ai_prompthub.entity.Tag;
import com.nuaa.ai_prompthub.repository.TagRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// 标签控制器
@RestController
@RequestMapping("/api/tags")
@io.swagger.v3.oas.annotations.tags.Tag(name = "标签管理", description = "Prompt 标签相关接口")
public class TagController {

    private final TagRepository tagRepository;

    public TagController(TagRepository tagRepository) {
        this.tagRepository = tagRepository;
    }

    // 查询所有标签
    @Operation(summary = "查询所有标签", description = "获取系统中所有的 Prompt 标签列表")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "查询成功")
    })
    @GetMapping
    public ResponseEntity<Result<List<Tag>>> listTags() {
        List<Tag> tags = tagRepository.findAll();
        return ResponseEntity.ok(Result.ok(tags));
    }

    // 搜索标签（按名称模糊匹配）
    @Operation(summary = "搜索标签", description = "根据关键词搜索匹配的标签")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "查询成功")
    })
    @GetMapping("/search")
    public ResponseEntity<Result<List<Tag>>> searchTags(
        @Parameter(description = "搜索关键词", example = "Java")
        @RequestParam String keyword) {
        
        List<Tag> tags = tagRepository.findByNameContainingIgnoreCase(keyword);
        return ResponseEntity.ok(Result.ok(tags));
    }
}
