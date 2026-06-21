package com.nuaa.ai_prompthub.state;

import com.nuaa.ai_prompthub.entity.Prompt;

// 设计模式：状态模式 (State Pattern)
// Prompt 状态接口，定义所有状态允许的操作和状态转换规则
public interface PromptState {
    
    // 获取当前状态名称（如 "DRAFT"、"PENDING" 等）
    String getStateName();
    
    // 提交审核：将 Prompt 从草稿状态转为待审核状态
    // 只有 DRAFT 状态可以调用此方法
    void submitForReview(Prompt prompt);
    
    // 发布 Prompt：将待审核状态转为已发布状态
    // 只有 PENDING 状态且管理员操作时可以调用此方法
    void publish(Prompt prompt);
    
    // 下架 Prompt：将已发布状态转为已下架状态
    // 只有 PUBLISHED 状态可以调用此方法
    void offline(Prompt prompt);
    
    // 重新编辑：将下架或待审核状态转回草稿状态
    // OFFLINE 或 PENDING 状态可以调用此方法
    void revertToDraft(Prompt prompt);
    
    // 拒绝审核：将待审核状态转回草稿状态（审核不通过）
    // 只有 PENDING 状态且管理员操作时可以调用此方法
    void reject(Prompt prompt);
}
