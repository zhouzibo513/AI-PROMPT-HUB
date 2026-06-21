package com.nuaa.ai_prompthub.pipeline;

import com.nuaa.ai_prompthub.vo.PromptVO;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

// 字数统计增强器（Pipeline 模式 —— Stage 2）
// 责任：计算 Prompt 内容的字数统计信息（总字符数、有效字数、预估阅读时间）。
@Component
@Order(2)
public class WordCountEnricher implements PromptEnricher {

    @Override
    public void enrich(PromptVO vo) {
        String content = vo.getContent() != null ? vo.getContent() : "";
        String title = vo.getTitle() != null ? vo.getTitle() : "";

        int totalChars = content.length();
        int titleChars = title.length();
        // 去除空白后的有效字数
        int effectiveChars = content.replaceAll("\\s+", "").length();
        // 预估阅读时间（中文约 500 字/分钟，英文约 200 词/分钟）
        double readingMinutes = Math.max(1, Math.ceil(effectiveChars / 500.0));

        Map<String, Object> enhancements = getEnhancements(vo);
        enhancements.put("totalChars", totalChars);
        enhancements.put("titleChars", titleChars);
        enhancements.put("effectiveChars", effectiveChars);
        enhancements.put("estimatedReadingMinutes", (int) readingMinutes);
    }

    @Override
    public int getOrder() { return 2; }

    @Override
    public String getStageName() { return "WordCount"; }

    private Map<String, Object> getEnhancements(PromptVO vo) {
        if (vo.getEnhancements() == null) {
            vo.setEnhancements(new HashMap<>());
        }
        return vo.getEnhancements();
    }
}
