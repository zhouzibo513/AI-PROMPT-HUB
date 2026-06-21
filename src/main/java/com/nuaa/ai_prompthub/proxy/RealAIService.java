package com.nuaa.ai_prompthub.proxy;

import com.nuaa.ai_prompthub.adapter.AIProviderAdapter;
import com.nuaa.ai_prompthub.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.*;

// 真实 AI 服务实现（代理模式 —— RealSubject + 适配器模式 —— Client）
// 责任：执行实际的 AI 增强逻辑，通过 AIProviderAdapter 适配器对接不同 AI 服务商。
// 架构：不再写死 DeepSeek，而是通过 ai.provider 配置项动态选择服务商适配器。
//      新增服务商只需实现 AIProviderAdapter 接口并添加配置即可，无需修改本类。
// 降级策略：当前激活的适配器未配置 API Key 时，自动降级为本地模拟响应。
// 运行时切换：通过 switchProvider() 方法可在不重启服务的情况下切换 AI 服务商。
@Slf4j
@Component
public class RealAIService implements AIService {

    // Prompt 优化建议的系统提示词（业务逻辑，与服务商无关）
    private static final String SUGGEST_SYSTEM_PROMPT = "你是一个专业的 Prompt 工程师，擅长分析和优化 Prompt。" +
            "请针对用户提供的 Prompt 内容，给出具体的优化建议，包括内容完整性、结构清晰度、目标明确性、格式规范性。" +
            "用中文回答，建议控制在 200 字以内。";

    // Prompt 内容增强的系统提示词（业务逻辑，与服务商无关）
    private static final String ENHANCE_SYSTEM_PROMPT = "你是一个专业的 Prompt 工程师，擅长优化和增强 Prompt 内容。" +
            "请在保持原意不变的前提下，对用户提供的内容进行润色和结构化增强，使其更容易被 AI 理解和响应，请仅回答增强后的内容，不要包含你的解释等内容，你的回答应该可以直接被用户使用。不要包含标题。" +
            "使用 Markdown 格式输出。用中文回答。";

    // 当前激活的服务商名称，默认 deepseek
    @Value("${ai.provider:deepseek}")
    private String activeProvider;

    // 所有可用的 AI 服务商适配器（Spring 自动注入）
    private final List<AIProviderAdapter> adapters;
    private volatile AIProviderAdapter currentAdapter;
    private int callCount = 0;

    // Spring 注入所有 AIProviderAdapter 实现
    @Autowired
    public RealAIService(List<AIProviderAdapter> adapters) {
        this.adapters = adapters;
    }

    // 默认构造（测试用，无适配器时降级为本地模拟）
    public RealAIService() {
        this.adapters = List.of();
    }

    // ======================== 运行时切换服务商 ========================

    // 切换 AI 服务商（运行时动态切换，无需重启）
    // 仅允许切换到已配置 API Key 的服务商
    // @param providerName 服务商名称（如 "DeepSeek"、"Mimo"），大小写不敏感
    // @return 切换后的服务商信息
    public Map<String, Object> switchProvider(String providerName) {
        if (providerName == null || providerName.isBlank()) {
            throw new BusinessException("服务商名称不能为空");
        }

        AIProviderAdapter target = adapters.stream()
                .filter(a -> a.getProviderName().equalsIgnoreCase(providerName.trim()))
                .findFirst()
                .orElseThrow(() -> new BusinessException(
                        "未找到服务商 '" + providerName + "'，可用服务商: " +
                        adapters.stream().map(AIProviderAdapter::getProviderName).toList()));

        // 仅允许切换到已配置 API Key 的服务商
        if (!target.isConfigured()) {
            throw new BusinessException(
                    "服务商 '" + target.getProviderName() + "' 未配置有效的 API Key，" +
                    "请在 application.yml 中配置 " + target.getProviderName().toLowerCase() + " 的 api-key");
        }

        this.currentAdapter = target;
        this.activeProvider = target.getProviderName().toLowerCase();
        log.info("AI 服务商已切换至: {} (模型: {})", target.getProviderName(), target.getModel());

        Map<String, Object> info = new LinkedHashMap<>();
        info.put("provider", target.getProviderName());
        info.put("model", target.getModel());
        info.put("apiConfigured", true);
        info.put("message", "已切换至 " + target.getProviderName());
        return info;
    }

