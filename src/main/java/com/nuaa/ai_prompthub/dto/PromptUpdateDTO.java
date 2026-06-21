package com.nuaa.ai_prompthub.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;

// Prompt 更新请求 DTO
@Data
@Schema(description = "Prompt 更新参数")
public class PromptUpdateDTO {

    @Schema(description = "Prompt 标题（可选）", example = "更新后的标题")
    @Size(max = 200, message = "标题长度不能超过200个字符")
    private String title;

    @Schema(description = "Prompt 内容（可选）", example = "更新后的内容")
    private String content;

    @Schema(description = "Prompt 摘要（可选）", example = "更新后的摘要")
    @Size(max = 500, message = "摘要长度不能超过500个字符")
    private String summary;

    @Schema(description = "分类ID（可选）", example = "2")
    private Long categoryId;

    @Schema(description = "标签ID列表（可选，与 tagNames 二选一）", example = "[2, 3, 4]")
    private java.util.List<Long> tagIds;

    @Schema(description = "标签名称列表（可选，支持自由输入，自动创建不存在的标签）", example = "[\"Python\", \"AI\"]")
    private java.util.List<String> tagNames;
}
