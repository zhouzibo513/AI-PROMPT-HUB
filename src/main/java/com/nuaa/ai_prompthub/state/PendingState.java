package com.nuaa.ai_prompthub.state;

import com.nuaa.ai_prompthub.entity.Prompt;
import com.nuaa.ai_prompthub.exception.BusinessException;

// 待审核状态（PENDING）- Prompt 提交后等待管理员审核，审核通过后可发布，不通过则返回草稿
public class PendingState implements PromptState {
    
    public static final String STATE_NAME = "PENDING";
    
    @Override
    public String getStateName() {
        return STATE_NAME;
    }
    
    @Override
    public void submitForReview(Prompt prompt) {
        // PENDING 状态下不允许重复提交审核
        throw new BusinessException("Prompt 已在审核中，请勿重复提交");
    }
    
    @Override
    public void publish(Prompt prompt) {
        // PENDING → PUBLISHED：审核通过后发布
        prompt.setStatus("PUBLISHED");
        prompt.setContextState(new PublishedState());
        // 设置发布时间
        prompt.setPublishTime(java.time.LocalDateTime.now());
    }
    
    @Override
    public void offline(Prompt prompt) {
        // PENDING 状态下不允许下架（还未发布）
        throw new BusinessException("待审核的 Prompt 无法下架，请先通过审核并发布");
    }
    
    @Override
    public void revertToDraft(Prompt prompt) {
        // PENDING → DRAFT：审核不通过或撤回时返回草稿
        prompt.setStatus("DRAFT");
        prompt.setContextState(new DraftState());
    }
    
    @Override
    public void reject(Prompt prompt) {
        // PENDING → DRAFT：审核拒绝
        prompt.setStatus("DRAFT");
        prompt.setContextState(new DraftState());
    }
}
