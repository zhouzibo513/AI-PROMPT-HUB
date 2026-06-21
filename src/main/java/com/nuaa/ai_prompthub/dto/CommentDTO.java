package com.nuaa.ai_prompthub.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

// 评论请求 DTO
@Data
@Schema(description = "评论参数")
public class CommentDTO {

    @Schema(description = "评论内容", example = "这个 Prompt 很有用！")
    @NotBlank(message = "评论内容不能为空")
    @Size(max = 1000, message = "评论内容不能超过1000个字符")
    private String content;
}
