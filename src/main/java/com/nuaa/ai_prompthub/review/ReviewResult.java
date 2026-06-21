package com.nuaa.ai_prompthub.review;

// 审核结果（责任链模式 —— 传递结果对象）
// 责任：封装单个审核节点的处理结果，供责任链传递和最终决策使用。
public class ReviewResult {

    private final boolean passed;
    private final String stage;
    private final String comment;

    private ReviewResult(boolean passed, String stage, String comment) {
        this.passed = passed;
        this.stage = stage;
        this.comment = comment;
    }

    // 审核通过
    public static ReviewResult pass(String stage) {
        return new ReviewResult(true, stage, null);
    }

    // 审核拒绝
    public static ReviewResult reject(String stage, String comment) {
        return new ReviewResult(false, stage, comment);
    }

    public boolean isPassed() {
        return passed;
    }

    public String getStage() {
        return stage;
    }

    public String getComment() {
        return comment;
    }
}
