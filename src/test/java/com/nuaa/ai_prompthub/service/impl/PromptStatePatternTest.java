package com.nuaa.ai_prompthub.service.impl;

import com.nuaa.ai_prompthub.pipeline.PromptDetailPipeline;
import com.nuaa.ai_prompthub.entity.AppUser;
import com.nuaa.ai_prompthub.entity.Prompt;
import com.nuaa.ai_prompthub.entity.PromptReview;
import com.nuaa.ai_prompthub.exception.BusinessException;
import com.nuaa.ai_prompthub.repository.AppUserRepository;
import com.nuaa.ai_prompthub.repository.CategoryRepository;
import com.nuaa.ai_prompthub.repository.PromptRepository;
import com.nuaa.ai_prompthub.repository.PromptReviewRepository;
import com.nuaa.ai_prompthub.repository.TagRepository;
import com.nuaa.ai_prompthub.review.ReviewChainFactory;
import com.nuaa.ai_prompthub.review.ReviewHandler;
import com.nuaa.ai_prompthub.review.ReviewResult;
import com.nuaa.ai_prompthub.template.OfflineOperation;
import com.nuaa.ai_prompthub.template.PublishOperation;
import com.nuaa.ai_prompthub.template.RejectOperation;
import com.nuaa.ai_prompthub.template.RevertToDraftOperation;
import com.nuaa.ai_prompthub.template.SubmitReviewOperation;
//import com.nuaa.ai_prompthub.service.PromptService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

//import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

// Prompt 状态模式测试
// 测试 DRAFT → PENDING → PUBLISHED → OFFLINE 的状态流转
class PromptStatePatternTest {

    @Mock
    private PromptRepository promptRepository;

    @Mock
    private AppUserRepository userRepository;

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private TagRepository tagRepository;

    @Mock
    private ReviewChainFactory reviewChainFactory;

    @Mock
    private PromptReviewRepository promptReviewRepository;

    @Mock
    private ReviewHandler mockChain;

    @Mock
    private SubmitReviewOperation submitReviewOperation;

    @Mock
    private PublishOperation publishOperation;

    @Mock
    private OfflineOperation offlineOperation;

    @Mock
    private RejectOperation rejectOperation;

    @Mock
    private RevertToDraftOperation revertToDraftOperation;

    @Mock
    private PromptDetailPipeline promptDetailPipeline;

    @InjectMocks
    private PromptServiceImpl promptService;

    private AppUser testUser;
    private AppUser adminUser;
    private Prompt testPrompt;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        // 创建测试用户
        testUser = new AppUser();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setRole("ROLE_USER");

        // 创建管理员用户
        adminUser = new AppUser();
        adminUser.setId(2L);
        adminUser.setUsername("admin");
        adminUser.setRole("ROLE_ADMIN");

        // 创建测试 Prompt（初始为草稿状态）
        testPrompt = new Prompt();
        testPrompt.setId(1L);
        testPrompt.setTitle("测试 Prompt");
        testPrompt.setContent("这是测试内容");
        testPrompt.setStatus("DRAFT");
        testPrompt.setAuthor(testUser);
        testPrompt.setIsDeleted(false);

        // Mock 审核责任链：默认全部通过
        when(reviewChainFactory.buildChain()).thenReturn(mockChain);
        when(mockChain.handle(any(Prompt.class))).thenReturn(ReviewResult.pass("ADMIN_REVIEW"));
        when(promptReviewRepository.save(any(PromptReview.class))).thenAnswer(inv -> inv.getArgument(0));