    // 获取所有可用服务商列表（含配置状态，已配置的才能切换）
    public List<Map<String, Object>> getAvailableProviders() {
        List<Map<String, Object>> list = new ArrayList<>();
        AIProviderAdapter active = getActiveAdapter();

        for (AIProviderAdapter adapter : adapters) {
            Map<String, Object> info = new LinkedHashMap<>();
            info.put("provider", adapter.getProviderName());
            info.put("model", adapter.getModel());
            info.put("apiConfigured", adapter.isConfigured());
            info.put("switchable", adapter.isConfigured()); // 已配置的才能切换
            info.put("active", adapter == active);
            list.add(info);
        }
        return list;
    }

    // 获取当前服务商信息
    public Map<String, Object> getCurrentProvider() {
        AIProviderAdapter adapter = getActiveAdapter();

        Map<String, Object> info = new LinkedHashMap<>();
        if (adapter != null) {
            info.put("provider", adapter.getProviderName());
            info.put("model", adapter.getModel());
            info.put("apiConfigured", adapter.isConfigured());
            info.put("totalCalls", callCount);
        } else {
            info.put("provider", activeProvider);
            info.put("model", "N/A");
            info.put("apiConfigured", false);
            info.put("totalCalls", callCount);
            info.put("note", "无可用适配器，当前使用本地模拟");
        }
        info.put("availableCount", adapters.size());
        return info;
    }

    @Override
    public String generateSuggestion(String promptContent, String providerName) {
        callCount++;
        AIProviderAdapter adapter = resolveAdapter(providerName);
        log.info("RealAIService: 生成建议（第{}次调用），服务商={}, 内容长度={}",
                callCount, adapter != null ? adapter.getProviderName() : "mock", promptContent.length());

        if (adapter == null || !adapter.isConfigured()) {
            log.debug("适配器未配置 API Key，使用本地模拟响应");
            return mockSuggestion(promptContent);
        }

        return adapter.call(SUGGEST_SYSTEM_PROMPT,
                "请为以下 Prompt 内容生成优化建议：\n\n" + promptContent);
    }

    @Override
    public String enhanceContent(String content, String providerName) {
        callCount++;
        AIProviderAdapter adapter = resolveAdapter(providerName);
        log.info("RealAIService: 增强内容（第{}次调用），服务商={}, 内容长度={}",
                callCount, adapter != null ? adapter.getProviderName() : "mock", content.length());

        if (adapter == null || !adapter.isConfigured()) {
            log.debug("适配器未配置 API Key，使用本地模拟响应");
            return mockEnhance(content);
        }

        return adapter.call(ENHANCE_SYSTEM_PROMPT,
                "请对以下 Prompt 内容进行润色和结构化增强：\n\n" + content);
    }

    @Override
    public String chat(String systemPrompt, String userMessage, String providerName) {
        callCount++;
        AIProviderAdapter adapter = resolveAdapter(providerName);
        log.info("RealAIService: 自由对话（第{}次调用），服务商={}, 消息长度={}",
                callCount, adapter != null ? adapter.getProviderName() : "mock",
                userMessage != null ? userMessage.length() : 0);

        if (adapter == null || !adapter.isConfigured()) {
            log.debug("适配器未配置 API Key，使用本地模拟响应");
            return mockChat(userMessage);
        }

        String sysPrompt = (systemPrompt != null && !systemPrompt.isBlank())
                ? systemPrompt
                : "你是一个有帮助的 AI 助手，用中文回答问题。";

        return adapter.call(sysPrompt, userMessage);
    }

