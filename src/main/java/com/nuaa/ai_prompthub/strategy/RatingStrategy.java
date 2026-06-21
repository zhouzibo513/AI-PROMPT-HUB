package com.nuaa.ai_prompthub.strategy;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

// 评分排序策略 - 按平均评分倒序排列，评分高的 Prompt 排在前面
@Component
public class RatingStrategy implements SortStrategy {

    public static final String STRATEGY_NAME = "RATING";

    @Override
    public String getStrategyName() {
        return STRATEGY_NAME;
    }

    @Override
    public Sort getSort() {
        return Sort.by(Sort.Direction.DESC, "ratingAvg");
    }
}
