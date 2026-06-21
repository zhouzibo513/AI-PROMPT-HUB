package com.nuaa.ai_prompthub.adapter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.util.*;

// DeepSeek API 适配器（适配器模式 —— Adapter）
// 责任：将 DeepSeek 的 API 调用细节封装为统一的 AIProviderAdapter 接口。
// DeepSeek API 兼容 OpenAI 格式，请求/响应结构与 OpenAI 类似。
@Slf4j
@Component
public class DeepSeekAdapter implements AIProviderAdapter {

    private volatile String apiUrl;

    private volatile String apiKey;

    private volatile String model;

    private volatile double temperature = 0.7;
    private volatile int maxTokens = 1000;

    private final RestTemplate restTemplate;
    private int callCount = 0;

    @Autowired
    public DeepSeekAdapter(
            @Value("${ai.deepseek.api-url:https://api.deepseek.com/v1/chat/completions}") String apiUrl,
            @Value("${ai.deepseek.api-key:}") String apiKey,
            @Value("${ai.deepseek.model:deepseek-chat}") String model) {
        this.apiUrl = apiUrl;
        this.apiKey = apiKey;
        this.model = model;
        this.restTemplate = new RestTemplate();
    }

    // 测试用构造（便于注入 API Key）
    public DeepSeekAdapter(String apiKey) {
        this.apiKey = apiKey;
        this.restTemplate = new RestTemplate();
    }

    @Override
    public String call(String systemPrompt, String userMessage) {
        callCount++;
        log.info("DeepSeekAdapter: 第{}次调用, model={}", callCount, model);

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setBearerAuth(apiKey);

            Map<String, Object> sysMsg = new LinkedHashMap<>();
            sysMsg.put("role", "system");
            sysMsg.put("content", systemPrompt);

            Map<String, Object> userMsg = new LinkedHashMap<>();
            userMsg.put("role", "user");
            userMsg.put("content", userMessage);

            Map<String, Object> body = new LinkedHashMap<>();
            body.put("model", model);
            body.put("messages", List.of(sysMsg, userMsg));
            body.put("temperature", temperature);
            body.put("max_tokens", maxTokens);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    apiUrl, HttpMethod.POST, request,
                    new ParameterizedTypeReference<>() {});

            return extractContent(response);
        } catch (Exception e) {
            log.error("DeepSeek API 调用失败: {}", e.getMessage());
            return "AI 服务暂时不可用，请稍后重试。错误: " + e.getMessage();
        }
    }

    @SuppressWarnings("unchecked")
    private String extractContent(ResponseEntity<Map<String, Object>> response) {
        Map<String, Object> responseBody = response.getBody();
        if (responseBody == null || !responseBody.containsKey("choices")) {
            throw new RuntimeException("DeepSeek API 返回格式异常");
        }

        List<Map<String, Object>> choices = (List<Map<String, Object>>) responseBody.get("choices");
        if (choices.isEmpty()) {
            throw new RuntimeException("DeepSeek API 返回空结果");
        }

        Map<String, Object> message = (Map<String, Object>) choices.get(0).get("message");
        String content = (String) message.get("content");
        log.info("DeepSeek API 调用成功，返回内容长度={}", content.length());
        return content;
    }

    @Override
    public String getProviderName() {
        return "DeepSeek";
    }

    @Override
    public String getModel() {
        return model;
    }

    @Override
    public boolean isConfigured() {
        return apiKey != null && !apiKey.isBlank() && !"your-api-key-here".equals(apiKey);
    }

    @Override
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("provider", getProviderName());
        stats.put("model", model);
        stats.put("apiUrl", apiUrl);
        stats.put("temperature", temperature);
        stats.put("maxTokens", maxTokens);
        stats.put("totalCalls", callCount);
        stats.put("apiConfigured", isConfigured());
        return stats;
    }

    // 运行时动态更新配置（管理员通过管理后台修改，即时生效）
    @Override
    public void updateConfig(String configKey, String configValue) {
        switch (configKey) {
            case "api-url" -> this.apiUrl = configValue;
            case "api-key" -> this.apiKey = configValue;
            case "model" -> this.model = configValue;
            case "temperature" -> this.temperature = Double.parseDouble(configValue);
            case "max-tokens" -> this.maxTokens = Integer.parseInt(configValue);
            default -> { return; }
        }
        log.info("[DeepSeek] 运行时配置已更新: {}={}", configKey,
                "api-key".equals(configKey) ? "***" : configValue);
    }
}
