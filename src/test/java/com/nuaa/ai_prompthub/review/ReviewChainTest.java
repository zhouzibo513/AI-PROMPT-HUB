package com.nuaa.ai_prompthub.review;

import com.nuaa.ai_prompthub.entity.AppUser;
import com.nuaa.ai_prompthub.entity.Prompt;
import com.nuaa.ai_prompthub.proxy.AIService;
import com.nuaa.ai_prompthub.service.SensitiveWordService;
import com.nuaa.ai_prompthub.service.SystemConfigService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

// 审核责任链测试（责任链模式核心测试）
class ReviewChainTest {

    private SensitiveWordHandler sensitiveWordHandler;
    private ContentQualityHandler contentQualityHandler;
    private AIReviewHandler aiReviewHandler;
    private AdminReviewHandler adminReviewHandler;
    private ReviewChainFactory chainFactory;

    private Prompt validPrompt;
    private SystemConfigService mockSystemConfigService;

    @BeforeEach
    void setUp() {
        SensitiveWordService mockSensitiveWordService = mock(SensitiveWordService.class);
        when(mockSensitiveWordService.getEnabledWords()).thenReturn(
            List.of("赌博", "色情", "暴力", "毒品", "诈骗", "代写论文", "作弊工具", "黑客攻击"));
        sensitiveWordHandler = new SensitiveWordHandler(mockSensitiveWordService);

        // Mock SystemConfigService——ContentQualityHandler + AIReviewHandler 从它读配置
        mockSystemConfigService = mock(SystemConfigService.class);
        when(mockSystemConfigService.getConfigValue(anyString(), anyString()))
            .thenAnswer(invocation -> invocation.getArgument(1)); // 返回默认值（第二个参数）

        contentQualityHandler = new ContentQualityHandler(mockSystemConfigService);

        // 创建 Mock AIService，模拟 AI 审核始终返回"通过"
        AIService mockAIService = mock(AIService.class);
        when(mockAIService.chat(anyString(), anyString(), any()))
            .thenReturn("通过\n无\n4");
        aiReviewHandler = new AIReviewHandler(mockAIService, mockSystemConfigService);

        adminReviewHandler = new AdminReviewHandler();
        chainFactory = new ReviewChainFactory(
            sensitiveWordHandler, contentQualityHandler, aiReviewHandler, adminReviewHandler);

        // 创建一个通过所有审核的标准 Prompt
        validPrompt = new Prompt();
        validPrompt.setId(1L);
        validPrompt.setTitle("Spring Boot 单元测试最佳实践");
        validPrompt.setContent("本教程介绍如何使用 JUnit 5 和 Mockito 编写高质量的 Spring Boot 单元测试，包含正常场景和异常场景的覆盖。");

        AppUser author = new AppUser();
        author.setId(1L);
        author.setUsername("testuser");
        validPrompt.setAuthor(author);
    }

    // ===== 责任链整体测试 =====

    // 正常场景：内容合规，全链通过
    @Test
    void testChain_AllPass() {
        ReviewHandler chain = chainFactory.buildChain();
        ReviewResult result = chain.handle(validPrompt);

        assertTrue(result.isPassed());
        assertEquals("ADMIN_REVIEW", result.getStage());
    }

    // ===== 敏感词检测节点测试 =====

    // 标题包含敏感词 → 第一节点拒绝
    @Test
    void testSensitiveWord_InTitle_Rejected() {
        validPrompt.setTitle("赌博网站推荐");

        ReviewHandler chain = chainFactory.buildChain();
        ReviewResult result = chain.handle(validPrompt);

        assertFalse(result.isPassed());
        assertEquals("SENSITIVE_WORD_CHECK", result.getStage());
        assertTrue(result.getComment().contains("赌博"));
    }

    // 内容包含敏感词 → 第一节点拒绝
    @Test
    void testSensitiveWord_InContent_Rejected() {
        validPrompt.setContent("这是一个包含色情内容的测试 Prompt 正文部分");

        ReviewHandler chain = chainFactory.buildChain();
        ReviewResult result = chain.handle(validPrompt);

        assertFalse(result.isPassed());
        assertEquals("SENSITIVE_WORD_CHECK", result.getStage());
        assertTrue(result.getComment().contains("色情"));
    }

    // 不包含敏感词 → 第一节点通过
    @Test
    void testSensitiveWord_Clean_Passed() {
        ReviewResult result = sensitiveWordHandler.handle(validPrompt);

        assertTrue(result.isPassed());
    }

    // ===== 内容质量节点测试 =====

    // 标题过短 → 第二节点拒绝
    @Test
    void testContentQuality_TitleTooShort_Rejected() {
        validPrompt.setTitle("测试");

        ReviewHandler chain = chainFactory.buildChain();
        ReviewResult result = chain.handle(validPrompt);

        assertFalse(result.isPassed());
        assertEquals("CONTENT_QUALITY_CHECK", result.getStage());
        assertTrue(result.getComment().contains("标题过短"));
    }

    // 内容过短 → 第二节点拒绝
    @Test
    void testContentQuality_ContentTooShort_Rejected() {
        validPrompt.setContent("太短了");

        ReviewHandler chain = chainFactory.buildChain();
        ReviewResult result = chain.handle(validPrompt);

        assertFalse(result.isPassed());
        assertEquals("CONTENT_QUALITY_CHECK", result.getStage());
        assertTrue(result.getComment().contains("内容过短"));
    }

