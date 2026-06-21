package com.nuaa.ai_prompthub.dto;

import jakarta.validation.constraints.NotBlank;

// AI 自由对话请求
public class ChatRequest {

    // 用户消息（必填）
    @NotBlank(message = "消息内容不能为空")
    private String message;

    // 系统提示词（可选，用于设定 AI 角色和行为）
    private String systemPrompt;

    // 服务商名称（可选，如 DeepSeek、Mimo；不填则使用当前激活的服务商）
    private String provider;

    public ChatRequest() {}

    public ChatRequest(String message, String systemPrompt, String provider) {
        this.message = message;
        this.systemPrompt = systemPrompt;
        this.provider = provider;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getSystemPrompt() {
        return systemPrompt;
    }

    public void setSystemPrompt(String systemPrompt) {
        this.systemPrompt = systemPrompt;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }
}
