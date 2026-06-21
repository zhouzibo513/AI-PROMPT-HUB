package com.nuaa.ai_prompthub.command;

import com.nuaa.ai_prompthub.entity.Prompt;
import com.nuaa.ai_prompthub.service.PromptService;

// 发布 Prompt 命令（Command 模式 —— ConcreteCommand）
// Receiver：PromptService
public class PublishPromptCommand implements AdminCommand<Prompt> {

    private final PromptService promptService;
    private final Long promptId;
    private final Long currentUserId;
    private final String comment;

    public PublishPromptCommand(PromptService promptService, Long promptId,
                                Long currentUserId, String comment) {
        this.promptService = promptService;
        this.promptId = promptId;
        this.currentUserId = currentUserId;
        this.comment = comment;
    }

    @Override
    public Prompt execute() {
        promptService.publishPrompt(promptId, currentUserId, comment);
        // 发布操作不直接返回 Prompt（模板方法内部处理），此处返回 null 表示成功
        return null;
    }

    @Override
    public String getCommandName() {
        return "PublishPrompt";
    }

    @Override
    public String describe() {
        return String.format("发布 Prompt #%d%s",
                promptId,
                comment != null && !comment.isBlank() ? " | 意见: " + comment : "");
    }
}
