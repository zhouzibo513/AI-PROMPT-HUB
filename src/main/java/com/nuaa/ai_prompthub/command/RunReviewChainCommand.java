package com.nuaa.ai_prompthub.command;

import com.nuaa.ai_prompthub.review.ReviewResult;
import com.nuaa.ai_prompthub.service.PromptService;

// 运行审核责任链命令（Command 模式 —— ConcreteCommand）
// Receiver：PromptService
public class RunReviewChainCommand implements AdminCommand<ReviewResult> {

    private final PromptService promptService;
    private final Long promptId;

    public RunReviewChainCommand(PromptService promptService, Long promptId) {
        this.promptService = promptService;
        this.promptId = promptId;
    }

    @Override
    public ReviewResult execute() {
        return promptService.runReviewChain(promptId);
    }

    @Override
    public String getCommandName() {
        return "RunReviewChain";
    }

    @Override
    public String describe() {
        return "运行审核责任链 | Prompt #" + promptId;
    }
}
