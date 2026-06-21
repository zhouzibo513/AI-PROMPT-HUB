package com.nuaa.ai_prompthub.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

// Prompt 创建请求 DTO
@Data
@Schema(description = "Prompt 创建参数")
public class PromptCreateDTO {

    @Schema(description = "Prompt 标题", example = "Spring Boot 单元测试模板")
    @NotBlank(message = "标题不能为空")
    @Size(max = 200, message = "标题长度不能超过200个字符")
    private String title;

    @Schema(description = "Prompt 内容", example = "请帮我写一个...")
    @NotBlank(message = "内容不能为空")
    private String content;

    @Schema(description = "Prompt 摘要（可选）", example = "生成 Spring Boot 单元测试")
    @Size(max = 500, message = "摘要长度不能超过500个字符")
    private String summary;

    @Schema(description = "Prompt 类型", example = "CUSTOM", defaultValue = "CUSTOM",
        allowableValues = {"CODE", "ESSAY", "TRANSLATE", "CUSTOM"})
    private String promptType = "CUSTOM";

    @Schema(description = "分类ID（可选）", example = "1")
    private Long categoryId;

    @Schema(description = "标签ID列表（可选，与 tagNames 二选一）", example = "[1, 2, 3]")
    private java.util.List<Long> tagIds;

    @Schema(description = "标签名称列表（可选，支持自由输入，自动创建不存在的标签）", example = "[\"Java\", \"SpringBoot\", \"AI\"]")
    private java.util.List<String> tagNames;
}