    // 内容为纯空白 → 第二节点拒绝
    @Test
    void testContentQuality_BlankContent_Rejected() {
        validPrompt.setContent("                              ");

        ReviewHandler chain = chainFactory.buildChain();
        ReviewResult result = chain.handle(validPrompt);

        assertFalse(result.isPassed());
        assertEquals("CONTENT_QUALITY_CHECK", result.getStage());
    }

    // 内容合规 → 第二节点通过
    @Test
    void testContentQuality_ValidContent_Passed() {
        ReviewResult result = contentQualityHandler.handle(validPrompt);

        assertTrue(result.isPassed());
    }

    // ===== 管理员终审节点测试 =====

    // 终审节点始终通过（等待人工确认）
    @Test
    void testAdminReview_AlwaysPass() {
        ReviewResult result = adminReviewHandler.handle(validPrompt);

        assertTrue(result.isPassed());
        assertEquals("ADMIN_REVIEW", result.getStage());
    }

    // ===== 链式传递验证 =====

    // 敏感词拒绝后不会传递到后续节点
    @Test
    void testChain_StopAtFirstRejection() {
        validPrompt.setTitle("暴力内容测试标题足够长");
        validPrompt.setContent("包含暴力关键词的合规长度的正文内容，至少要有二十个字符以上才行");

        ReviewHandler chain = chainFactory.buildChain();
        ReviewResult result = chain.handle(validPrompt);

        assertFalse(result.isPassed());
        // 确认停留在第一节点
        assertEquals("SENSITIVE_WORD_CHECK", result.getStage());
    }

    // 敏感词通过但质量不达标 → 停在第二节点
    @Test
    void testChain_StopAtSecondRejection() {
        validPrompt.setTitle("好");  // 标题过短

        ReviewHandler chain = chainFactory.buildChain();
        ReviewResult result = chain.handle(validPrompt);

        assertFalse(result.isPassed());
        assertEquals("CONTENT_QUALITY_CHECK", result.getStage());
    }

    // ===== AI 智能审核节点测试 =====

    // AI 审核通过 → 返回通过结果
    @Test
    void testAIReview_Passed() {
        ReviewResult result = aiReviewHandler.handle(validPrompt);

        assertTrue(result.isPassed());
        assertEquals("AI_REVIEW", result.getStage());
    }

    // AI 审核拒绝 → 返回拒绝结果并给出原因
    @Test
    void testAIReview_Rejected() {
        // 创建一个独立的 AIReviewHandler，模拟 AI 拒绝场景
        AIService rejectingAI = mock(AIService.class);
        when(rejectingAI.chat(anyString(), anyString(), any()))
            .thenReturn("不通过\n内容存在诱导 AI 绕过安全限制的风险\n2");
        AIReviewHandler rejectingHandler = new AIReviewHandler(rejectingAI, mockSystemConfigService);

        ReviewResult result = rejectingHandler.handle(validPrompt);

        assertFalse(result.isPassed());
        assertEquals("AI_REVIEW", result.getStage());
        assertTrue(result.getComment().contains("不通过"));
    }

    // AI 返回空响应 → 降级为通过（避免 AI 故障阻塞审核流程）
    @Test
    void testAIReview_EmptyResponse_GracefulDegradation() {
        AIService emptyAI = mock(AIService.class);
        when(emptyAI.chat(anyString(), anyString(), any())).thenReturn("");
        AIReviewHandler degradingHandler = new AIReviewHandler(emptyAI, mockSystemConfigService);

        ReviewResult result = degradingHandler.handle(validPrompt);

        assertTrue(result.isPassed());
        assertEquals("AI_REVIEW", result.getStage());
    }

    // AI 调用异常 → 降级为通过
    @Test
    void testAIReview_Exception_GracefulDegradation() {
        AIService errorAI = mock(AIService.class);
        when(errorAI.chat(anyString(), anyString(), any()))
            .thenThrow(new RuntimeException("网络异常"));
        AIReviewHandler degradingHandler = new AIReviewHandler(errorAI, mockSystemConfigService);

        ReviewResult result = degradingHandler.handle(validPrompt);

        assertTrue(result.isPassed());
        assertEquals("AI_REVIEW", result.getStage());
    }

    // 链式传递：AI 审核拒绝后不会传递到管理员终审节点
    @Test
    void testChain_StopAtAIRejection() {
        // 创建拒绝型 AI 的链
        AIService rejectingAI = mock(AIService.class);
        when(rejectingAI.chat(anyString(), anyString(), any()))
            .thenReturn("不通过\n内容质量过低，无实际参考价值\n1");
        AIReviewHandler rejectingHandler = new AIReviewHandler(rejectingAI, mockSystemConfigService);

        // 手动组装链：敏感词 → 内容质量 → 拒绝型 AI → 管理员
        ReviewHandler chain = sensitiveWordHandler;
        chain.setNext(contentQualityHandler)
             .setNext(rejectingHandler)
             .setNext(adminReviewHandler);

        ReviewResult result = chain.handle(validPrompt);

        assertFalse(result.isPassed());
        assertEquals("AI_REVIEW", result.getStage());
        assertTrue(result.getComment().contains("不通过"));
    }

    // ===== ReviewResult 静态工厂方法测试 =====

    @Test
    void testReviewResult_Pass() {
        ReviewResult result = ReviewResult.pass("TEST_STAGE");

        assertTrue(result.isPassed());
        assertEquals("TEST_STAGE", result.getStage());
        assertNull(result.getComment());
    }

    @Test
    void testReviewResult_Reject() {
        ReviewResult result = ReviewResult.reject("TEST_STAGE", "拒绝原因");

        assertFalse(result.isPassed());
        assertEquals("TEST_STAGE", result.getStage());
        assertEquals("拒绝原因", result.getComment());
    }
}
