package com.nuaa.ai_prompthub.pipeline;

import com.nuaa.ai_prompthub.vo.PromptVO;

// 管道阶段接口（Pipeline 模式 —— Stage）
// 责任：定义 Prompt 详情增强的一个处理阶段，每个阶段独立计算并修改 PromptVO。
// 设计说明：原装饰器模式改为 Pipeline 模式——数据增强的本质是顺序处理流水线，
// 每个 Enricher 是独立的处理节点，比嵌套包裹的装饰器更直观。
public interface PromptEnricher {

    // 对 PromptVO 进行增强处理（就地修改）
    void enrich(PromptVO vo);

    // 获取执行顺序（数值越小越先执行）
    int getOrder();

    // 获取阶段名称（用于日志和调试）
    String getStageName();
}
