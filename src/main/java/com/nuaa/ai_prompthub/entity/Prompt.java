package com.nuaa.ai_prompthub.entity;

import com.nuaa.ai_prompthub.state.DraftState;
import com.nuaa.ai_prompthub.state.OfflineState;
import com.nuaa.ai_prompthub.state.PendingState;
import com.nuaa.ai_prompthub.state.PublishedState;
import com.nuaa.ai_prompthub.state.PromptState;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Formula;
import org.hibernate.annotations.UpdateTimestamp;

// Prompt 实体（Prompt）
// 责任：保存 Prompt 的核心信息（标题/内容/作者/分类/统计数据等），供前端展示和搜索。
@Data
@NoArgsConstructor
@Entity
@Table(name = "ph_prompt")
public class Prompt {

    // 主键：Prompt ID
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 标题
    @Column(nullable = false, length = 200)
    private String title;

    // 内容（支持较长文本）
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    // 摘要
    @Column(length = 500)
    private String summary;

    // Prompt 类型：CODE/ESSAY/TRANSLATE/CUSTOM
    @Column(name = "prompt_type", nullable = false, length = 30)
    private String promptType = "CUSTOM";

    // 状态，例如 DRAFT/PUBLISHED
    @Column(nullable = false, length = 20)
    private String status = "DRAFT";

    // 乐观锁版本
    @Version
    private Long version = 0L;

    // 逻辑删除标记
    @Column(name = "is_deleted", nullable = false)
    private Boolean isDeleted = Boolean.FALSE;

    // 作者
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private AppUser author;

    // 分类
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id")
    private Category category;

    // 浏览量
    @Column(name = "view_count", nullable = false)
    private Integer viewCount = 0;

    // 收藏数
    @Column(name = "favorite_count", nullable = false)
    private Integer favoriteCount = 0;

    // 评论数
    @Column(name = "comment_count", nullable = false)
    private Integer commentCount = 0;

    // 平均评分
    @Column(name = "rating_avg", precision = 3, scale = 2, nullable = false)
    private BigDecimal ratingAvg = BigDecimal.ZERO;

    // 综合热度分值（数据库计算列，Hibernate @Formula 自动填充，用于排序）
    // 公式：浏览量*2 + 收藏数*3 + 评论数*2
    @Formula("view_count * 2 + favorite_count * 3 + comment_count * 2")
    private Long popularityScore;

    // 发布时间
    @Column(name = "publish_time")
    private LocalDateTime publishTime;

    // 创建时间
    @CreationTimestamp
    @Column(name = "create_time", updatable = false)
    private LocalDateTime createTime;

    // 更新时间
    @UpdateTimestamp
    @Column(name = "update_time")
    private LocalDateTime updateTime;

    // 标签（多对多）
    @ManyToMany
    @JoinTable(
        name = "ph_prompt_tag",
        joinColumns = @JoinColumn(name = "prompt_id"),
        inverseJoinColumns = @JoinColumn(name = "tag_id")
    )
    private Set<Tag> tags = new HashSet<>();
    
    // 状态模式相关字段（不持久化到数据库）
    
    @jakarta.persistence.Transient
    private transient PromptState contextState; // 状态机上下文对象，Transient 不保存到数据库
    
    // 获取状态机上下文，根据当前 status 字符串初始化状态对象
    public PromptState getContextState() {
        if (contextState == null) {
            // 使用 switch 表达式创建对应的状态对象
            contextState = switch (this.status != null ? this.status.toUpperCase() : "DRAFT") {
                case "DRAFT" -> new DraftState();
                case "PENDING" -> new PendingState();
                case "PUBLISHED" -> new PublishedState();
                case "OFFLINE" -> new OfflineState();
                default -> throw new com.nuaa.ai_prompthub.exception.BusinessException("未知的 Prompt 状态: " + this.status);
            };
        }
        return contextState;
    }
}

