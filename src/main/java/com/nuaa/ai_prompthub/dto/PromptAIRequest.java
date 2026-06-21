package com.nuaa.ai_prompthub.dto;

import jakarta.validation.constraints.NotBlank;

// Prompt AI 增强请求（suggest / enhance 共用）
public class PromptAIRequest {

    // Prompt 内容（必填）
    @NotBlank(message = "内容不能为空")
    private String content;

    // 服务商名称（可选，如 DeepSeek、Mimo；不填则使用当前激活的服务商）
    private String provider;

    public PromptAIRequest() {}

    public PromptAIRequest(String content, String provider) {
        this.content = content;
        this.provider = provider;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }
}