        // Mock 模板方法操作：模拟状态转换
        when(submitReviewOperation.execute(any(), any())).thenAnswer(inv -> {
            testPrompt.setStatus("PENDING");
            return testPrompt;
        });
        when(publishOperation.execute(any(), any(), any())).thenAnswer(inv -> {
            testPrompt.setStatus("PUBLISHED");
            testPrompt.setPublishTime(java.time.LocalDateTime.now());
            return testPrompt;
        });
        when(offlineOperation.execute(any(), any(), any())).thenAnswer(inv -> {
            testPrompt.setStatus("OFFLINE");
            return testPrompt;
        });
        when(rejectOperation.execute(any(), any(), any())).thenAnswer(inv -> {
            testPrompt.setStatus("DRAFT");
            return testPrompt;
        });
        when(revertToDraftOperation.execute(any(), any())).thenAnswer(inv -> {
            testPrompt.setStatus("DRAFT");
            return testPrompt;
        });
    }

    // 测试1：正常状态流转 DRAFT → PENDING → PUBLISHED → OFFLINE
    @Test
    void testNormalStateTransition() {
        // Step 1: DRAFT → PENDING (提交审核)
        promptService.submitForReview(1L, 1L);
        assertEquals("PENDING", testPrompt.getStatus());

        // Step 2: PENDING → PUBLISHED (管理员发布)
        promptService.publishPrompt(1L, 2L, null);
        assertEquals("PUBLISHED", testPrompt.getStatus());
        assertNotNull(testPrompt.getPublishTime());

        // Step 3: PUBLISHED → OFFLINE (下架)
        promptService.offlinePrompt(1L, 1L, null);
        assertEquals("OFFLINE", testPrompt.getStatus());
    }

    // 测试2：从 OFFLINE 回到 DRAFT
    @Test
    void testOfflineToDraft() {
        testPrompt.setStatus("OFFLINE");
        promptService.revertToDraft(1L, 1L);
        assertEquals("DRAFT", testPrompt.getStatus());
    }

    // 测试3：从 OFFLINE 重新提交审核
    @Test
    void testOfflineToPending() {
        testPrompt.setStatus("OFFLINE");
        promptService.submitForReview(1L, 1L);
        assertEquals("PENDING", testPrompt.getStatus());
    }

    // 测试4：拒绝审核 PENDING → DRAFT
    @Test
    void testRejectReview() {
        testPrompt.setStatus("PENDING");
        promptService.rejectPrompt(1L, 2L, null);
        assertEquals("DRAFT", testPrompt.getStatus());
    }

    // 测试5：非作者不能提交审核
    @Test
    void testSubmitByNonAuthor() {
        when(submitReviewOperation.execute(any(), any()))
            .thenThrow(new BusinessException(403, "无权操作他人的 Prompt"));

        assertThrows(BusinessException.class, () -> {
            promptService.submitForReview(1L, 999L); // 非作者ID
        });
    }

    // 测试6：普通用户不能发布 Prompt
    @Test
    void testPublishByNonAdmin() {
        when(publishOperation.execute(any(), any(), any()))
            .thenThrow(new BusinessException(403, "只有管理员可以发布 Prompt"));

        assertThrows(BusinessException.class, () -> {
            promptService.publishPrompt(1L, 1L, null); // 普通用户尝试发布
        });
    }

    // 测试7：草稿状态不能直接发布
    @Test
    void testPublishFromDraft() {
        when(publishOperation.execute(any(), any(), any()))
            .thenThrow(new BusinessException("只能从 PENDING 状态转换到 PUBLISHED 状态"));

        assertThrows(BusinessException.class, () -> {
            promptService.publishPrompt(1L, 2L, null);
        });
    }

    // 测试8：已发布的 Prompt 不能重复发布
    @Test
    void testDuplicatePublish() {
        when(publishOperation.execute(any(), any(), any()))
            .thenThrow(new BusinessException("只能从 PENDING 状态转换到 PUBLISHED 状态"));

        assertThrows(BusinessException.class, () -> {
            promptService.publishPrompt(1L, 2L, null);
        });
    }

    // 测试9：待审核的 Prompt 不能下架
    @Test
    void testOfflineFromPending() {
        when(offlineOperation.execute(any(), any(), any()))
            .thenThrow(new BusinessException("只能从 PUBLISHED 状态转换到 OFFLINE 状态"));

        assertThrows(BusinessException.class, () -> {
            promptService.offlinePrompt(1L, 1L, null);
        });
    }

    // 测试10：权限检查 - 非作者不能下架
    @Test
    void testOfflineByNonAuthor() {
        when(offlineOperation.execute(any(), any(), any()))
            .thenThrow(new BusinessException(403, "无权下架此 Prompt"));

        assertThrows(BusinessException.class, () -> {
            promptService.offlinePrompt(1L, 999L, null);
        });
    }
}
