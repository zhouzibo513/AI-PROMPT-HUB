package com.nuaa.ai_prompthub.decorator;

import com.nuaa.ai_prompthub.proxy.AIService;
import com.nuaa.ai_prompthub.proxy.CachingAIServiceProxy;
import com.nuaa.ai_prompthub.service.SystemConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

// AI 服务装饰链配置（装饰器模式 —— 装饰链组装）
// 责任：将多个装饰器按顺序叠加到 AI 服务上，构建完整的调用链。
// 调用链：RetryDecorator → RateLimitDecorator → LoggingDecorator → CachingProxy → RealAIService
// 请求流向：外层 → 内层（重试 → 限流 → 日志 → 缓存 → 真实调用）
@Configuration
@Slf4j
public class AIServiceDecoratorConfig {

    // 限流装饰器单独暴露为 Bean，供 AIConfigService 注入实现运行时动态更新限流阈值
    @Bean
    public RateLimitAIDecorator rateLimitAIDecorator(
            CachingAIServiceProxy cachingProxy,
            @Autowired(required = false) SystemConfigService configService) {

        // 限流包裹日志装饰器，日志装饰器包裹缓存代理
        AIService loggingLayer = new LoggingAIDecorator(cachingProxy);

        int rateLimit = 30;
        if (configService != null) {
            try {
                rateLimit = Integer.parseInt(
                        configService.getConfigValue("ai.rate-limit.max-per-minute", "30"));
            } catch (NumberFormatException e) {
                log.warn("限流配置格式错误，使用默认值 30/min");
            }
        }
        log.info("限流装饰器初始化: {}/min", rateLimit);
        return new RateLimitAIDecorator(loggingLayer, rateLimit);
    }

    @Bean
    @Primary
    public AIService decoratedAIService(RateLimitAIDecorator rateLimitDecorator) {
        log.info("构建 AI 服务装饰链: Retry → RateLimit → Logging → CachingProxy → Real");

        // RateLimit 已包含 Logging + CachingProxy，这里直接包裹重试层
        AIService service = new RetryAIDecorator(rateLimitDecorator, 2, 500);

        log.info("AI 服务装饰链构建完成: 4 层装饰器叠加");
        return service;
    }
}
