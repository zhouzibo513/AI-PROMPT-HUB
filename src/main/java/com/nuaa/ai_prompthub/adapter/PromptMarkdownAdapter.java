package com.nuaa.ai_prompthub.adapter;

import com.nuaa.ai_prompthub.entity.Prompt;
import org.springframework.stereotype.Component;

import java.util.List;

// Markdown 导出适配器（适配器模式 —— Adapter/ConcreteAdapter）
// 责任：将 Prompt 领域模型适配为 Markdown 格式文档，用于知识库导入、文档分享。
// 适配逻辑：将领域字段映射为 Markdown 标题/正文/表格/标签等文档元素。
@Component
public class PromptMarkdownAdapter implements DataExporter<Prompt, String> {

    @Override
    public String export(Prompt prompt) {
        return promptToMarkdown(prompt);
    }

    @Override
    public String exportList(List<Prompt> prompts) {
        StringBuilder sb = new StringBuilder();
        sb.append("# Prompt 导出文档\n\n");
        sb.append("> 共导出 ").append(prompts.size()).append(" 个 Prompt\n\n");
        sb.append("---\n\n");

        for (Prompt prompt : prompts) {
            sb.append(promptToMarkdown(prompt));
            sb.append("\n---\n\n");
        }

        return sb.toString();
    }

    @Override
    public String getFormatName() {
        return "Markdown";
    }

    @Override
    public String getMimeType() {
        return "text/markdown";
    }

    // 适配逻辑：将 Prompt 对象转换为 Markdown 文档片段
    private String promptToMarkdown(Prompt prompt) {
        StringBuilder sb = new StringBuilder();

        // 标题
        sb.append("## ").append(prompt.getTitle()).append("\n\n");

        // 元信息表格
        sb.append("| 属性 | 值 |\n");
        sb.append("|------|----|\n");
        sb.append("| ID | ").append(prompt.getId()).append(" |\n");
        sb.append("| 状态 | ").append(prompt.getStatus()).append(" |\n");
        sb.append("| 类型 | ").append(prompt.getPromptType()).append(" |\n");
        sb.append("| 浏览量 | ").append(prompt.getViewCount()).append(" |\n");
        sb.append("| 收藏数 | ").append(prompt.getFavoriteCount()).append(" |\n");
        sb.append("| 评分 | ").append(prompt.getRatingAvg()).append(" |\n");
        if (prompt.getCreateTime() != null) {
            sb.append("| 创建时间 | ").append(prompt.getCreateTime()).append(" |\n");
        }
        sb.append("\n");

        // 正文内容
        sb.append("### Prompt 内容\n\n");
        sb.append("```\n");
        sb.append(prompt.getContent()).append("\n");
        sb.append("```\n");

        return sb.toString();
    }
}
