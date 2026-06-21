package com.nuaa.ai_prompthub.adapter;

import com.nuaa.ai_prompthub.entity.Prompt;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

// JSON 导出适配器（适配器模式 —— Adapter/ConcreteAdapter）
// 责任：将 Prompt 领域模型适配为 JSON 格式字符串，供 API 消费方或前端直接解析。
// 适配逻辑：手动构建 JSON 结构（教学演示，生产环境通常使用 Jackson/Gson）。
@Component
public class PromptJsonAdapter implements DataExporter<Prompt, String> {

    @Override
    public String export(Prompt prompt) {
        return promptToJson(prompt);
    }

    @Override
    public String exportList(List<Prompt> prompts) {
        String items = prompts.stream()
            .map(this::promptToJson)
            .collect(Collectors.joining(",\n"));
        return "[\n" + items + "\n]";
    }

    @Override
    public String getFormatName() {
        return "JSON";
    }

    @Override
    public String getMimeType() {
        return "application/json";
    }

    // 适配逻辑：将 Prompt 对象转换为 JSON 对象字符串
    private String promptToJson(Prompt prompt) {
        StringBuilder sb = new StringBuilder();
        sb.append("{\n");
        sb.append("  \"id\": ").append(prompt.getId()).append(",\n");
        sb.append("  \"title\": ").append(escapeJsonString(prompt.getTitle())).append(",\n");
        sb.append("  \"content\": ").append(escapeJsonString(prompt.getContent())).append(",\n");
        sb.append("  \"status\": ").append(escapeJsonString(prompt.getStatus())).append(",\n");
        sb.append("  \"promptType\": ").append(escapeJsonString(prompt.getPromptType())).append(",\n");
        sb.append("  \"viewCount\": ").append(prompt.getViewCount()).append(",\n");
        sb.append("  \"favoriteCount\": ").append(prompt.getFavoriteCount()).append(",\n");
        sb.append("  \"ratingAvg\": ").append(prompt.getRatingAvg() != null ? prompt.getRatingAvg() : "0").append(",\n");
        sb.append("  \"createTime\": ").append(
            prompt.getCreateTime() != null ? escapeJsonString(prompt.getCreateTime().toString()) : "null"
        ).append("\n");
        sb.append("}");
        return sb.toString();
    }

    // JSON 字符串转义
    private String escapeJsonString(String value) {
        if (value == null) return "null";
        return "\"" + value
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t")
            + "\"";
    }
}
