package com.nuaa.ai_prompthub.template;

import com.nuaa.ai_prompthub.entity.AppUser;
import com.nuaa.ai_prompthub.entity.Prompt;
import com.nuaa.ai_prompthub.exception.BusinessException;
import com.nuaa.ai_prompthub.repository.AppUserRepository;
import com.nuaa.ai_prompthub.repository.PromptRepository;
import com.nuaa.ai_prompthub.state.PromptStateMachine;
import org.springframework.stereotype.Component;

// 下架操作（模板方法模式 —— ConcreteClass）
// 责任：PUBLISHED → OFFLINE，作者或管理员均可执行。
@Component
public class OfflineOperation extends PromptOperationTemplate {

    private final AppUserRepository userRepository;

    public OfflineOperation(PromptRepository promptRepository, AppUserRepository userRepository) {
        super(promptRepository);
        this.userRepository = userRepository;
    }

    @Override
    protected void checkPermission(Prompt prompt, Long currentUserId) {
        boolean isAuthor = prompt.getAuthor() != null && prompt.getAuthor().getId().equals(currentUserId);
        AppUser currentUser = userRepository.findById(currentUserId)
            .orElseThrow(() -> new BusinessException("用户不存在"));
        boolean isAdmin = "ROLE_ADMIN".equals(currentUser.getRole());
        if (!isAuthor && !isAdmin) {
            throw new BusinessException(403, "无权下架此 Prompt");
        }
    }

    @Override
    protected void doTransition(Prompt prompt) {
        new PromptStateMachine(prompt).offline();
    }

    @Override
    protected String getOperationName() {
        return "下架";
    }
}
