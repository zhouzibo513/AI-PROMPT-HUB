package com.nuaa.ai_prompthub.template;

import com.nuaa.ai_prompthub.entity.AppUser;
import com.nuaa.ai_prompthub.entity.Prompt;
import com.nuaa.ai_prompthub.entity.PromptReview;
import com.nuaa.ai_prompthub.exception.BusinessException;
import com.nuaa.ai_prompthub.repository.AppUserRepository;
import com.nuaa.ai_prompthub.repository.PromptRepository;
import com.nuaa.ai_prompthub.repository.PromptReviewRepository;
import com.nuaa.ai_prompthub.state.PromptStateMachine;
import org.springframework.stereotype.Component;

// 发布操作（模板方法模式 —— ConcreteClass）
// 责任：PENDING → PUBLISHED，管理员权限校验，后置处理设置发布时间。
@Component
public class PublishOperation extends PromptOperationTemplate {

    private final AppUserRepository userRepository;
    private final PromptReviewRepository promptReviewRepository;

    public PublishOperation(PromptRepository promptRepository, AppUserRepository userRepository,
                            PromptReviewRepository promptReviewRepository) {
        super(promptRepository);
        this.userRepository = userRepository;
        this.promptReviewRepository = promptReviewRepository;
    }

    @Override
    protected void checkPermission(Prompt prompt, Long currentUserId) {
        AppUser currentUser = userRepository.findById(currentUserId)
            .orElseThrow(() -> new BusinessException("用户不存在"));
        if (!"ROLE_ADMIN".equals(currentUser.getRole())) {
            throw new BusinessException(403, "只有管理员可以发布 Prompt");
        }
    }

    @Override
    protected void doTransition(Prompt prompt) {
        new PromptStateMachine(prompt).publish();
    }

    @Override
    protected String getOperationName() {
        return "发布";
    }

    // 后置处理：保存审核记录（包含审核人和意见）
    @Override
    protected void afterTransition(Prompt prompt, Long currentUserId, String comment) {
        AppUser reviewer = userRepository.findById(currentUserId).orElse(null);
        PromptReview review = new PromptReview();
        review.setPrompt(prompt);
        review.setReviewer(reviewer);
        review.setReviewStage("ADMIN_REVIEW");
        review.setReviewStatus("APPROVED");
        review.setReviewComment(comment != null && !comment.isBlank() ? comment : "审核通过");
        promptReviewRepository.save(review);
    }
}
