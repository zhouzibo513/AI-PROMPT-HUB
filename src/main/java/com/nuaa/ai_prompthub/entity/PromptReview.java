package com.nuaa.ai_prompthub.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

// Prompt 审核记录实体（PromptReview）
// 责任：记录 Prompt 在不同审核阶段的审核结果与意见。
@Data
@NoArgsConstructor
@Entity
@Table(name = "ph_prompt_review")
public class PromptReview {

    // 主键：审核ID
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 被审核的 Prompt
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "prompt_id", nullable = false)
    private Prompt prompt;

    // 审核人（可为空，表示自动或系统操作）
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewer_id")
    private AppUser reviewer;

    // 审核阶段
    @Column(name = "review_stage", length = 50)
    private String reviewStage;

    // 审核状态
    @Column(name = "review_status", length = 20)
    private String reviewStatus;

    // 审核意见
    @Column(name = "review_comment", length = 500)
    private String reviewComment;

    // 创建时间
    @CreationTimestamp
    @Column(name = "create_time", updatable = false)
    private LocalDateTime createTime;
}
