package com.nuaa.ai_prompthub.strategy;

import com.nuaa.ai_prompthub.exception.BusinessException;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

// Prompt 排序策略工厂（策略模式 + Spring Bean 管理）
//
// 责任：Spring 自动注入所有 SortStrategy 实现，按策略名称建立注册表。
//       Context（PromptServiceImpl）通过工厂获取策略，而非临时 new。
//
// 与旧版 SortStrategyFactory 的区别：
//   - 旧版：静态方法 createStrategy()，每次 new 策略对象，策略不受 Spring 管理
//   - 新版：策略是 @Component 单例 Bean，工厂负责查询，策略可注入依赖
@Component
public class SortStrategyFactory {

    private final Map<String, SortStrategy> strategyMap;
    private final SortStrategy defaultStrategy;

    // Spring 自动注入所有 SortStrategy 实现，构建名称→策略的映射
    public SortStrategyFactory(List<SortStrategy> strategies) {
        this.strategyMap = strategies.stream()
                .collect(Collectors.toMap(
                        s -> s.getStrategyName().toUpperCase(),
                        Function.identity()
                ));

        // 默认策略：LATEST
        this.defaultStrategy = strategyMap.getOrDefault(
                LatestStrategy.STRATEGY_NAME, strategies.get(0)
        );

        if (strategyMap.isEmpty()) {
            throw new IllegalStateException("未找到任何 SortStrategy 实现，请检查 Spring 组件扫描");
        }
    }

    // 根据策略名称获取策略对象（大小写不敏感，null/空字符串返回默认策略）
    public SortStrategy getStrategy(String strategyName) {
        if (strategyName == null || strategyName.trim().isEmpty()) {
            return defaultStrategy;
        }

        SortStrategy strategy = strategyMap.get(strategyName.toUpperCase().trim());
        if (strategy == null) {
            throw new BusinessException("不支持的排序策略: " + strategyName
                    + "，可选值: " + String.join(", ", strategyMap.keySet()));
        }
        return strategy;
    }

    // 获取所有支持的策略名称
    public List<String> getSupportedStrategies() {
        return List.copyOf(strategyMap.keySet());
    }
}
