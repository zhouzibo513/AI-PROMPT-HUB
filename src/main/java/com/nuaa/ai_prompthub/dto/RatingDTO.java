package com.nuaa.ai_prompthub.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

// 评分请求 DTO
@Data
@Schema(description = "评分参数")
public class RatingDTO {

    @Schema(description = "评分分数（1-5）", example = "5")
    @NotNull(message = "评分不能为空")
    @Min(value = 1, message = "评分最低为1分")
    @Max(value = 5, message = "评分最高为5分")
    private Integer score;
}
