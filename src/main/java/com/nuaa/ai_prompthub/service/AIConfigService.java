package com.nuaa.ai_prompthub.service;

import com.nuaa.ai_prompthub.adapter.AIProviderAdapter;
import com.nuaa.ai_prompthub.decorator.RateLimitAIDecorator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * AI 配置服务（桥接 SystemConfig 与 AI 适配器 / 装饰器）
 * <p>
 * 职责：
 * 1. 定义 AI 相关配置键的规范（key、默认值、说明）
 * 2. 管理员修改配置时，同步写入 DB 并推送至对应适配器实例（运行时即时生效）
 * 3. 应用启动时，从 DB 加载已有配置覆盖 application.yml 默认值
 * <p>
 * 配置键格式：ai.{provider}.{param}，如 ai.deepseek.api-key、ai.rate-limit.max-per-minute
 */
@Service
@Slf4j
public class AIConfigService {

    // ======================== 配置键常量 ========================

    /** DeepSeek 配置键 */
    public static final String DS_API_URL   = "ai.deepseek.api-url";
    public static final String DS_API_KEY   = "ai.deepseek.api-key";
    public static final String DS_MODEL     = "ai.deepseek.model";
    public static final String DS_TEMP      = "ai.deepseek.temperature";
    public static final String DS_MAX_TOKENS = "ai.deepseek.max-tokens";

    /** Mimo 配置键 */
    public static final String MIMO_API_URL   = "ai.mimo.api-url";
    public static final String MIMO_API_KEY   = "ai.mimo.api-key";
    public static final String MIMO_MODEL     = "ai.mimo.model";
    public static final String MIMO_TEMP      = "ai.mimo.temperature";
    public static final String MIMO_MAX_TOKENS = "ai.mimo.max-tokens";

    /** 限流配置键 */
    public static final String RATE_LIMIT_KEY = "ai.rate-limit.max-per-minute";

    /** AI 当前激活的服务商 */
    public static final String AI_PROVIDER = "ai.provider";

    // ======================== 配置元数据（用于前端展示） ========================

    public record ConfigMeta(String key, String defaultValue, String description, String group) {}

    private static final List<ConfigMeta> CONFIG_METAS = List.of(
            // 全局
            new ConfigMeta(AI_PROVIDER, "deepseek", "当前 AI 服务商（deepseek / mimo）", "全局"),
            // DeepSeek
            new ConfigMeta(DS_API_URL,  "https://api.deepseek.com/v1/chat/completions", "DeepSeek API 地址",  "DeepSeek"),
            new ConfigMeta(DS_API_KEY,  "",                                              "DeepSeek API Key",   "DeepSeek"),
            new ConfigMeta(DS_MODEL,    "deepseek-chat",                                 "DeepSeek 模型名称",   "DeepSeek"),
            new ConfigMeta(DS_TEMP,     "0.7",                                           "生成温度（0~2，越低越确定）", "DeepSeek"),
            new ConfigMeta(DS_MAX_TOKENS, "1000",                                        "最大生成 token 数",   "DeepSeek"),
            // Mimo
            new ConfigMeta(MIMO_API_URL, "https://api.xiaomimimo.com/v1/chat/completions", "Mimo API 地址", "Mimo"),
            new ConfigMeta(MIMO_API_KEY, "",                                                "Mimo API Key",  "Mimo"),
            new ConfigMeta(MIMO_MODEL,   "mimo-v2.5-pro",                                   "Mimo 模型名称", "Mimo"),
            new ConfigMeta(MIMO_TEMP,    "0.7",                                             "生成温度（0~2）", "Mimo"),
            new ConfigMeta(MIMO_MAX_TOKENS, "4096",                                         "最大生成 token 数", "Mimo"),
            // 限流
            new ConfigMeta(RATE_LIMIT_KEY, "30", "AI 调用频率上限（次/分钟）", "限流")
    );

    // ======================== 依赖注入 ========================

    private final SystemConfigService systemConfigService;
    private final List<AIProviderAdapter> adapters;
    private final RateLimitAIDecorator rateLimitDecorator;

    public AIConfigService(SystemConfigService systemConfigService,
                           List<AIProviderAdapter> adapters,
                           RateLimitAIDecorator rateLimitDecorator) {
        this.systemConfigService = systemConfigService;
        this.adapters = adapters;
        this.rateLimitDecorator = rateLimitDecorator;

        // 启动时同步 DB 中已有的 AI 配置到适配器
        syncFromDB();
    }

    // ======================== 对外接口 ========================

