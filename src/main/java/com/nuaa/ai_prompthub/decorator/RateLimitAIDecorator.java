package com.nuaa.ai_prompthub.decorator;

import com.nuaa.ai_prompthub.exception.BusinessException;
import com.nuaa.ai_prompthub.proxy.AIService;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

// 限流装饰器（装饰器模式 —— ConcreteDecorator）
// 责任：基于令牌桶算法限制 AI 调用频率，超限时抛出 BusinessException，保护后端和 AI 服务。
@Slf4j
public class RateLimitAIDecorator extends AIServiceDecorator {

    // 每分钟最大调用次数（运行时可动态修改）
    private volatile int maxRequestsPerMinute;

    // 令牌桶：可用令牌数 + 上次补充时间
    private final AtomicInteger availableTokens;
    private final AtomicLong lastRefillTimestamp;

    public RateLimitAIDecorator(AIService wrapped, int maxRequestsPerMinute) {
        super(wrapped);
        this.maxRequestsPerMinute = maxRequestsPerMinute;
        this.availableTokens = new AtomicInteger(maxRequestsPerMinute);
        this.lastRefillTimestamp = new AtomicLong(System.currentTimeMillis());
    }

    // 默认限流：每分钟 30 次
    public RateLimitAIDecorator(AIService wrapped) {
        this(wrapped, 30);
    }

    @Override
    public String generateSuggestion(String promptContent, String providerName) {
        acquireToken();
        return super.generateSuggestion(promptContent, providerName);
    }

    @Override
    public String enhanceContent(String content, String providerName) {
        acquireToken();
        return super.enhanceContent(content, providerName);
    }

    @Override
    public String chat(String systemPrompt, String userMessage, String providerName) {
        acquireToken();
        return super.chat(systemPrompt, userMessage, providerName);
    }

    @Override
    public Map<String, Object> getCacheStats() {
        Map<String, Object> stats = super.getCacheStats();
        stats.put("rateLimit", maxRequestsPerMinute + "/min");
        stats.put("availableTokens", availableTokens.get());
        return stats;
    }

    // 运行时更新限流阈值（管理员通过管理后台修改，即时生效）
    public void updateMaxRequests(int newMax) {
        if (newMax <= 0) {
            throw new BusinessException("限流阈值必须大于 0");
        }
        int old = this.maxRequestsPerMinute;
        this.maxRequestsPerMinute = newMax;
        // 同步更新当前令牌桶容量（按比例调整）
        double ratio = availableTokens.get() / (double) old;
        this.availableTokens.set(Math.max(1, (int) (newMax * ratio)));
        log.info("[限流装饰器] 限流阈值已更新: {}/min → {}/min", old, newMax);
    }

    public int getMaxRequestsPerMinute() {
        return maxRequestsPerMinute;
    }

    // ========== 令牌桶核心逻辑 ==========

    // 获取令牌：先补充令牌（按时间差），再扣减
    private void acquireToken() {
        refillTokens();
        int current = availableTokens.decrementAndGet();
        if (current < 0) {
            availableTokens.incrementAndGet(); // 回退扣减
            log.warn("[限流装饰器] 调用被限流: 已用完 {}/min 的配额", maxRequestsPerMinute);
            throw new BusinessException("AI 服务调用过于频繁，请稍后再试（限流: " + maxRequestsPerMinute + "次/分钟）");
        }
    }

    // 按时间差补充令牌（令牌桶算法核心）
    private void refillTokens() {
        long now = System.currentTimeMillis();
        long elapsed = now - lastRefillTimestamp.get();
        if (elapsed >= 60_000) {
            // 超过一分钟，完全补充
            availableTokens.set(maxRequestsPerMinute);
            lastRefillTimestamp.set(now);
        } else if (elapsed > 0) {
            // 按比例补充
            int tokensToAdd = (int) (maxRequestsPerMinute * elapsed / 60_000);
            if (tokensToAdd > 0) {
                int newVal = Math.min(maxRequestsPerMinute, availableTokens.addAndGet(tokensToAdd));
                availableTokens.set(newVal);
                lastRefillTimestamp.set(now);
            }
        }
    }
}
