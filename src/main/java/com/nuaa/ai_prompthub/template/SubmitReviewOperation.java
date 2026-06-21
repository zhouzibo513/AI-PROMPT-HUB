package com.nuaa.ai_prompthub.template;

import com.nuaa.ai_prompthub.entity.AppUser;
import com.nuaa.ai_prompthub.entity.Prompt;
import com.nuaa.ai_prompthub.entity.PromptReview;
import com.nuaa.ai_prompthub.exception.BusinessException;
import com.nuaa.ai_prompthub.repository.AppUserRepository;
import com.nuaa.ai_prompthub.repository.PromptRepository;
import com.nuaa.ai_prompthub.repository.PromptReviewRepository;
import com.nuaa.ai_prompthub.review.ReviewChainFactory;
import com.nuaa.ai_prompthub.review.ReviewHandler;
import com.nuaa.ai_prompthub.review.ReviewResult;
import com.nuaa.ai_prompthub.state.PromptStateMachine;
import org.springframework.stereotype.Component;

// 提交审核操作（模板方法模式 —— ConcreteClass）
// 责任：DRAFT → PENDING，覆写 beforeTransition 钩子运行审核责任链。
@Component
public class SubmitReviewOperation extends PromptOperationTemplate {

    private final ReviewChainFactory reviewChainFactory;
    private final PromptReviewRepository promptReviewRepository;
    private final AppUserRepository userRepository;

    public SubmitReviewOperation(PromptRepository promptRepository,
                                 ReviewChainFactory reviewChainFactory,
                                 PromptReviewRepository promptReviewRepository,
                                 AppUserRepository userRepository) {
        super(promptRepository);
        this.reviewChainFactory = reviewChainFactory;
        this.promptReviewRepository = promptReviewRepository;
        this.userRepository = userRepository;
    }

    @Override
    protected void checkPermission(Prompt prompt, Long currentUserId) {
        if (prompt.getAuthor() == null || !prompt.getAuthor().getId().equals(currentUserId)) {
            throw new BusinessException(403, "无权操作他人的 Prompt");
        }
    }

    // 钩子方法：前置处理 —— 运行责任链审核
    @Override
    protected void beforeTransition(Prompt prompt, Long currentUserId) {
        AppUser submitter = userRepository.findById(currentUserId).orElse(null);

        ReviewHandler chain = reviewChainFactory.buildChain();
        ReviewResult result = chain.handle(prompt);

        if (!result.isPassed()) {
            saveReviewRecord(prompt, result.getStage(), "REJECTED", result.getComment(), submitter);
            throw new BusinessException("审核未通过：" + result.getComment());
        }

        // 审核全部通过，保存每个节点的通过记录
        saveReviewRecord(prompt, "SENSITIVE_WORD_CHECK", "PASSED", null, submitter);
        saveReviewRecord(prompt, "CONTENT_QUALITY_CHECK", "PASSED", null, submitter);
        saveReviewRecord(prompt, "AI_REVIEW", "PASSED", null, submitter);
        saveReviewRecord(prompt, "ADMIN_REVIEW", "PENDING", "等待管理员确认", submitter);
    }

    @Override
    protected void doTransition(Prompt prompt) {
        new PromptStateMachine(prompt).submitForReview();
    }

    @Override
    protected String getOperationName() {
        return "提交审核";
    }

    private void saveReviewRecord(Prompt prompt, String stage, String status, String comment, AppUser reviewer) {
        PromptReview review = new PromptReview();
        review.setPrompt(prompt);
        review.setReviewer(reviewer);
        review.setReviewStage(stage);
        review.setReviewStatus(status);
        review.setReviewComment(comment);
        promptReviewRepository.save(review);
    }
}
