package com.nuaa.ai_prompthub.adapter;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.http.converter.StringHttpMessageConverter;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.util.*;

// Mimo API 适配器（适配器模式 —— Adapter）
// 责任：将 Mimo 的 API 调用细节封装为统一的 AIProviderAdapter 接口。
// 说明：Mimo 使用自定义 api-key 请求头认证（非标准 Bearer Token）。
@Slf4j
@Component
public class MimoAdapter implements AIProviderAdapter {

    private volatile String apiUrl;

    private volatile String apiKey;

    private volatile String model;

    private volatile double temperature = 0.7;
    private volatile int maxTokens = 4096;

    private final RestTemplate restTemplate;
    private int callCount = 0;

    @Autowired
    public MimoAdapter(
            @Value("${ai.mimo.api-url:https://api.xiaomimimo.com/v1/chat/completions}") String apiUrl,
            @Value("${ai.mimo.api-key:}") String apiKey,
            @Value("${ai.mimo.model:mimo-v2.5-pro}") String model) {
        this.apiUrl = apiUrl;
        this.apiKey = apiKey;
        this.model = model;
        this.restTemplate = createRestTemplate();
    }

    // 测试用构造（便于注入 API Key）
    public MimoAdapter(String apiKey) {
        this.apiKey = apiKey;
        this.restTemplate = createRestTemplate();
    }

    // 创建 UTF-8 编码的 RestTemplate，确保中文不会乱码
    private static RestTemplate createRestTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(10000);
        factory.setReadTimeout(120000);

        RestTemplate template = new RestTemplate(factory);

        // 设置所有 String 转换器为 UTF-8（不改动默认 converter 顺序，避免干扰 JSON 解析）
        template.getMessageConverters().stream()
            .filter(c -> c instanceof StringHttpMessageConverter)
            .forEach(c -> ((StringHttpMessageConverter) c).setDefaultCharset(StandardCharsets.UTF_8));

        return template;
    }

    @Override
    public String call(String systemPrompt, String userMessage) {
        callCount++;
        log.info("MimoAdapter: 第{}次调用, model={}, userMessage preview={}",
            callCount, model,
            userMessage != null ? userMessage.substring(0, Math.min(60, userMessage.length())) : "null");

        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("api-key", apiKey);  // Mimo 使用自定义 api-key 头，非 Bearer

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
            body.put("stream", false);

            HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

            log.info("MimoAdapter: 发送请求 URL={}", apiUrl);

            ResponseEntity<Map<String, Object>> response = restTemplate.exchange(
                    apiUrl, HttpMethod.POST, request,
                    new ParameterizedTypeReference<>() {});

            log.info("MimoAdapter: 收到响应 status={}", response.getStatusCode());
            log.info("MimoAdapter: 响应体原始内容={}",
                response.getBody() != null
                    ? response.getBody().toString().substring(0, Math.min(300, response.getBody().toString().length()))
                    : "null");

            String content = extractContent(response);
            log.info("MimoAdapter: 调用成功，返回内容长度={}", content != null ? content.length() : 0);
            return content;
        } catch (Exception e) {
            log.error("MimoAdapter: API 调用失败, URL={}, 异常类型={}, 错误信息={}",
                apiUrl, e.getClass().getName(), e.getMessage(), e);
            return "AI 服务暂时不可用，请稍后重试。错误: " + e.getMessage();
        }
    }

    @SuppressWarnings("unchecked")
    private String extractContent(ResponseEntity<Map<String, Object>> response) {
        Map<String, Object> responseBody = response.getBody();
        log.debug("MimoAdapter: 响应体 keys={}", responseBody != null ? responseBody.keySet() : "null");

        if (responseBody == null) {
            throw new RuntimeException("Mimo API 返回空响应体");
        }

        // 兼容 OpenAI 格式: { choices: [{ message: { content: "..." } }] }
        if (responseBody.containsKey("choices")) {
            List<Map<String, Object>> choices = (List<Map<String, Object>>) responseBody.get("choices");
            if (choices == null || choices.isEmpty()) {
                throw new RuntimeException("Mimo API 返回空的 choices 列表");
            }
            Map<String, Object> choice = choices.get(0);
            if (choice.containsKey("message")) {
                Map<String, Object> message = (Map<String, Object>) choice.get("message");
                String content = (String) message.get("content");
                if (content == null) {
                    // 某些 API 返回 null content 但 choice 存在（如被审查的内容）
                    log.warn("MimoAdapter: content 为 null, choice={}", choice);
                    return "（内容被过滤或返回为空）";
                }
                return content;
            }
        }

        // 兼容某些非标准格式
        if (responseBody.containsKey("content")) {
            return (String) responseBody.get("content");
        }

        log.error("MimoAdapter: 无法解析响应格式, body={}",
            responseBody.toString().substring(0, Math.min(500, responseBody.toString().length())));
        throw new RuntimeException("Mimo API 返回格式异常，缺少 choices 或 content 字段");
    }

    @Override
    public String getProviderName() {
        return "Mimo";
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
        log.info("[Mimo] 运行时配置已更新: {}={}", configKey,
                "api-key".equals(configKey) ? "***" : configValue);
    }
}
