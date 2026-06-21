package com.nuaa.ai_prompthub.adapter;

import com.nuaa.ai_prompthub.entity.Prompt;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

// CSV 导出适配器（适配器模式 —— Adapter/ConcreteAdapter）
// 责任：将 Prompt 领域模型适配为 CSV 格式字符串，供外部系统（Excel/Google Sheets）导入。
// 适配逻辑：领域模型字段 -> CSV 列映射，处理特殊字符（引号转义、换行替换）。
@Component
public class PromptCsvAdapter implements DataExporter<Prompt, String> {

    private static final String HEADER = "id,title,content,status,promptType,viewCount,favoriteCount,ratingAvg,createTime";
    private static final String SEPARATOR = ",";
    private static final String NEWLINE = "\n";

    @Override
    public String export(Prompt prompt) {
        return HEADER + NEWLINE + promptToCsvRow(prompt);
    }

    @Override
    public String exportList(List<Prompt> prompts) {
        StringBuilder sb = new StringBuilder();
        sb.append(HEADER).append(NEWLINE);
        sb.append(prompts.stream()
            .map(this::promptToCsvRow)
            .collect(Collectors.joining(NEWLINE)));
        return sb.toString();
    }

    @Override
    public String getFormatName() {
        return "CSV";
    }

    @Override
    public String getMimeType() {
        return "text/csv";
    }

    // 适配逻辑：将 Prompt 对象转换为 CSV 行
    private String promptToCsvRow(Prompt prompt) {
        return String.join(SEPARATOR,
            escapeField(String.valueOf(prompt.getId())),
            escapeField(prompt.getTitle()),
            escapeField(prompt.getContent()),
            escapeField(prompt.getStatus()),
            escapeField(prompt.getPromptType()),
            escapeField(String.valueOf(prompt.getViewCount())),
            escapeField(String.valueOf(prompt.getFavoriteCount())),
            escapeField(prompt.getRatingAvg() != null ? prompt.getRatingAvg().toString() : "0"),
            escapeField(prompt.getCreateTime() != null ? prompt.getCreateTime().toString() : "")
        );
    }

    // CSV 特殊字符转义：包含逗号、引号或换行的字段需要用双引号包裹，内部引号双写
    private String escapeField(String field) {
        if (field == null) return "";
        if (field.contains(",") || field.contains("\"") || field.contains("\n")) {
            return "\"" + field.replace("\"", "\"\"") + "\"";
        }
        return field;
    }
}
