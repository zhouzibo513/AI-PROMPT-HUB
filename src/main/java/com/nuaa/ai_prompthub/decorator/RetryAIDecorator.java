package com.nuaa.ai_prompthub.decorator;

import com.nuaa.ai_prompthub.proxy.AIService;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;

// 重试装饰器（装饰器模式 —— ConcreteDecorator）
// 责任：当 AI 调用抛出异常时，自动重试指定次数，提高调用成功率。
//       仅对瞬时故障（网络超时、服务抖动）有效，业务异常不重试。
@Slf4j
public class RetryAIDecorator extends AIServiceDecorator {

    // 最大重试次数（不含首次调用）
    private final int maxRetries;

    // 重试间隔（毫秒）
    private final long retryDelayMs;

    public RetryAIDecorator(AIService wrapped, int maxRetries, long retryDelayMs) {
        super(wrapped);
        this.maxRetries = maxRetries;
        this.retryDelayMs = retryDelayMs;
    }

    // 默认重试 2 次，间隔 500ms
    public RetryAIDecorator(AIService wrapped) {
        this(wrapped, 2, 500);
    }

    @Override
    public String generateSuggestion(String promptContent, String providerName) {
        return executeWithRetry("generateSuggestion",
                () -> super.generateSuggestion(promptContent, providerName));
    }

    @Override
    public String enhanceContent(String content, String providerName) {
        return executeWithRetry("enhanceContent",
                () -> super.enhanceContent(content, providerName));
    }

    @Override
    public String chat(String systemPrompt, String userMessage, String providerName) {
        return executeWithRetry("chat",
                () -> super.chat(systemPrompt, userMessage, providerName));
    }

    @Override
    public Map<String, Object> getCacheStats() {
        Map<String, Object> stats = super.getCacheStats();
        stats.put("retryMaxAttempts", maxRetries);
        stats.put("retryDelayMs", retryDelayMs);
        return stats;
    }

    // ========== 重试核心逻辑 ==========

    // 带重试的执行模板：首次调用 + 最多 maxRetries 次重试
    private String executeWithRetry(String operationName, AICallable callable) {
        Exception lastException = null;

        for (int attempt = 0; attempt <= maxRetries; attempt++) {
            try {
                if (attempt > 0) {
                    log.info("[重试装饰器] {} 第{}次重试", operationName, attempt);
                }
                return callable.call();
            } catch (Exception e) {
                lastException = e;
                log.warn("[重试装饰器] {} 第{}次调用失败: {}",
                        operationName, attempt + 1, e.getMessage());

                if (attempt < maxRetries) {
                    try {
                        Thread.sleep(retryDelayMs);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        throw new RuntimeException("重试被中断", ie);
                    }
                }
            }
        }

        log.error("[重试装饰器] {} 已重试{}次仍然失败", operationName, maxRetries);
        throw new RuntimeException("AI 服务调用失败（已重试 " + maxRetries + " 次）", lastException);
    }

    // AI 调用的函数式接口（允许抛出异常）
    @FunctionalInterface
    private interface AICallable {
        String call() throws Exception;
    }
}
