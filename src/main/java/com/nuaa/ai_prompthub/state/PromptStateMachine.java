package com.nuaa.ai_prompthub.state;

import com.nuaa.ai_prompthub.entity.Prompt;
import com.nuaa.ai_prompthub.exception.BusinessException;
import lombok.Getter;

// Prompt 状态机上下文（State Pattern 的 Context 角色）
// 维护当前状态对象，将操作委托给具体状态处理，避免在 Service 层写大量 if-else
@Getter
public class PromptStateMachine {
    
    private PromptState currentState; // 当前状态对象
    private final Prompt prompt; // 关联的 Prompt 实体
    
    // 构造函数：根据 Prompt 的当前状态字符串初始化状态机
    public PromptStateMachine(Prompt prompt) {
        this.prompt = prompt;
        this.currentState = createStateFromString(prompt.getStatus());
    }
    
    // 提交审核：委托给当前状态处理
    public void submitForReview() {
        currentState.submitForReview(prompt);
    }
    
    // 发布 Prompt：委托给当前状态处理
    public void publish() {
        currentState.publish(prompt);
    }
    
    // 下架 Prompt：委托给当前状态处理
    public void offline() {
        currentState.offline(prompt);
    }
    
    // 回到草稿状态：委托给当前状态处理
    public void revertToDraft() {
        currentState.revertToDraft(prompt);
    }
    
    // 拒绝审核：委托给当前状态处理
    public void reject() {
        currentState.reject(prompt);
    }
    
    // 获取当前状态名称
    public String getCurrentStateName() {
        return currentState.getStateName();
    }
    
    // 根据状态字符串创建对应的状态对象（简单工厂模式）
    private PromptState createStateFromString(String status) {
        if (status == null) {
            return new DraftState();
        }

        return switch (status.toUpperCase()) {
            case "DRAFT" -> new DraftState();
            case "PENDING" -> new PendingState();
            case "PUBLISHED" -> new PublishedState();
            case "OFFLINE" -> new OfflineState();
            default -> throw new BusinessException("未知的 Prompt 状态: " + status);
        };
    }
}
