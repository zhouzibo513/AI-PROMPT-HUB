package com.nuaa.ai_prompthub.template;

import com.nuaa.ai_prompthub.entity.Prompt;
import com.nuaa.ai_prompthub.exception.BusinessException;
import com.nuaa.ai_prompthub.repository.PromptRepository;
import lombok.extern.slf4j.Slf4j;

// Prompt 操作模板抽象基类（模板方法模式 —— AbstractClass）
// 责任：定义状态变更操作的公共骨架，子类实现差异化逻辑。
// 模板方法 execute() 流程：查找 → 权限检查 → 前置处理 → 状态转换 → 保存 → 后置处理
@Slf4j
public abstract class PromptOperationTemplate {

    protected final PromptRepository promptRepository;

    protected PromptOperationTemplate(PromptRepository promptRepository) {
        this.promptRepository = promptRepository;
    }

    // 模板方法：定义操作骨架（final 防止子类篡改流程）
    public final Prompt execute(Long promptId, Long currentUserId) {
        return execute(promptId, currentUserId, null);
    }

    // 模板方法（带审核意见）：查找 → 权限检查 → 前置处理 → 状态转换 → 保存 → 后置处理
    public final Prompt execute(Long promptId, Long currentUserId, String comment) {
        log.info("模板方法：开始执行 [{}], PromptID={}, UserID={}, Comment={}",
            getOperationName(), promptId, currentUserId, comment);

        // Step 1: 查找 Prompt
        Prompt prompt = findPrompt(promptId);

        // Step 2: 权限检查（子类实现）
        checkPermission(prompt, currentUserId);

        // Step 3: 前置处理（钩子方法，子类可覆写）
        beforeTransition(prompt, currentUserId);

        // Step 4: 状态转换（子类实现）
        doTransition(prompt);

        // Step 5: 保存变更
        promptRepository.save(prompt);

        // Step 6: 后置处理（钩子方法，传递审核意见，子类可覆写）
        afterTransition(prompt, currentUserId, comment);

        log.info("模板方法：[{}] 执行完成, PromptID={}, 新状态={}",
            getOperationName(), promptId, prompt.getStatus());

        return prompt;
    }

    // 查找 Prompt（公共逻辑，final）
    protected Prompt findPrompt(Long promptId) {
        return promptRepository.findByIdAndIsDeletedFalse(promptId)
            .orElseThrow(() -> new BusinessException("Prompt 不存在或已删除"));
    }

    // 抽象方法：权限检查（子类必须实现）
    protected abstract void checkPermission(Prompt prompt, Long currentUserId);

    // 抽象方法：状态转换（子类必须实现）
    protected abstract void doTransition(Prompt prompt);

    // 抽象方法：返回操作名称（用于日志）
    protected abstract String getOperationName();

    // 钩子方法：前置处理（默认空实现，子类可覆写）
    protected void beforeTransition(Prompt prompt, Long currentUserId) {
        // 默认不做任何操作
    }

    // 钩子方法：后置处理（默认空实现，子类可覆写）
    protected void afterTransition(Prompt prompt, Long currentUserId) {
        // 默认不做任何操作
    }

    // 钩子方法：后置处理（带审核意见，子类可覆写）
    protected void afterTransition(Prompt prompt, Long currentUserId, String comment) {
        // 默认调用无参版本（兼容已有子类）
        afterTransition(prompt, currentUserId);
    }
}
