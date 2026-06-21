package com.nuaa.ai_prompthub.controller;

import com.nuaa.ai_prompthub.command.AdminCommandInvoker;
import com.nuaa.ai_prompthub.command.GenericAdminCommand;
import com.nuaa.ai_prompthub.common.Result;
import com.nuaa.ai_prompthub.entity.AppUser;
import com.nuaa.ai_prompthub.entity.Category;
import com.nuaa.ai_prompthub.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// 分类控制器
// 命令模式：所有管理员写操作通过 GenericAdminCommand 封装，由 AdminCommandInvoker 统一执行和审计
@RestController
@RequestMapping("/api/categories")
@Tag(name = "分类管理", description = "Prompt 分类相关接口")
public class CategoryController {

    private final CategoryService categoryService;
    private final AdminCommandInvoker commandInvoker;

    public CategoryController(CategoryService categoryService, AdminCommandInvoker commandInvoker) {
        this.categoryService = categoryService;
        this.commandInvoker = commandInvoker;
    }

    // 查询所有分类
    @Operation(summary = "查询所有分类", description = "获取系统中所有的 Prompt 分类列表")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "查询成功")
    })
    @GetMapping
    public ResponseEntity<Result<List<Category>>> listCategories() {
        List<Category> categories = categoryService.listAll();
        return ResponseEntity.ok(Result.ok(categories));
    }

    // 新增分类（管理员）
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "新增分类", description = "创建新的 Prompt 分类（仅管理员）")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "创建成功"),
        @ApiResponse(responseCode = "400", description = "分类名称已存在")
    })
    @PostMapping
    public ResponseEntity<Result<Category>> createCategory(@RequestBody Category category,
                                                            @AuthenticationPrincipal AppUser currentUser) {
        GenericAdminCommand<Category> command = new GenericAdminCommand<>(
                "CreateCategory",
                "创建分类「" + category.getName() + "」",
                () -> categoryService.create(category.getName(), category.getDescription())
        );
        Category saved = commandInvoker.execute(command, currentUser.getUsername());
        return ResponseEntity.ok(Result.ok("创建成功", saved));
    }

    // 修改分类（管理员）
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "修改分类", description = "更新指定分类的信息（仅管理员）")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "更新成功"),
        @ApiResponse(responseCode = "400", description = "分类不存在或名称已存在")
    })
    @PutMapping("/{id}")
    public ResponseEntity<Result<Category>> updateCategory(
            @PathVariable Long id, @RequestBody Category category,
            @AuthenticationPrincipal AppUser currentUser) {
        GenericAdminCommand<Category> command = new GenericAdminCommand<>(
                "UpdateCategory",
                "更新分类 #" + id + " →「" + category.getName() + "」",
                () -> categoryService.update(id, category.getName(), category.getDescription())
        );
        Category saved = commandInvoker.execute(command, currentUser.getUsername());
        return ResponseEntity.ok(Result.ok("更新成功", saved));
    }

    // 删除分类（管理员）
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "删除分类", description = "删除指定分类（仅管理员）")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "删除成功"),
        @ApiResponse(responseCode = "400", description = "分类不存在")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Result<Void>> deleteCategory(@PathVariable Long id,
                                                        @AuthenticationPrincipal AppUser currentUser) {
        GenericAdminCommand<Void> command = new GenericAdminCommand<>(
                "DeleteCategory",
                "删除分类 #" + id,
                () -> {
                    categoryService.delete(id);
                    return null;
                }
        );
        commandInvoker.execute(command, currentUser.getUsername());
        return ResponseEntity.ok(Result.ok("删除成功", null));
    }
}
