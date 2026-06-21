package com.nuaa.ai_prompthub.state;

import com.nuaa.ai_prompthub.entity.Prompt;
import com.nuaa.ai_prompthub.exception.BusinessException;

// 已下架状态（OFFLINE）- Prompt 被作者或管理员下架，不再对外展示，但可以重新编辑后再次提交
public class OfflineState implements PromptState {
    
    public static final String STATE_NAME = "OFFLINE";
    
    @Override
    public String getStateName() {
        return STATE_NAME;
    }
    
    @Override
    public void submitForReview(Prompt prompt) {
        // OFFLINE → PENDING：下架后可以重新提交审核
        prompt.setStatus("PENDING");
        prompt.setContextState(new PendingState());
    }
    
    @Override
    public void publish(Prompt prompt) {
        // OFFLINE 状态下不允许直接发布，需要重新审核
        throw new BusinessException("下架的 Prompt 不能直接发布，请重新提交审核");
    }
    
    @Override
    public void offline(Prompt prompt) {
        // OFFLINE 状态下不允许重复下架
        throw new BusinessException("Prompt 已经处于下架状态");
    }
    
    @Override
    public void revertToDraft(Prompt prompt) {
        // OFFLINE → DRAFT：下架后回到草稿状态进行编辑
        prompt.setStatus("DRAFT");
        prompt.setContextState(new DraftState());
    }
    
    @Override
    public void reject(Prompt prompt) {
        // OFFLINE 状态下不存在拒绝操作（已经下架）
        throw new BusinessException("已下架的 Prompt 无法被拒绝");
    }
}
