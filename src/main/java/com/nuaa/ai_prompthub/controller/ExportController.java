package com.nuaa.ai_prompthub.controller;

import com.nuaa.ai_prompthub.adapter.DataExporter;
import com.nuaa.ai_prompthub.adapter.PromptExportFactory;
import com.nuaa.ai_prompthub.entity.AppUser;
import com.nuaa.ai_prompthub.entity.Prompt;
import com.nuaa.ai_prompthub.exception.BusinessException;
import com.nuaa.ai_prompthub.repository.PromptRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.List;

// 数据导出控制器（适配器模式的用户界面层）
// 责任：提供 Prompt 数据导出 REST 接口，通过适配器将领域模型转换为 CSV/JSON/Markdown 格式。
@RestController
@RequestMapping("/api/export")
@Tag(name = "数据导出", description = "Prompt 数据导出接口（适配器模式：统一接口，多种目标格式）")
public class ExportController {

    private final PromptExportFactory exportFactory;
    private final PromptRepository promptRepository;

    public ExportController(PromptExportFactory exportFactory, PromptRepository promptRepository) {
        this.exportFactory = exportFactory;
        this.promptRepository = promptRepository;
    }

    // 导出当前用户的 Prompt 列表
    @Operation(summary = "批量导出我的 Prompt", description = "将当前登录用户的 Prompt 导出为指定格式")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "导出成功"),
        @ApiResponse(responseCode = "400", description = "不支持的格式")
    })
    @GetMapping("/prompts")
    @Transactional(readOnly = true)
    public ResponseEntity<byte[]> exportPrompts(
        @Parameter(description = "导出格式：csv/json/markdown", required = true)
        @RequestParam(defaultValue = "json") String format,
        @Parameter(description = "导出数量")
        @RequestParam(defaultValue = "20") int size,
        @AuthenticationPrincipal AppUser currentUser) {

        DataExporter<Prompt, String> exporter = exportFactory.getExporter(format);

        Page<Prompt> page = promptRepository
            .findByAuthor_IdAndIsDeletedFalse(currentUser.getId(),
                PageRequest.of(0, size, Sort.by("createTime").descending()));
        List<Prompt> prompts = page.getContent();

        if (prompts.isEmpty()) {
            throw new BusinessException("没有可导出的 Prompt 数据");
        }

        String exported = exporter.exportList(prompts);

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=prompts." + getExtension(format))
            .contentType(MediaType.parseMediaType(exporter.getMimeType()))
            .body(exported.getBytes(StandardCharsets.UTF_8));
    }

    // 导出单个 Prompt
    @Operation(summary = "导出单个 Prompt", description = "将指定 Prompt 导出为指定格式")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "导出成功"),
        @ApiResponse(responseCode = "404", description = "Prompt 不存在")
    })
    @GetMapping("/prompts/{id}")
    public ResponseEntity<byte[]> exportPrompt(
        @PathVariable Long id,
        @Parameter(description = "导出格式：csv/json/markdown", required = true)
        @RequestParam(defaultValue = "json") String format) {

        DataExporter<Prompt, String> exporter = exportFactory.getExporter(format);

        Prompt prompt = promptRepository.findByIdAndIsDeletedFalse(id)
            .orElseThrow(() -> new BusinessException("Prompt 不存在: " + id));

        String exported = exporter.export(prompt);

        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION,
                "attachment; filename=prompt_" + id + "." + getExtension(format))
            .contentType(MediaType.parseMediaType(exporter.getMimeType()))
            .body(exported.getBytes(StandardCharsets.UTF_8));
    }

    // 查看支持的导出格式
    @Operation(summary = "查看支持的格式", description = "查看所有支持的数据导出格式")
    @GetMapping("/formats")
    public ResponseEntity<List<String>> getSupportedFormats() {
        return ResponseEntity.ok(exportFactory.getSupportedFormats());
    }

    private String getExtension(String format) {
        return switch (format.toLowerCase()) {
            case "csv" -> "csv";
            case "markdown" -> "md";
            default -> "json";
        };
    }
}
