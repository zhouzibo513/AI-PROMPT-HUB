package com.nuaa.ai_prompthub.strategy;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

// 热度排序策略 - 按综合热度值倒序排列，热度高的 Prompt 排在前面
// 热度分值由 Prompt 实体的 @Formula 字段 popularityScore 在数据库层计算
@Component
public class PopularityStrategy implements SortStrategy {

    public static final String STRATEGY_NAME = "POPULARITY";

    @Override
    public String getStrategyName() {
        return STRATEGY_NAME;
    }

    @Override
    public Sort getSort() {
        // popularityScore 是 Hibernate @Formula 计算字段：
        // view_count * 2 + favorite_count * 3 + comment_count * 2
        return Sort.by(Sort.Direction.DESC, "popularityScore");
    }
}
