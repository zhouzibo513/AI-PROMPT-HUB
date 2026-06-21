package com.nuaa.ai_prompthub.state;

import com.nuaa.ai_prompthub.entity.Prompt;
import com.nuaa.ai_prompthub.exception.BusinessException;

// 草稿状态（DRAFT）- Prompt 创建后的初始状态，允许编辑和提交审核
public class DraftState implements PromptState {
    
    public static final String STATE_NAME = "DRAFT"; // 状态名称常量
    
    @Override
    public String getStateName() {
        return STATE_NAME;
    }
    
    @Override
    public void submitForReview(Prompt prompt) {
        // DRAFT → PENDING：允许提交审核，将状态改为待审核并切换状态对象
        prompt.setStatus("PENDING");
        prompt.setContextState(new PendingState());
    }
    
    @Override
    public void publish(Prompt prompt) {
        // DRAFT 状态下不允许直接发布，必须先提交审核
        throw new BusinessException("草稿状态的 Prompt 不能直接发布，请先提交审核");
    }
    
    @Override
    public void offline(Prompt prompt) {
        // DRAFT 状态下不允许下架（还未发布）
        throw new BusinessException("草稿状态的 Prompt 无需下架");
    }
    
    @Override
    public void revertToDraft(Prompt prompt) {
        // 已经是草稿状态，无需操作（此方法通常在 OFFLINE 状态下使用）
    }
    
    @Override
    public void reject(Prompt prompt) {
        // DRAFT 状态下不存在拒绝操作（还未提交审核）
        throw new BusinessException("草稿状态的 Prompt 未被审核，无法拒绝");
    }
}
