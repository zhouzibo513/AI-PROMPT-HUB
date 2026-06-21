package com.nuaa.ai_prompthub.controller;

import com.nuaa.ai_prompthub.common.Result;
import com.nuaa.ai_prompthub.repository.AppUserRepository;
import com.nuaa.ai_prompthub.repository.CategoryRepository;
import com.nuaa.ai_prompthub.repository.PromptRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

// 管理后台统计控制器
@RestController
@RequestMapping("/api/admin")
@Tag(name = "管理后台统计", description = "管理员 Dashboard 统计数据接口")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final AppUserRepository userRepository;
    private final PromptRepository promptRepository;
    private final CategoryRepository categoryRepository;

    public AdminController(AppUserRepository userRepository,
                           PromptRepository promptRepository,
                           CategoryRepository categoryRepository) {
        this.userRepository = userRepository;
        this.promptRepository = promptRepository;
        this.categoryRepository = categoryRepository;
    }

    // 获取 Dashboard 统计数据
    @Operation(summary = "Dashboard 统计", description = "返回用户数、Prompt 数、各状态 Prompt 数等统计数据")
    @GetMapping("/stats")
    public ResponseEntity<Result<Map<String, Object>>> getStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalUsers", userRepository.count());
        stats.put("totalPrompts", promptRepository.countByIsDeletedFalse());
        stats.put("publishedPrompts", promptRepository.countByStatusAndIsDeletedFalse("PUBLISHED"));
        stats.put("pendingPrompts", promptRepository.countByStatusAndIsDeletedFalse("PENDING"));
        stats.put("draftPrompts", promptRepository.countByStatusAndIsDeletedFalse("DRAFT"));
        stats.put("offlinePrompts", promptRepository.countByStatusAndIsDeletedFalse("OFFLINE"));
        stats.put("totalCategories", categoryRepository.count());
        return ResponseEntity.ok(Result.ok(stats));
    }
}
