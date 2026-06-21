package com.nuaa.ai_prompthub.proxy;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

// AI 服务缓存代理（代理模式 —— Proxy）
// 责任：代理真实 AI 服务，使用 Redis 提供缓存以减少重复调用开销。
//       Redis 不可用时自动降级为内存缓存。
// 缓存策略：以 "content::provider" 作为缓存 key，不同服务商的结果独立缓存。
//          自由对话（chat）不缓存，因为每次对话上下文不同。
@Slf4j
@Component
public class CachingAIServiceProxy implements AIService {

    private static final String SUGGEST_PREFIX = "ai:cache:suggest:";
    private static final String ENHANCE_PREFIX = "ai:cache:enhance:";
    private static final long CACHE_TTL_DAYS = 1;

    private final RealAIService realService;
    private final StringRedisTemplate redisTemplate;

    // Redis 不可用时的内存降级缓存
    private final ConcurrentHashMap<String, String> memorySuggestionCache;
    private final ConcurrentHashMap<String, String> memoryEnhanceCache;
    private final boolean redisAvailable;

    // 运行时统计
    private final AtomicInteger totalRequests = new AtomicInteger(0);
    private final AtomicInteger cacheHits = new AtomicInteger(0);
    private final AtomicInteger suggestionCacheSize = new AtomicInteger(0);
    private final AtomicInteger enhanceCacheSize = new AtomicInteger(0);

    // Spring 注入（使用 Spring Boot 自动配置的 StringRedisTemplate）
    @Autowired
    public CachingAIServiceProxy(RealAIService realService,
                                  ObjectProvider<StringRedisTemplate> redisTemplateProvider) {
        this.realService = realService;
        StringRedisTemplate template = redisTemplateProvider.getIfAvailable();
        this.redisTemplate = template;
        this.redisAvailable = template != null;
        this.memorySuggestionCache = redisAvailable ? null : new ConcurrentHashMap<>();
        this.memoryEnhanceCache = redisAvailable ? null : new ConcurrentHashMap<>();
        if (redisAvailable) {
            syncCacheSize();
        } else {
            log.info("缓存代理: Redis 不可用，降级为内存缓存");
        }
    }

    // 测试用构造（无 Redis，降级为内存缓存）
    public CachingAIServiceProxy(RealAIService realService) {
        this.realService = realService;
        this.redisTemplate = null;
        this.redisAvailable = false;
        this.memorySuggestionCache = new ConcurrentHashMap<>();
        this.memoryEnhanceCache = new ConcurrentHashMap<>();
    }

    @Override
    public String generateSuggestion(String promptContent, String providerName) {
        totalRequests.incrementAndGet();
        String suffix = buildSuffix(promptContent, providerName);

        String redisKey = SUGGEST_PREFIX + suffix;
        String cached = redisAvailable
                ? redisTemplate.opsForValue().get(redisKey)
                : memorySuggestionCache.get(suffix);
        if (cached != null) {
            cacheHits.incrementAndGet();
            if (redisAvailable) {
                redisTemplate.expire(redisKey, CACHE_TTL_DAYS, TimeUnit.DAYS);
            }
            log.info("缓存代理 [命中]: generateSuggestion, provider={}", providerName);
            return cached;
        }

        log.info("缓存代理 [未命中]: generateSuggestion, provider={}, 委托给真实服务", providerName);
        String result = realService.generateSuggestion(promptContent, providerName);

        if (redisAvailable) {
            redisTemplate.opsForValue().set(redisKey, result, CACHE_TTL_DAYS, TimeUnit.DAYS);
        } else {
            memorySuggestionCache.put(suffix, result);
        }
        suggestionCacheSize.incrementAndGet();
        return result;
    }

    @Override
    public String chat(String systemPrompt, String userMessage, String providerName) {
        totalRequests.incrementAndGet();
        log.info("缓存代理 [跳过缓存]: chat, provider={}", providerName);
        return realService.chat(systemPrompt, userMessage, providerName);
    }

