package com.nuaa.ai_prompthub.decorator;

import com.nuaa.ai_prompthub.proxy.AIService;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

// 日志计时装饰器（装饰器模式 —— ConcreteDecorator）
// 责任：在每次 AI 调用前后记录输入参数、输出长度和执行耗时，不修改调用逻辑。
@Slf4j
public class LoggingAIDecorator extends AIServiceDecorator {

    public LoggingAIDecorator(AIService wrapped) {
        super(wrapped);
    }

    @Override
    public String generateSuggestion(String promptContent, String providerName) {
        long start = System.currentTimeMillis();
        log.info("[日志装饰器] generateSuggestion 调用: 内容长度={}, provider={}",
                promptContent != null ? promptContent.length() : 0, providerName);
        String result = super.generateSuggestion(promptContent, providerName);
        long elapsed = System.currentTimeMillis() - start;
        log.info("[日志装饰器] generateSuggestion 完成: 结果长度={}, 耗时={}ms",
                result != null ? result.length() : 0, elapsed);
        return result;
    }

    @Override
    public String enhanceContent(String content, String providerName) {
        long start = System.currentTimeMillis();
        log.info("[日志装饰器] enhanceContent 调用: 内容长度={}, provider={}",
                content != null ? content.length() : 0, providerName);
        String result = super.enhanceContent(content, providerName);
        long elapsed = System.currentTimeMillis() - start;
        log.info("[日志装饰器] enhanceContent 完成: 结果长度={}, 耗时={}ms",
                result != null ? result.length() : 0, elapsed);
        return result;
    }

    @Override
    public String chat(String systemPrompt, String userMessage, String providerName) {
        long start = System.currentTimeMillis();
        log.info("[日志装饰器] chat 调用: 消息长度={}, provider={}",
                userMessage != null ? userMessage.length() : 0, providerName);
        String result = super.chat(systemPrompt, userMessage, providerName);
        long elapsed = System.currentTimeMillis() - start;
        log.info("[日志装饰器] chat 完成: 结果长度={}, 耗时={}ms",
                result != null ? result.length() : 0, elapsed);
        return result;
    }

    @Override
    public Map<String, Object> getCacheStats() {
        Map<String, Object> stats = super.getCacheStats();
        stats.put("loggingDecorator", "active");
        return stats;
    }
}
