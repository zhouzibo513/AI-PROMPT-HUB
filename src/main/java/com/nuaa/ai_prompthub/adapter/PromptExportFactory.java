package com.nuaa.ai_prompthub.adapter;

import com.nuaa.ai_prompthub.entity.Prompt;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

// 导出适配器工厂（适配器模式 + 工厂模式辅助）
// 责任：根据格式名称选择对应的适配器，简化客户端调用。
@Component
public class PromptExportFactory {

    private final Map<String, DataExporter<Prompt, String>> exporters;

    // Spring 自动注入所有 DataExporter<Prompt, String> 实现，以格式名称为 key
    public PromptExportFactory(
            PromptCsvAdapter csvAdapter,
            PromptJsonAdapter jsonAdapter,
            PromptMarkdownAdapter markdownAdapter) {
        this.exporters = Map.of(
            "csv", csvAdapter,
            "json", jsonAdapter,
            "markdown", markdownAdapter
        );
    }

    // 根据格式名称获取适配器（不区分大小写）
    public DataExporter<Prompt, String> getExporter(String format) {
        DataExporter<Prompt, String> exporter = exporters.get(format.toLowerCase());
        if (exporter == null) {
            throw new IllegalArgumentException("Unsupported export format: " + format
                + ". Supported: " + String.join(", ", exporters.keySet()));
        }
        return exporter;
    }

    // 获取所有支持的格式列表
    public List<String> getSupportedFormats() {
        return List.copyOf(exporters.keySet());
    }
}
