package com.nuaa.ai_prompthub.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

// 管理员广播通知请求体
@Data
@Schema(description = "管理员广播通知请求")
public class BroadcastNotificationRequest {

    @NotBlank(message = "通知标题不能为空")
    @Size(max = 200, message = "标题不能超过200个字符")
    @Schema(description = "通知标题", example = "系统维护通知")
    private String title;

    @NotBlank(message = "通知内容不能为空")
    @Size(max = 1000, message = "内容不能超过1000个字符")
    @Schema(description = "通知内容", example = "系统将于今晚22:00进行维护，预计持续1小时。")
    private String content;
}
