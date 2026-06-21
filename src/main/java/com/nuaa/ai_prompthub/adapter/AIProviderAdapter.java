package com.nuaa.ai_prompthub.adapter;

import java.util.Map;

// AI 服务商适配器接口（适配器模式 —— Target）
// 责任：定义统一的 AI 模型调用接口，屏蔽不同 AI 服务商（DeepSeek、OpenAI、Qwen 等）的 API 差异。
// 设计说明：各 AI 服务商的 API 格式、认证方式、请求/响应结构各不相同，
//          适配器负责将这些差异封装在具体实现中，使上层调用方（RealAIService）
//          无需关心底层是哪家服务商。
public interface AIProviderAdapter {

    // 调用 AI 模型，传入系统提示和用户消息，返回 AI 回复内容
    String call(String systemPrompt, String userMessage);

    // 获取服务商名称（如 "DeepSeek"、"OpenAI"）
    String getProviderName();

    // 获取当前使用的模型名称（如 "deepseek-chat"、"gpt-4o"）
    String getModel();

    // 是否已正确配置（API Key 有效）
    boolean isConfigured();

    // 获取适配器统计信息
    Map<String, Object> getStats();

    // 运行时更新配置参数（管理员通过管理后台修改，即时生效）
    // configKey 为不含 ai. 前缀的相对键，如 "api-url"、"model"
    default void updateConfig(String configKey, String configValue) {
        // 默认不处理，由各适配器按需实现
    }
}
