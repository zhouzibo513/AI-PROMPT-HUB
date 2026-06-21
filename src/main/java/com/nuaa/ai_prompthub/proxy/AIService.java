package com.nuaa.ai_prompthub.proxy;

import java.util.Map;

// AI 服务接口（代理模式 —— Subject）
// 责任：定义 AI 增强服务的通用接口，真实对象和代理对象均实现此接口。
public interface AIService {

    // 为 Prompt 生成优化建议
    // @param promptContent Prompt 内容
    // @param providerName 服务商名称（可选，null 则使用当前激活的服务商）
    String generateSuggestion(String promptContent, String providerName);

    // 增强 Prompt 内容（润色、扩写）
    // @param content 原始内容
    // @param providerName 服务商名称（可选，null 则使用当前激活的服务商）
    String enhanceContent(String content, String providerName);

    // 自由对话（聊天），用户可自定义 system prompt
    // @param systemPrompt 系统提示词
    // @param userMessage 用户消息
    // @param providerName 服务商名称（可选，null 则使用当前激活的服务商）
    String chat(String systemPrompt, String userMessage, String providerName);

    // 获取缓存统计信息
    Map<String, Object> getCacheStats();
}
