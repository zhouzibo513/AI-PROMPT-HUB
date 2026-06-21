package com.nuaa.ai_prompthub.template;

import com.nuaa.ai_prompthub.entity.Prompt;
import com.nuaa.ai_prompthub.exception.BusinessException;
import com.nuaa.ai_prompthub.repository.PromptRepository;
import com.nuaa.ai_prompthub.state.PromptStateMachine;
import org.springframework.stereotype.Component;

// 重新编辑操作（模板方法模式 —— ConcreteClass）
// 责任：OFFLINE → DRAFT，仅作者可执行。
@Component
public class RevertToDraftOperation extends PromptOperationTemplate {

    public RevertToDraftOperation(PromptRepository promptRepository) {
        super(promptRepository);
    }

    @Override
    protected void checkPermission(Prompt prompt, Long currentUserId) {
        if (prompt.getAuthor() == null || !prompt.getAuthor().getId().equals(currentUserId)) {
            throw new BusinessException(403, "无权操作他人的 Prompt");
        }
    }

    @Override
    protected void doTransition(Prompt prompt) {
        new PromptStateMachine(prompt).revertToDraft();
    }

    @Override
    protected String getOperationName() {
        return "重新编辑";
    }
}
