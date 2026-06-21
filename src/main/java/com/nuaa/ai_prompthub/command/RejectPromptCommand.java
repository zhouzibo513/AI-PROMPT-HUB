package com.nuaa.ai_prompthub.command;

import com.nuaa.ai_prompthub.entity.Prompt;
import com.nuaa.ai_prompthub.service.PromptService;

// 拒绝 Prompt 命令（Command 模式 —— ConcreteCommand）
// Receiver：PromptService
public class RejectPromptCommand implements AdminCommand<Prompt> {

    private final PromptService promptService;
    private final Long promptId;
    private final Long currentUserId;
    private final String comment;

    public RejectPromptCommand(PromptService promptService, Long promptId,
                               Long currentUserId, String comment) {
        this.promptService = promptService;
        this.promptId = promptId;
        this.currentUserId = currentUserId;
        this.comment = comment;
    }

    @Override
    public Prompt execute() {
        promptService.rejectPrompt(promptId, currentUserId, comment);
        return null;
    }

    @Override
    public String getCommandName() {
        return "RejectPrompt";
    }

    @Override
    public String describe() {
        return String.format("拒绝 Prompt #%d%s",
                promptId,
                comment != null && !comment.isBlank() ? " | 原因: " + comment : "");
    }
}
