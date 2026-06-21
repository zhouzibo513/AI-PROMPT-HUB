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

// 拒绝审核操作（模板方法模式 —— ConcreteClass）
// 责任：PENDING → DRAFT，仅管理员可执行。
@Component
public class RejectOperation extends PromptOperationTemplate {

    private final AppUserRepository userRepository;
    private final PromptReviewRepository promptReviewRepository;

    public RejectOperation(PromptRepository promptRepository, AppUserRepository userRepository,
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
            throw new BusinessException(403, "只有管理员可以拒绝审核");
        }
    }

    @Override
    protected void doTransition(Prompt prompt) {
        new PromptStateMachine(prompt).reject();
    }

    @Override
    protected String getOperationName() {
        return "拒绝审核";
    }

    // 后置处理：保存拒绝审核记录（包含审核人和意见）
    @Override
    protected void afterTransition(Prompt prompt, Long currentUserId, String comment) {
        AppUser reviewer = userRepository.findById(currentUserId).orElse(null);
        PromptReview review = new PromptReview();
        review.setPrompt(prompt);
        review.setReviewer(reviewer);
        review.setReviewStage("ADMIN_REVIEW");
        review.setReviewStatus("REJECTED");
        review.setReviewComment(comment != null && !comment.isBlank() ? comment : "审核拒绝");
        promptReviewRepository.save(review);
    }
}
