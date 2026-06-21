package com.nuaa.ai_prompthub.repository;

import com.nuaa.ai_prompthub.entity.PromptReview;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

// Prompt 审核仓库（PromptReviewRepository）
// 责任：封装 Prompt 审核记录查询，供管理员审核列表和历史追踪使用。
public interface PromptReviewRepository extends JpaRepository<PromptReview, Long> {

    // 查询某个 Prompt 的全部审核记录，按创建时间从新到旧排列
    List<PromptReview> findByPrompt_IdOrderByCreateTimeDesc(Long promptId);

    // 查询某个审核人的全部审核记录，按创建时间从新到旧排列
    List<PromptReview> findByReviewer_IdOrderByCreateTimeDesc(Long reviewerId);

    // 分页查询某个审核阶段的记录，按创建时间从新到旧排列
    Page<PromptReview> findByReviewStageOrderByCreateTimeDesc(String reviewStage, Pageable pageable);

    // 查询某个审核状态的全部记录，按创建时间从新到旧排列
    List<PromptReview> findByReviewStatusOrderByCreateTimeDesc(String reviewStatus);

    // 查询某个 Prompt 最近的 20 条审核记录
    List<PromptReview> findTop20ByPrompt_IdOrderByCreateTimeDesc(Long promptId);
}

