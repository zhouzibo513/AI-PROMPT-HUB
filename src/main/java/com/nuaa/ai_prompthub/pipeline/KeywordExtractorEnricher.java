package com.nuaa.ai_prompthub.pipeline;

import com.nuaa.ai_prompthub.vo.PromptVO;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

// 关键词提取增强器（Pipeline 模式 —— Stage 3）
// 责任：从 Prompt 标题和内容中提取高频英文关键词，供前端展示和搜索优化。
@Component
@Order(3)
public class KeywordExtractorEnricher implements PromptEnricher {

    // 停用词列表（教学演示用）
    private static final Set<String> STOP_WORDS = Set.of(
        "的", "了", "在", "是", "我", "有", "和", "就", "不", "人",
        "都", "一", "一个", "上", "也", "很", "到", "说", "要", "去",
        "the", "a", "an", "is", "are", "was", "were", "in", "on",
        "at", "to", "for", "of", "and", "or", "it", "this", "that"
    );

    // 最少出现次数才算关键词
    private static final int MIN_FREQUENCY = 2;

    // 最大返回关键词数
    private static final int MAX_KEYWORDS = 5;

    @Override
    public void enrich(PromptVO vo) {
        String title = vo.getTitle() != null ? vo.getTitle() : "";
        String content = vo.getContent() != null ? vo.getContent() : "";
        String combined = (title + " " + content).toLowerCase();

        // 提取英文单词并统计频率
        Map<String, Integer> wordFreq = new HashMap<>();
        Pattern englishPattern = Pattern.compile("[a-zA-Z]{3,}");
        Matcher enMatcher = englishPattern.matcher(combined);
        while (enMatcher.find()) {
            String word = enMatcher.group().toLowerCase();
            if (!STOP_WORDS.contains(word)) {
                wordFreq.put(word, wordFreq.getOrDefault(word, 0) + 1);
            }
        }

        // 筛选高频词并排序
        List<String> keywords = wordFreq.entrySet().stream()
            .filter(e -> e.getValue() >= MIN_FREQUENCY)
            .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
            .limit(MAX_KEYWORDS)
            .map(Map.Entry::getKey)
            .collect(Collectors.toList());

        Map<String, Object> enhancements = getEnhancements(vo);
        enhancements.put("keywords", keywords);
        enhancements.put("keywordCount", keywords.size());
    }

    @Override
    public int getOrder() { return 3; }

    @Override
    public String getStageName() { return "KeywordExtractor"; }

    private Map<String, Object> getEnhancements(PromptVO vo) {
        if (vo.getEnhancements() == null) {
            vo.setEnhancements(new HashMap<>());
        }
        return vo.getEnhancements();
    }
}
