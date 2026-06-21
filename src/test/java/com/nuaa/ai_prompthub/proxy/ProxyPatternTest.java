package com.nuaa.ai_prompthub.proxy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

// 代理模式测试
// 验证：真实服务功能正确、缓存代理透明委托、缓存命中与未命中行为
class ProxyPatternTest {

    private RealAIService realService;
    private CachingAIServiceProxy proxy;

    private static final String SHORT_CONTENT = "Hello world";
    private static final String LONG_CONTENT = "This is a comprehensive Spring Boot unit testing guide with JUnit 5 and Mockito for testing controllers.";
    private static final String STRUCTURED_CONTENT = "# Title\n\n- item1\n- item2\n\n```java\ncode here\n```";

    @BeforeEach
    void setUp() {
        realService = new RealAIService();
        proxy = new CachingAIServiceProxy(realService);
    }

    // ===== RealAIService 基础测试 =====

    @Test
    void testRealService_GenerateSuggestion_Short() {
        String result = realService.generateSuggestion(SHORT_CONTENT, null);
        assertNotNull(result);
        assertTrue(result.contains("较短") || result.contains("补充"));
    }

    @Test
    void testRealService_GenerateSuggestion_Long() {
        String result = realService.generateSuggestion(LONG_CONTENT, null);
        assertNotNull(result);
        assertTrue(result.contains("Markdown") || result.contains("角色") || result.contains("格式"));
    }

    @Test
    void testRealService_EnhanceContent() {
        String result = realService.enhanceContent("test content", null);
        assertNotNull(result);
        assertTrue(result.contains("优化后的 Prompt"));
        assertTrue(result.contains("test content"));
    }

    @Test
    void testRealService_EnhanceContent_ShortContent() {
        String result = realService.enhanceContent("short", null);
        assertTrue(result.contains("补充更多"));
    }

    // ===== CachingAIServiceProxy 缓存行为测试 =====

    @Test
    void testProxy_FirstCall_CacheMiss() {
        String result1 = proxy.generateSuggestion(SHORT_CONTENT, null);
        assertNotNull(result1);

        Map<String, Object> stats = proxy.getCacheStats();
        assertEquals(1, stats.get("totalRequests"));
        assertEquals(0, stats.get("cacheHits"));
        assertEquals(1, stats.get("cacheMisses"));
    }

    @Test
    void testProxy_SecondCallSameContent_CacheHit() {
        String result1 = proxy.generateSuggestion(SHORT_CONTENT, null);
        String result2 = proxy.generateSuggestion(SHORT_CONTENT, null);

        assertEquals(result1, result2);

        Map<String, Object> stats = proxy.getCacheStats();
        assertEquals(2, stats.get("totalRequests"));
        assertEquals(1, stats.get("cacheHits"));
    }

    @Test
    void testProxy_DifferentContent_CacheMiss() {
        proxy.generateSuggestion(SHORT_CONTENT, null);
        proxy.generateSuggestion(LONG_CONTENT, null);

        Map<String, Object> stats = proxy.getCacheStats();
        assertEquals(2, stats.get("totalRequests"));
        assertEquals(0, stats.get("cacheHits"));
    }

    @Test
    void testProxy_EnhanceContent_CacheHit() {
        String result1 = proxy.enhanceContent("test", null);
        String result2 = proxy.enhanceContent("test", null);

        assertEquals(result1, result2);

        Map<String, Object> stats = proxy.getCacheStats();
        assertEquals(2, stats.get("totalRequests"));
        assertEquals(1, stats.get("cacheHits"));
    }

    @Test
    void testProxy_MultipleCallsHighHitRate() {
        String content = "repeated content for cache testing";

        for (int i = 0; i < 10; i++) {
            proxy.generateSuggestion(content, null);
        }

        Map<String, Object> stats = proxy.getCacheStats();
        assertEquals(10, stats.get("totalRequests"));
        assertEquals(9, stats.get("cacheHits"));
        assertEquals("90.0%", stats.get("cacheHitRate"));
    }

    // ===== 缓存管理测试 =====

    @Test
    void testProxy_ClearCache() {
        proxy.generateSuggestion(SHORT_CONTENT, null);
        proxy.generateSuggestion(SHORT_CONTENT, null); // cache hit
        proxy.enhanceContent(SHORT_CONTENT, null);

        Map<String, Object> statsBefore = proxy.getCacheStats();
        assertEquals(1, statsBefore.get("suggestionCacheSize"));
        assertEquals(1, statsBefore.get("enhanceCacheSize"));
        assertEquals(1, statsBefore.get("cacheHits"));

        proxy.clearCache();

        // After clear, same content should be a cache miss
        proxy.generateSuggestion(SHORT_CONTENT, null);
        Map<String, Object> statsAfter = proxy.getCacheStats();
        assertEquals(4, statsAfter.get("totalRequests"));
        assertEquals(1, statsAfter.get("cacheHits")); // only the second call was a hit
        assertEquals(1, statsAfter.get("suggestionCacheSize")); // re-added after clear
    }

    // ===== 缓存统计信息测试 =====

    @Test
    void testProxy_CacheStats_Empty() {
        Map<String, Object> stats = proxy.getCacheStats();

        assertEquals("CachingAIServiceProxy", stats.get("type"));
        assertEquals(0, stats.get("totalRequests"));
        assertEquals(0, stats.get("cacheHits"));
        assertEquals(0, stats.get("cacheMisses"));
        assertEquals("0%", stats.get("cacheHitRate"));
        assertEquals(0, stats.get("suggestionCacheSize"));
        assertEquals(0, stats.get("enhanceCacheSize"));
        assertEquals(true, stats.get("cacheEnabled"));
    }

    @Test
    void testProxy_CacheStats_AfterCalls() {
        proxy.generateSuggestion("content1", null);
        proxy.generateSuggestion("content2", null);
        proxy.generateSuggestion("content1", null); // cache hit
        proxy.enhanceContent("content3", null);

        Map<String, Object> stats = proxy.getCacheStats();
        assertEquals(4, stats.get("totalRequests"));
        assertEquals(1, stats.get("cacheHits"));
        assertEquals(3, stats.get("cacheMisses"));
        assertEquals("25.0%", stats.get("cacheHitRate"));
        assertEquals(2, stats.get("suggestionCacheSize"));
        assertEquals(1, stats.get("enhanceCacheSize"));
    }

    // ===== 代理模式核心原则验证 =====

    @Test
    void testProxy_Transparency() {
        // 代理和真实服务返回相同的结果
        String realResult = realService.generateSuggestion(STRUCTURED_CONTENT, null);
        String proxyResult = proxy.generateSuggestion(STRUCTURED_CONTENT, null);

        assertEquals(realResult, proxyResult);
    }

    @Test
    void testProxy_InterfaceConsistency() {
        // 代理和真实服务实现相同接口
        AIService service1 = realService;
        AIService service2 = proxy;

        assertNotNull(service1.generateSuggestion("test", null));
        assertNotNull(service2.generateSuggestion("test", null));
    }
}
