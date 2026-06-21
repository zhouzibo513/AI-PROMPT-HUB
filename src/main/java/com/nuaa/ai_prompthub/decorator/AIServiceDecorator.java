package com.nuaa.ai_prompthub.decorator;

import com.nuaa.ai_prompthub.proxy.AIService;

import java.util.Map;

// AI 服务装饰器抽象基类（装饰器模式 —— Decorator）
// 责任：持有被装饰的 AIService 引用，将所有调用委托给它。
//       子类可覆写具体方法以增强行为（如日志、限流、重试）。
// 设计说明：装饰器模式用于 AI 服务横切关注点（日志/限流/重试），
//           Component 接口为 AIService，子类层层包裹实现动态组合。
public abstract class AIServiceDecorator implements AIService {

    protected final AIService wrapped;

    protected AIServiceDecorator(AIService wrapped) {
        this.wrapped = wrapped;
    }

    @Override
    public String generateSuggestion(String promptContent, String providerName) {
        return wrapped.generateSuggestion(promptContent, providerName);
    }

    @Override
    public String enhanceContent(String content, String providerName) {
        return wrapped.enhanceContent(content, providerName);
    }

    @Override
    public String chat(String systemPrompt, String userMessage, String providerName) {
        return wrapped.chat(systemPrompt, userMessage, providerName);
    }

    @Override
    public Map<String, Object> getCacheStats() {
        return wrapped.getCacheStats();
    }
}
