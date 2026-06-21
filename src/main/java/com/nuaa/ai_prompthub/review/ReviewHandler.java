package com.nuaa.ai_prompthub.review;

import com.nuaa.ai_prompthub.entity.Prompt;
import lombok.extern.slf4j.Slf4j;

// 审核处理器抽象基类（责任链模式 —— Handler）
// 责任：定义审核链节点的通用结构，持有下一节点引用，子类实现具体审核逻辑。
// 调用链：handle(prompt) → doReview(prompt) → next.handle(prompt)
@Slf4j
public abstract class ReviewHandler {

    private ReviewHandler next;

    // 设置下一个审核节点，返回该节点以支持链式调用
    public ReviewHandler setNext(ReviewHandler next) {
        this.next = next;
        return next;
    }

    // 执行审核：当前节点处理后，若通过则传递给下一节点
    public ReviewResult handle(Prompt prompt) {
        log.info("责任链 → 进入审核节点: {}", getStageName());

        ReviewResult result = doReview(prompt);

        if (!result.isPassed()) {
            log.warn("责任链 ✗ 审核拒绝: 节点={}, 原因={}", result.getStage(), result.getComment());
            return result;
        }

        log.info("责任链 ✓ 审核通过: 节点={}", result.getStage());

        // 传递给下一个节点
        if (next != null) {
            return next.handle(prompt);
        }

        // 链尾，全部审核通过
        return ReviewResult.pass(getStageName());
    }

    // 子类实现具体的审核逻辑
    protected abstract ReviewResult doReview(Prompt prompt);

    // 返回当前审核阶段名称
    protected abstract String getStageName();
}
