package com.nuaa.ai_prompthub.strategy;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

// 最新排序策略 - 按创建时间倒序排列，最新的 Prompt 排在前面
@Component
public class LatestStrategy implements SortStrategy {

    public static final String STRATEGY_NAME = "LATEST";

    @Override
    public String getStrategyName() {
        return STRATEGY_NAME;
    }

    @Override
    public Sort getSort() {
        return Sort.by(Sort.Direction.DESC, "createTime");
    }
}
