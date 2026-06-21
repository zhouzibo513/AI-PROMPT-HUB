package com.nuaa.ai_prompthub.controller;

import com.nuaa.ai_prompthub.common.Result;
import com.nuaa.ai_prompthub.entity.Prompt;
import com.nuaa.ai_prompthub.repository.AppUserRepository;
import com.nuaa.ai_prompthub.repository.CategoryRepository;
import com.nuaa.ai_prompthub.repository.PromptRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

// 公开数据控制器——无需登录即可访问的统计数据（首页大屏数字、精选提示词）
@RestController
@RequestMapping("/api/public")
@Tag(name = "公开数据", description = "无需登录的公开统计接口（首页数字、精选提示词等）")
public class PublicController {

    private final AppUserRepository userRepository;
    private final PromptRepository promptRepository;
    private final CategoryRepository categoryRepository;

    public PublicController(AppUserRepository userRepository,
                            PromptRepository promptRepository,
                            CategoryRepository categoryRepository) {
        this.userRepository = userRepository;
        this.promptRepository = promptRepository;
        this.categoryRepository = categoryRepository;
    }

    @Operation(summary = "首页统计数据", description = "返回已发布的 Prompt 数、分类数、创作者数、社区成员数（无需登录）")
    @GetMapping("/stats")
    public ResponseEntity<Result<Map<String, Object>>> getPublicStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("publishedPrompts", promptRepository.countByStatusAndIsDeletedFalse("PUBLISHED"));
        stats.put("totalCategories", categoryRepository.count());
        stats.put("activeCreators", promptRepository.countDistinctAuthorsByStatusAndIsDeletedFalse("PUBLISHED"));
        stats.put("totalUsers", userRepository.count());
        return ResponseEntity.ok(Result.ok(stats));
    }

    @Operation(summary = "精选提示词 Top6", description = "返回浏览量最高的 6 条已发布 Prompt（无需登录）")
    @Transactional(readOnly = true)
    @GetMapping("/top-prompts")
    public ResponseEntity<Result<List<Map<String, Object>>>> getTopPrompts() {
        List<Prompt> top = promptRepository
                .findTop6ByStatusAndIsDeletedFalseOrderByViewCountDesc("PUBLISHED");

        List<Map<String, Object>> result = top.stream().map(p -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("id", p.getId());
            item.put("title", p.getTitle());
            item.put("summary", p.getSummary() != null ? p.getSummary() : "");
            item.put("viewCount", p.getViewCount());
            item.put("favoriteCount", p.getFavoriteCount());
            item.put("ratingAvg", p.getRatingAvg());
            item.put("authorName", p.getAuthor() != null ? p.getAuthor().getNickname() != null
                    ? p.getAuthor().getNickname() : p.getAuthor().getUsername() : "未知");
            return item;
        }).collect(Collectors.toList());

        return ResponseEntity.ok(Result.ok(result));
    }
}
