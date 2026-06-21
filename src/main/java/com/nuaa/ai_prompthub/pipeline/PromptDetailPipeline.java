package com.nuaa.ai_prompthub.pipeline;

import com.nuaa.ai_prompthub.vo.PromptVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.*;

// Prompt 详情增强管道（Pipeline 模式 —— Pipeline）
// 责任：按顺序执行所有 PromptEnricher 阶段，对 PromptVO 进行逐步增强。
// 设计说明：
// - 原装饰器模式的 PromptDetailFactory 被本类替代
// - 每个 Enricher 是独立的 Spring Bean，通过 @Order 控制执行顺序
// - 支持完整管道（所有阶段）和轻量管道（跳过关键词提取）
@Component
@Slf4j
public class PromptDetailPipeline {

    // 轻量管道排除的阶段名称
    private static final Set<String> LITE_EXCLUDED = Set.of("KeywordExtractor");

    private final List<PromptEnricher> enrichers;

    // Spring 自动注入所有 PromptEnricher Bean，按 @Order 排序
    public PromptDetailPipeline(List<PromptEnricher> enrichers) {
        this.enrichers = enrichers.stream()
                .sorted(Comparator.comparingInt(PromptEnricher::getOrder))
                .toList();
    }

    // 完整管道：依次执行所有增强阶段
    // 阶段顺序：Markdown渲染 → 字数统计 → 关键词提取 → 内容预览
    public void execute(PromptVO vo) {
        log.debug("Pipeline 开始：Prompt ID={}, 阶段数={}", vo.getId(), enrichers.size());
        for (PromptEnricher enricher : enrichers) {
            enricher.enrich(vo);
            log.debug("Pipeline 阶段完成：{}", enricher.getStageName());
        }
    }

    // 轻量管道：跳过关键词提取，仅执行 Markdown渲染 → 字数统计 → 内容预览
    public void executeLite(PromptVO vo) {
        for (PromptEnricher enricher : enrichers) {
            if (!LITE_EXCLUDED.contains(enricher.getStageName())) {
                enricher.enrich(vo);
            }
        }
    }

    // 获取当前管道中注册的阶段数量（用于测试和调试）
    public int getStageCount() {
        return enrichers.size();
    }

    // 获取所有阶段名称（有序）
    public List<String> getStageNames() {
        return enrichers.stream()
                .map(PromptEnricher::getStageName)
                .toList();
    }
}