    @Override
    public String enhanceContent(String content, String providerName) {
        totalRequests.incrementAndGet();
        String suffix = buildSuffix(content, providerName);

        String redisKey = ENHANCE_PREFIX + suffix;
        String cached = redisAvailable
                ? redisTemplate.opsForValue().get(redisKey)
                : memoryEnhanceCache.get(suffix);
        if (cached != null) {
            cacheHits.incrementAndGet();
            if (redisAvailable) {
                redisTemplate.expire(redisKey, CACHE_TTL_DAYS, TimeUnit.DAYS);
            }
            log.info("缓存代理 [命中]: enhanceContent, provider={}", providerName);
            return cached;
        }

        log.info("缓存代理 [未命中]: enhanceContent, provider={}, 委托给真实服务", providerName);
        String result = realService.enhanceContent(content, providerName);

        if (redisAvailable) {
            redisTemplate.opsForValue().set(redisKey, result, CACHE_TTL_DAYS, TimeUnit.DAYS);
        } else {
            memoryEnhanceCache.put(suffix, result);
        }
        enhanceCacheSize.incrementAndGet();
        return result;
    }

    @Override
    public Map<String, Object> getCacheStats() {
        int total = totalRequests.get();
        int hits = cacheHits.get();

        Map<String, Object> stats = new HashMap<>();
        stats.put("type", "CachingAIServiceProxy");
        stats.put("backend", redisAvailable ? "Redis" : "Memory");
        stats.put("totalRequests", total);
        stats.put("cacheHits", hits);
        stats.put("cacheMisses", total - hits);
        stats.put("cacheHitRate", total > 0 ? String.format("%.1f%%", hits * 100.0 / total) : "0%");
        stats.put("suggestionCacheSize", suggestionCacheSize.get());
        stats.put("enhanceCacheSize", enhanceCacheSize.get());
        stats.put("cacheEnabled", true);
        stats.put("ttl", redisAvailable ? CACHE_TTL_DAYS + "天（看门狗：命中自动续期）" : "无（内存缓存）");
        return stats;
    }

    public void clearCache() {
        if (redisAvailable) {
            deleteByPrefix(SUGGEST_PREFIX);
            deleteByPrefix(ENHANCE_PREFIX);
        } else {
            memorySuggestionCache.clear();
            memoryEnhanceCache.clear();
        }
        suggestionCacheSize.set(0);
        enhanceCacheSize.set(0);
        log.info("缓存代理: {} 缓存已清除", redisAvailable ? "Redis" : "内存");
    }

    // ======================== Redis 内部方法 ========================

    private void syncCacheSize() {
        try {
            Set<String> suggestKeys = redisTemplate.keys(SUGGEST_PREFIX + "*");
            suggestionCacheSize.set(suggestKeys != null ? suggestKeys.size() : 0);
            Set<String> enhanceKeys = redisTemplate.keys(ENHANCE_PREFIX + "*");
            enhanceCacheSize.set(enhanceKeys != null ? enhanceKeys.size() : 0);
            log.info("缓存代理: Redis 缓存计数已同步, suggest={}, enhance={}",
                    suggestionCacheSize.get(), enhanceCacheSize.get());
        } catch (Exception e) {
            log.warn("缓存代理: 无法从 Redis 同步缓存计数, 从 0 开始", e);
        }
    }

    private void deleteByPrefix(String prefix) {
        try {
            Set<String> keys = redisTemplate.keys(prefix + "*");
            if (keys != null && !keys.isEmpty()) {
                redisTemplate.delete(keys);
            }
        } catch (Exception e) {
            log.error("缓存代理: Redis 删除失败", e);
        }
    }

    private String buildSuffix(String content, String providerName) {
        String provider = (providerName != null && !providerName.isBlank())
                ? providerName.toLowerCase()
                : "_default_";
        return content + "::" + provider;
    }
}
