package com.nuaa.ai_prompthub.service.impl;

import com.nuaa.ai_prompthub.exception.BusinessException;
import com.nuaa.ai_prompthub.strategy.LatestStrategy;
import com.nuaa.ai_prompthub.strategy.PopularityStrategy;
import com.nuaa.ai_prompthub.strategy.RatingStrategy;
import com.nuaa.ai_prompthub.strategy.SortStrategy;
import com.nuaa.ai_prompthub.strategy.SortStrategyFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Sort;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// Prompt 排序策略测试 - 验证各策略返回正确的 Sort 对象（排序下推到数据库层）
class PromptSortStrategyTest {

    private SortStrategyFactory factory;

    @BeforeEach
    void setUp() {
        // 手动构建工厂（模拟 Spring 注入所有策略 Bean）
        factory = new SortStrategyFactory(List.of(
                new LatestStrategy(),
                new PopularityStrategy(),
                new RatingStrategy()
        ));
    }

    // ==================== 策略名称测试 ====================

    @Test
    void testLatestStrategy_Name() {
        SortStrategy strategy = factory.getStrategy("LATEST");
        assertEquals("LATEST", strategy.getStrategyName());
        assertInstanceOf(LatestStrategy.class, strategy);
    }

    @Test
    void testPopularityStrategy_Name() {
        SortStrategy strategy = factory.getStrategy("POPULARITY");
        assertEquals("POPULARITY", strategy.getStrategyName());
        assertInstanceOf(PopularityStrategy.class, strategy);
    }

    @Test
    void testRatingStrategy_Name() {
        SortStrategy strategy = factory.getStrategy("RATING");
        assertEquals("RATING", strategy.getStrategyName());
        assertInstanceOf(RatingStrategy.class, strategy);
    }

    // ==================== Sort 对象正确性测试 ====================

    @Test
    void testLatestStrategy_GetSort() {
        SortStrategy strategy = factory.getStrategy("LATEST");
        Sort sort = strategy.getSort();

        // 验证排序属性为 createTime
        Sort.Order order = sort.getOrderFor("createTime");
        assertNotNull(order, "应该包含 createTime 排序");
        assertEquals(Sort.Direction.DESC, order.getDirection(), "应为倒序");
    }

    @Test
    void testPopularityStrategy_GetSort() {
        SortStrategy strategy = factory.getStrategy("POPULARITY");
        Sort sort = strategy.getSort();

        // popularityScore 是 @Formula 计算字段，数据库层排序
        Sort.Order order = sort.getOrderFor("popularityScore");
        assertNotNull(order, "应该包含 popularityScore 排序");
        assertEquals(Sort.Direction.DESC, order.getDirection(), "应为倒序（热度高的在前）");
    }

    @Test
    void testRatingStrategy_GetSort() {
        SortStrategy strategy = factory.getStrategy("RATING");
        Sort sort = strategy.getSort();

        // 验证排序属性为 ratingAvg
        Sort.Order order = sort.getOrderFor("ratingAvg");
        assertNotNull(order, "应该包含 ratingAvg 排序");
        assertEquals(Sort.Direction.DESC, order.getDirection(), "应为倒序（评分高的在前）");
    }

    // ==================== 工厂查询测试 ====================

    @Test
    void testFactory_DefaultStrategy() {
        // null → 默认策略（LATEST）
        SortStrategy strategy1 = factory.getStrategy(null);
        assertInstanceOf(LatestStrategy.class, strategy1);

        // 空字符串 → 默认策略
        SortStrategy strategy2 = factory.getStrategy("");
        assertInstanceOf(LatestStrategy.class, strategy2);
    }

    @Test
    void testFactory_CaseInsensitive() {
        // 大小写不敏感
        SortStrategy s1 = factory.getStrategy("latest");
        assertInstanceOf(LatestStrategy.class, s1);

        SortStrategy s2 = factory.getStrategy("Popularity");
        assertInstanceOf(PopularityStrategy.class, s2);

        SortStrategy s3 = factory.getStrategy("rating");
        assertInstanceOf(RatingStrategy.class, s3);
    }

    @Test
    void testFactory_InvalidStrategy() {
        assertThrows(BusinessException.class, () -> {
            factory.getStrategy("INVALID");
        });
    }

    @Test
    void testFactory_SupportedStrategies() {
        List<String> supported = factory.getSupportedStrategies();
        assertEquals(3, supported.size());
        assertTrue(supported.contains("LATEST"));
        assertTrue(supported.contains("POPULARITY"));
        assertTrue(supported.contains("RATING"));
    }

    // ==================== 排序属性名验证测试 ====================

    @Test
    void testAllStrategies_ReturnDistinctSortProperties() {
        // 三种策略应返回不同的排序属性
        String prop1 = factory.getStrategy("LATEST").getSort()
                .iterator().next().getProperty();
        String prop2 = factory.getStrategy("POPULARITY").getSort()
                .iterator().next().getProperty();
        String prop3 = factory.getStrategy("RATING").getSort()
                .iterator().next().getProperty();

        // 三种排序属性应各不相同
        assertNotEquals(prop1, prop2);
        assertNotEquals(prop2, prop3);
        assertNotEquals(prop1, prop3);
    }
}