    /**
     * 获取所有 AI 配置元数据（含当前生效值）
     */
    public List<Map<String, String>> listAllConfigs() {
        List<Map<String, String>> result = new ArrayList<>();
        for (ConfigMeta meta : CONFIG_METAS) {
            Map<String, String> item = new LinkedHashMap<>();
            item.put("key", meta.key());
            item.put("group", meta.group());
            item.put("description", meta.description());
            item.put("defaultValue", meta.defaultValue());
            // 当前值：DB 有则用 DB，否则为默认值
            String current = systemConfigService.getConfigValue(meta.key(), meta.defaultValue());
            // api-key 脱敏
            if (meta.key().endsWith("api-key") && !current.isBlank()) {
                current = current.substring(0, Math.min(6, current.length())) + "******";
            }
            item.put("currentValue", current);
            result.add(item);
        }
        return result;
    }

    /**
     * 保存 AI 配置（写入 DB + 推送至适配器，即时生效）
     *
     * @param configKey   配置键，如 ai.deepseek.api-key
     * @param configValue 配置值
     * @return 更新后的配置信息
     */
    public Map<String, String> saveConfig(String configKey, String configValue) {
        // 从元数据中查找描述
        String description = CONFIG_METAS.stream()
                .filter(m -> m.key().equals(configKey))
                .map(ConfigMeta::description)
                .findFirst()
                .orElse("AI 配置项");

        // 1. 写入 DB（SystemConfigService 同步更新缓存）
        systemConfigService.saveOrUpdate(configKey, configValue, description);

        // 2. 推送至对应适配器 / 装饰器
        pushToComponent(configKey, configValue);

        log.info("AI 配置已保存: {}={}", configKey,
                configKey.endsWith("api-key") ? "***" : configValue);

        Map<String, String> result = new LinkedHashMap<>();
        result.put("key", configKey);
        result.put("value", configKey.endsWith("api-key") ? "***" : configValue);
        result.put("message", "配置已保存并即时生效");
        return result;
    }

    /**
     * 批量保存 AI 配置
     */
    public List<Map<String, String>> batchSaveConfigs(Map<String, String> configs) {
        List<Map<String, String>> results = new ArrayList<>();
        configs.forEach((key, value) -> results.add(saveConfig(key, value)));
        return results;
    }

    /**
     * 重置为默认值（删除 DB 记录，恢复 application.yml 默认值）
     */
    public Map<String, String> resetConfig(String configKey) {
        String defaultVal = CONFIG_METAS.stream()
                .filter(m -> m.key().equals(configKey))
                .map(ConfigMeta::defaultValue)
                .findFirst()
                .orElse("");

        // 查找 DB 中的记录并删除
        systemConfigService.listAll().stream()
                .filter(c -> c.getConfigKey().equals(configKey))
                .findFirst()
                .ifPresent(c -> systemConfigService.delete(c.getId()));

        // 推送默认值到适配器
        pushToComponent(configKey, defaultVal);

        Map<String, String> result = new LinkedHashMap<>();
        result.put("key", configKey);
        result.put("value", defaultVal);
        result.put("message", "已恢复默认值");
        return result;
    }

    // ======================== 内部方法 ========================

    /**
     * 将配置推送到对应的适配器或装饰器
     */
    private void pushToComponent(String configKey, String configValue) {
        // 限流配置 → RateLimitAIDecorator
        if (RATE_LIMIT_KEY.equals(configKey)) {
            if (rateLimitDecorator != null) {
                try {
                    int newLimit = Integer.parseInt(configValue);
                    rateLimitDecorator.updateMaxRequests(newLimit);
                    log.info("限流配置已推送至 RateLimitAIDecorator: {}/min", newLimit);
                } catch (NumberFormatException e) {
                    log.warn("限流配置值格式错误: {}", configValue);
                }
            }
            return;
        }

        // AI 服务商配置 → 对应适配器
        // 解析 ai.{provider}.{param}
        if (!configKey.startsWith("ai.") || configKey.equals(AI_PROVIDER)) {
            return;
        }

        String remaining = configKey.substring(3); // 去掉 "ai."
        int dotIdx = remaining.indexOf('.');
        if (dotIdx < 0) return;

        String provider = remaining.substring(0, dotIdx);   // deepseek 或 mimo
        String param = remaining.substring(dotIdx + 1);      // api-key, model 等

        adapters.stream()
                .filter(a -> a.getProviderName().equalsIgnoreCase(provider))
                .findFirst()
                .ifPresentOrElse(
                        a -> a.updateConfig(param, configValue),
                        () -> log.warn("未找到服务商适配器: {}", provider)
                );
    }

    /**
     * 启动时从 DB 同步已有的 AI 配置到适配器
     */
    private void syncFromDB() {
        try {
            systemConfigService.listAll().stream()
                    .filter(c -> c.getConfigKey().startsWith("ai."))
                    .forEach(c -> pushToComponent(c.getConfigKey(), c.getConfigValue()));
            log.info("AI 配置已从 DB 同步至适配器");
        } catch (Exception e) {
            log.warn("AI 配置 DB 同步失败（可能表未初始化），使用 application.yml 默认值: {}", e.getMessage());
        }
    }
}
