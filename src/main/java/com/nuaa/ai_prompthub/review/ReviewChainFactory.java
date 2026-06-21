package com.nuaa.ai_prompthub.review;

import org.springframework.stereotype.Component;

// 审核链工厂（责任链模式 —— 链的组装者）
// 责任：将各审核节点按顺序组装成责任链，供服务层调用。
// 链序：敏感词检测 → 内容质量检测 → AI 智能审核 → 管理员终审
@Component
public class ReviewChainFactory {

    private final SensitiveWordHandler sensitiveWordHandler;
    private final ContentQualityHandler contentQualityHandler;
    private final AIReviewHandler aiReviewHandler;
    private final AdminReviewHandler adminReviewHandler;

    public ReviewChainFactory(SensitiveWordHandler sensitiveWordHandler,
                              ContentQualityHandler contentQualityHandler,
                              AIReviewHandler aiReviewHandler,
                              AdminReviewHandler adminReviewHandler) {
        this.sensitiveWordHandler = sensitiveWordHandler;
        this.contentQualityHandler = contentQualityHandler;
        this.aiReviewHandler = aiReviewHandler;
        this.adminReviewHandler = adminReviewHandler;
    }

    // 构建并返回审核链的头节点
    public ReviewHandler buildChain() {
        sensitiveWordHandler
            .setNext(contentQualityHandler)
            .setNext(aiReviewHandler)
            .setNext(adminReviewHandler);
        return sensitiveWordHandler;
    }
}
