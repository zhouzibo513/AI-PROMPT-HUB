package com.nuaa.ai_prompthub.strategy;

import org.springframework.data.domain.Sort;

// 设计模式：策略模式 (Strategy Pattern)
//
// 解决的问题：Prompt 列表需要支持多种排序方式（最新/热度/评分），
// 如果用 if-else 判断排序类型，每次新增排序方式都要修改核心查询逻辑。
//
// 角色划分：
//   - Strategy 接口：SortStrategy（定义排序规则）
//   - ConcreteStrategy：LatestStrategy/PopularityStrategy/RatingStrategy（@Component Spring Bean）
//   - Context：PromptServiceImpl（通过 SortStrategyFactory 持有所有策略的引用）
//   - Factory：SortStrategyFactory（Spring 管理的工厂，注入所有策略 Bean）
//
// 关键改进：
//   策略返回 Spring Data 的 Sort 对象，排序下推到数据库层执行（SQL ORDER BY），
//   而非在内存中对已分页的数据排序，保证全局排序结果的正确性。
//
// 不采用后果：排序逻辑耦合在 Service 层，新增排序方式要改多处代码，
// 违反开闭原则，单元测试难以隔离各排序算法。

// Prompt 排序策略接口，定义不同排序方式的统一行为
public interface SortStrategy {

    // 获取策略名称（如 "LATEST"、"POPULARITY"、"RATING"）
    // 用作策略注册表的 key 和工厂查询标识
    String getStrategyName();

    // 返回 Spring Data 的 Sort 对象，用于构建 Pageable 下推到数据库层排序
    // 确保排序在分页之前执行，全局结果正确
    Sort getSort();
}