    @Override
    public Map<String, Object> getCacheStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("type", "RealAIService");
        stats.put("totalCalls", callCount);
        stats.put("cacheEnabled", false);

        AIProviderAdapter adapter = getActiveAdapter();
        if (adapter != null) {
            stats.put("provider", adapter.getProviderName());
            stats.put("model", adapter.getModel());
            stats.put("apiConfigured", adapter.isConfigured());
            stats.putAll(adapter.getStats());
        } else {
            stats.put("provider", activeProvider);
            stats.put("model", "N/A");
            stats.put("apiConfigured", false);
        }

        // 列出所有可用的适配器
        List<String> availableProviders = adapters.stream()
                .map(a -> a.getProviderName() + "(" + a.getModel() + ")")
                .toList();
        stats.put("availableProviders", availableProviders);

        return stats;
    }

    // 解析适配器：指定 providerName 则按名称查找，否则使用当前激活的适配器
    private AIProviderAdapter resolveAdapter(String providerName) {
        if (providerName == null || providerName.isBlank()) {
            return getActiveAdapter();
        }
        return adapters.stream()
                .filter(a -> a.getProviderName().equalsIgnoreCase(providerName.trim()))
                .findFirst()
                .orElseGet(() -> {
                    log.warn("未找到服务商 '{}'，回退到当前激活的适配器", providerName);
                    return getActiveAdapter();
                });
    }

    // 获取当前激活的适配器
    private AIProviderAdapter getActiveAdapter() {
        if (currentAdapter != null) {
            return currentAdapter;
        }
        if (adapters.isEmpty()) {
            log.warn("没有可用的 AI 服务商适配器");
            return null;
        }
        // 根据 ai.provider 配置匹配适配器
        currentAdapter = adapters.stream()
                .filter(a -> a.getProviderName().equalsIgnoreCase(activeProvider))
                .findFirst()
                .orElseGet(() -> {
                    AIProviderAdapter fallback = adapters.get(0);
                    log.warn("未找到服务商 '{}'，使用第一个可用适配器: {}",
                            activeProvider, fallback.getProviderName());
                    return fallback;
                });
        log.info("当前 AI 服务商: {} (模型: {})",
                currentAdapter.getProviderName(), currentAdapter.getModel());
        return currentAdapter;
    }

    // ======================== 本地模拟（降级方案） ========================

    private String mockSuggestion(String promptContent) {
        simulateLatency();
        if (promptContent.length() < 50) {
            return "建议：当前 Prompt 内容较短，建议补充更多上下文信息、明确目标受众、添加输出格式要求，以提高 AI 响应质量。";
        } else if (!promptContent.contains("#") && !promptContent.contains("-")) {
            return "建议：使用 Markdown 格式化 Prompt，添加标题、列表和代码块标记，可以帮助 AI 更好地理解结构并生成更精准的响应。";
        } else {
            return "建议：Prompt 结构良好。可以尝试添加角色设定（如'你是一个资深 Java 开发者'）和输出约束（如'请分步骤回答'），进一步提升响应质量。";
        }
    }

    private String mockChat(String userMessage) {
        simulateLatency();
        return "这是本地模拟回复。当前 AI 服务商未配置有效的 API Key，无法调用真实 AI 服务。\n\n" +
                "你发送的消息是：「" + (userMessage != null ? userMessage : "") + "」\n\n" +
                "请在 application.yml 中配置有效的 api-key 以获得真实的 AI 回复。";
    }

    private String mockEnhance(String content) {
        simulateLatency();
        StringBuilder enhanced = new StringBuilder();
        enhanced.append("## 优化后的 Prompt\n\n");
        enhanced.append(content);
        enhanced.append("\n\n---\n");
        enhanced.append("**增强说明**：已为 Prompt 添加结构化标题和分隔线，使其在对话中更易识别。");
        if (content.length() < 100) {
            enhanced.append("建议补充更多上下文细节以获得更好的 AI 响应。");
        }
        return enhanced.toString();
    }

    private void simulateLatency() {
        try {
            Thread.sleep(50);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
