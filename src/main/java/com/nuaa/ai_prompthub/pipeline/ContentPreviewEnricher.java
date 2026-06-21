package com.nuaa.ai_prompthub.pipeline;

import com.nuaa.ai_prompthub.vo.PromptVO;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

// 内容预览增强器（Pipeline 模式 —— Stage 4）
// 责任：生成内容预览摘要、计算内容质量评分（简易版），供前端列表展示使用。
@Component
@Order(4)
public class ContentPreviewEnricher implements PromptEnricher {

    // 预览最大长度
    private static final int MAX_PREVIEW_LENGTH = 100;

    @Override
    public void enrich(PromptVO vo) {
        String content = vo.getContent() != null ? vo.getContent() : "";

        // 生成预览（截取前 N 个字符 + 省略号）
        String preview = content.length() > MAX_PREVIEW_LENGTH
            ? content.substring(0, MAX_PREVIEW_LENGTH) + "..."
            : content;

        // 简易内容质量评分（0-100）
        int qualityScore = calculateQualityScore(content);

        // 段落数量
        int paragraphCount = content.split("\\n\\n+").length;

        Map<String, Object> enhancements = getEnhancements(vo);
        enhancements.put("preview", preview);
        enhancements.put("qualityScore", qualityScore);
        enhancements.put("paragraphCount", paragraphCount);
    }

    // 简易质量评分：基于长度、段落、有无代码块
    private int calculateQualityScore(String content) {
        int score = 0;

        // 长度评分（0-40分）
        if (content.length() >= 500) score += 40;
        else if (content.length() >= 200) score += 30;
        else if (content.length() >= 50) score += 20;
        else score += 10;

        // 段落评分（0-30分）
        int paragraphs = content.split("\\n\\n+").length;
        if (paragraphs >= 3) score += 30;
        else if (paragraphs >= 2) score += 20;
        else score += 10;

        // 代码块加分（0-15分）
        if (content.contains("```")) score += 15;
        else if (content.contains("`")) score += 8;

        // 特殊格式加分（0-15分）：列表、标题等
        if (content.contains("#")) score += 5;
        if (content.contains("- ") || content.contains("* ")) score += 5;
        if (content.contains("[") && content.contains("]")) score += 5;

        return Math.min(100, score);
    }

    @Override
    public int getOrder() { return 4; }

    @Override
    public String getStageName() { return "ContentPreview"; }

    private Map<String, Object> getEnhancements(PromptVO vo) {
        if (vo.getEnhancements() == null) {
            vo.setEnhancements(new HashMap<>());
        }
        return vo.getEnhancements();
    }
}
