package com.nuaa.ai_prompthub.state;

import com.nuaa.ai_prompthub.entity.Prompt;
import com.nuaa.ai_prompthub.exception.BusinessException;

// 已发布状态（PUBLISHED）- Prompt 已通过审核并公开发布，用户可以浏览、收藏、评论
public class PublishedState implements PromptState {
    
    public static final String STATE_NAME = "PUBLISHED";
    
    @Override
    public String getStateName() {
        return STATE_NAME;
    }
    
    @Override
    public void submitForReview(Prompt prompt) {
        // PUBLISHED 状态下不允许再次提交审核（已经发布）
        throw new BusinessException("已发布的 Prompt 无需再次提交审核");
    }
    
    @Override
    public void publish(Prompt prompt) {
        // PUBLISHED 状态下不允许重复发布
        throw new BusinessException("Prompt 已经处于发布状态");
    }
    
    @Override
    public void offline(Prompt prompt) {
        // PUBLISHED → OFFLINE：管理员或作者下架
        prompt.setStatus("OFFLINE");
        prompt.setContextState(new OfflineState());
    }
    
    @Override
    public void revertToDraft(Prompt prompt) {
        // PUBLISHED 状态下不能直接回到草稿，需要先下架
        throw new BusinessException("已发布的 Prompt 不能直接转为草稿，请先下架");
    }
    
    @Override
    public void reject(Prompt prompt) {
        // PUBLISHED 状态下不存在拒绝操作（已经通过审核）
        throw new BusinessException("已发布的 Prompt 已被审核通过，无法拒绝");
    }
}
