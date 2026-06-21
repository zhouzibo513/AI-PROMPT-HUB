package com.nuaa.ai_prompthub.review;

import com.nuaa.ai_prompthub.entity.Prompt;
import org.springframework.stereotype.Component;

// 管理员终审处理器（责任链节点 3 —— 链尾）
// 责任：作为审核链的最终节点，标记自动审核已通过，等待管理员人工确认。
// 实际管理员审批操作通过 PromptController 的 publish/reject 接口单独执行。
@Component
public class AdminReviewHandler extends ReviewHandler {

    @Override
    protected ReviewResult doReview(Prompt prompt) {
        // 自动审核全部通过后，标记为"待管理员确认"
        // 管理员后续通过 publishPrompt / rejectPrompt 接口做最终决策
        return ReviewResult.pass(getStageName());
    }

    @Override
    protected String getStageName() {
        return "ADMIN_REVIEW";
    }
}
