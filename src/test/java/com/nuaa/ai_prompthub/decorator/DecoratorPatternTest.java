package com.nuaa.ai_prompthub.decorator;

import com.nuaa.ai_prompthub.exception.BusinessException;
import com.nuaa.ai_prompthub.proxy.AIService;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

// AI 服务装饰器模式测试（Decorator Pattern —— AI Service）
// 测试对象：LoggingAIDecorator / RateLimitAIDecorator / RetryAIDecorator
// 装饰链：Retry → RateLimit → Logging → MockService
class DecoratorPatternTest {

    // ===== 模拟 AI 服务（测试用内部类） =====

    private static class MockAIService implements AIService {
        int callCount = 0;
        int failCount = 0;
        boolean shouldFail = false;

        @Override
        public String generateSuggestion(String promptContent, String providerName) {
            callCount++;
            if (shouldFail && callCount <= failCount) {
                throw new RuntimeException("模拟 AI 服务故障");
            }
            return "suggestion for: " + promptContent;
        }

        @Override
        public String enhanceContent(String content, String providerName) {
            callCount++;
            if (shouldFail && callCount <= failCount) {
                throw new RuntimeException("模拟 AI 服务故障");
            }
            return "enhanced: " + content;
        }

        @Override
        public String chat(String systemPrompt, String userMessage, String providerName) {
            callCount++;
            return "reply to: " + userMessage;
        }

        @Override
        public Map<String, Object> getCacheStats() {
            return new java.util.HashMap<>();
        }
    }

    // ===== LoggingAIDecorator =====

    @Test
    void testLoggingDecorator_DelegatesCorrectly() {
        MockAIService mock = new MockAIService();
        AIService logging = new LoggingAIDecorator(mock);

        String result = logging.generateSuggestion("test content", null);
        assertEquals("suggestion for: test content", result);
        assertEquals(1, mock.callCount);

        // 日志装饰器在 stats 中标记自己
        Map<String, Object> stats = logging.getCacheStats();
        assertEquals("active", stats.get("loggingDecorator"));
    }

    @Test
    void testLoggingDecorator_EnhanceContent() {
        MockAIService mock = new MockAIService();
        AIService logging = new LoggingAIDecorator(mock);

        String result = logging.enhanceContent("my content", null);
        assertEquals("enhanced: my content", result);
        assertEquals(1, mock.callCount);
    }

    // ===== RateLimitAIDecorator =====

    @Test
    void testRateLimitDecorator_AllowsWithinLimit() {
        MockAIService mock = new MockAIService();
        AIService rateLimited = new RateLimitAIDecorator(mock, 5);

        // 5 次调用在限额内，应该全部成功
        for (int i = 0; i < 5; i++) {
            assertNotNull(rateLimited.generateSuggestion("test", null));
        }
        assertEquals(5, mock.callCount);
    }

    @Test
    void testRateLimitDecorator_BlocksOverLimit() {
        MockAIService mock = new MockAIService();
        AIService rateLimited = new RateLimitAIDecorator(mock, 3);

        // 3 次调用成功
        for (int i = 0; i < 3; i++) {
            rateLimited.generateSuggestion("test", null);
        }

        // 第 4 次应该被限流
        assertThrows(BusinessException.class,
                () -> rateLimited.generateSuggestion("test", null));
    }

    @Test
    void testRateLimitDecorator_StatsContainLimit() {
        MockAIService mock = new MockAIService();
        AIService rateLimited = new RateLimitAIDecorator(mock, 10);

        Map<String, Object> stats = rateLimited.getCacheStats();
        assertTrue(stats.containsKey("rateLimit"));
    }

    // ===== RetryAIDecorator =====

    @Test
    void testRetryDecorator_SucceedsOnFirstTry() {
        MockAIService mock = new MockAIService();
        AIService retry = new RetryAIDecorator(mock, 2, 10);

        String result = retry.generateSuggestion("test", null);
        assertEquals("suggestion for: test", result);
        assertEquals(1, mock.callCount); // 只调用了一次
    }

    @Test
    void testRetryDecorator_RetriesOnFailure() {
        MockAIService mock = new MockAIService();
        mock.shouldFail = true;
        mock.failCount = 2; // 前 2 次失败，第 3 次成功

        AIService retry = new RetryAIDecorator(mock, 3, 10);
        String result = retry.generateSuggestion("test", null);

        assertEquals("suggestion for: test", result);
        assertEquals(3, mock.callCount); // 失败 2 次 + 成功 1 次 = 3 次
    }

    @Test
    void testRetryDecorator_ThrowsAfterMaxRetries() {
        MockAIService mock = new MockAIService();
        mock.shouldFail = true;
        mock.failCount = 100; // 永远失败

        AIService retry = new RetryAIDecorator(mock, 2, 10);
        assertThrows(RuntimeException.class,
                () -> retry.generateSuggestion("test", null));
    }

    // ===== 装饰器链组合测试 =====

    @Test
    void testAIDecoratorChain() {
        // 完整 AI 装饰链：Retry → RateLimit → Logging → Mock
        MockAIService mock = new MockAIService();
        AIService service = mock;
        service = new LoggingAIDecorator(service);
        service = new RateLimitAIDecorator(service, 10);
        service = new RetryAIDecorator(service, 2, 10);

        // 通过装饰链调用，结果正确
        String result = service.generateSuggestion("hello", null);
        assertEquals("suggestion for: hello", result);

        // 各层装饰器在 stats 中标记自己
        Map<String, Object> stats = service.getCacheStats();
        assertTrue(stats.containsKey("retryMaxAttempts"));
        assertTrue(stats.containsKey("rateLimit"));
        assertTrue(stats.containsKey("loggingDecorator"));
    }

    @Test
    void testAIDecoratorChain_RetryOnFailure() {
        // 装饰链中的重试装饰器能自动重试
        MockAIService mock = new MockAIService();
        mock.shouldFail = true;
        mock.failCount = 1; // 第 1 次失败，第 2 次成功

        AIService service = new RetryAIDecorator(
                new LoggingAIDecorator(mock), 2, 10);

        String result = service.generateSuggestion("test", null);
        assertEquals("suggestion for: test", result);
        assertEquals(2, mock.callCount);
    }
}
