package com.nuaa.ai_prompthub.service.impl;

import com.nuaa.ai_prompthub.dto.PromptCreateDTO;
import com.nuaa.ai_prompthub.dto.PromptUpdateDTO;
import com.nuaa.ai_prompthub.pipeline.PromptDetailPipeline;
import com.nuaa.ai_prompthub.entity.AppUser;
import com.nuaa.ai_prompthub.entity.Category;
import com.nuaa.ai_prompthub.entity.Prompt;
import com.nuaa.ai_prompthub.exception.BusinessException;
import com.nuaa.ai_prompthub.repository.AppUserRepository;
import com.nuaa.ai_prompthub.repository.CategoryRepository;
import com.nuaa.ai_prompthub.repository.PromptRepository;
import com.nuaa.ai_prompthub.repository.PromptReviewRepository;
import com.nuaa.ai_prompthub.repository.TagRepository;
import com.nuaa.ai_prompthub.review.ReviewChainFactory;
import com.nuaa.ai_prompthub.strategy.LatestStrategy;
import com.nuaa.ai_prompthub.strategy.SortStrategyFactory;
import com.nuaa.ai_prompthub.template.OfflineOperation;
import com.nuaa.ai_prompthub.template.PublishOperation;
import com.nuaa.ai_prompthub.template.RejectOperation;
import com.nuaa.ai_prompthub.template.RevertToDraftOperation;
import com.nuaa.ai_prompthub.template.SubmitReviewOperation;
import com.nuaa.ai_prompthub.vo.PromptVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

// Prompt 服务实现类测试
class PromptServiceImplTest {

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

    @Mock
    private SortStrategyFactory sortStrategyFactory;

    @InjectMocks
    private PromptServiceImpl promptService;

    private AppUser testUser;
    private Category testCategory;
    private Prompt testPrompt;

    // 初始化测试数据
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        // 创建测试用户
        testUser = new AppUser();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setRole("ROLE_USER");

        // 创建测试分类
        testCategory = new Category();
        testCategory.setId(1L);
        testCategory.setName("编程");

        // 创建测试 Prompt
        testPrompt = new Prompt();
        testPrompt.setId(1L);
        testPrompt.setTitle("测试 Prompt");
        testPrompt.setContent("这是测试内容");
        testPrompt.setSummary("测试摘要");
        testPrompt.setPromptType("CUSTOM");
        testPrompt.setStatus("DRAFT");
        testPrompt.setAuthor(testUser);
        testPrompt.setCategory(testCategory);
        testPrompt.setViewCount(0);
        testPrompt.setFavoriteCount(0);
        testPrompt.setCommentCount(0);
        testPrompt.setIsDeleted(false);
    }

    // 正常场景：成功创建 Prompt
    @Test
    void testCreatePrompt_Success() {
        // 准备测试数据
        PromptCreateDTO dto = new PromptCreateDTO();
        dto.setTitle("新 Prompt");
        dto.setContent("新内容");
        dto.setCategoryId(1L);

        when(userRepository.findById(1L)).thenReturn(Optional.of(testUser));
        when(categoryRepository.findById(1L)).thenReturn(Optional.of(testCategory));
        when(promptRepository.save(any(Prompt.class))).thenReturn(testPrompt);

        // 执行测试
        PromptVO result = promptService.createPrompt(dto, 1L);

        // 验证结果
        assertNotNull(result);
        assertEquals("测试 Prompt", result.getTitle());
        verify(promptRepository, times(1)).save(any(Prompt.class));
    }

    // 异常场景：用户不存在时创建 Prompt
    @Test
    void testCreatePrompt_UserNotFound() {
        PromptCreateDTO dto = new PromptCreateDTO();
        dto.setTitle("新 Prompt");
        dto.setContent("新内容");

        when(userRepository.findById(999L)).thenReturn(Optional.empty());

        // 执行测试并验证异常
        assertThrows(BusinessException.class, () -> {
            promptService.createPrompt(dto, 999L);
        });
    }

    // 正常场景：根据 ID 查询已发布的 Prompt
    @Test
    void testGetPromptById_Success() {
        testPrompt.setStatus("PUBLISHED");
        when(promptRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testPrompt));

        // 传入作者本人 ID 查询
        PromptVO result = promptService.getPromptById(1L, 1L);

        assertNotNull(result);
        assertEquals("测试 Prompt", result.getTitle());
        // 验证浏览量增加了（已发布状态才计数）
        assertEquals(1, testPrompt.getViewCount());
    }

    // 正常场景：作者本人查看自己的草稿 Prompt
    @Test
    void testGetPromptById_AuthorViewDraft() {
        testPrompt.setStatus("DRAFT");
        when(promptRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testPrompt));

        // 作者本人查看自己的草稿，不应抛出异常
        PromptVO result = promptService.getPromptById(1L, 1L);
        assertNotNull(result);
        assertEquals("DRAFT", result.getStatus());
        // 草稿状态浏览量不增加
        assertEquals(0, testPrompt.getViewCount());
    }

    // 异常场景：非作者查看未发布的 Prompt（草稿状态不允许非作者查看）
    @Test
    void testGetPromptById_NotPublished_NonAuthor() {
        testPrompt.setStatus("DRAFT");
        when(promptRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testPrompt));

        // 另一个用户（id=2）且角色为普通用户
        AppUser otherUser = new AppUser();
        otherUser.setId(2L);
        otherUser.setRole("ROLE_USER");
        when(userRepository.findById(2L)).thenReturn(Optional.of(otherUser));

        assertThrows(BusinessException.class, () -> {
            promptService.getPromptById(1L, 2L);
        });
    }

    // 正常场景：管理员查看未发布的 Prompt
    @Test
    void testGetPromptById_AdminViewDraft() {
        testPrompt.setStatus("DRAFT");
        when(promptRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testPrompt));

        // 管理员用户（id=2）
        AppUser adminUser = new AppUser();
        adminUser.setId(2L);
        adminUser.setRole("ROLE_ADMIN");
        when(userRepository.findById(2L)).thenReturn(Optional.of(adminUser));

        PromptVO result = promptService.getPromptById(1L, 2L);
        assertNotNull(result);
        assertEquals("DRAFT", result.getStatus());
    }

    // 异常场景：查询不存在的 Prompt
    @Test
    void testGetPromptById_NotFound() {
        when(promptRepository.findByIdAndIsDeletedFalse(999L)).thenReturn(Optional.empty());

        assertThrows(BusinessException.class, () -> {
            promptService.getPromptById(999L, 1L);
        });
    }

    // 正常场景：分页查询已发布 Prompt 列表
    @Test
    void testListPrompts_Success() {
        testPrompt.setStatus("PUBLISHED");
        List<Prompt> prompts = new ArrayList<>();
        prompts.add(testPrompt);
        Page<Prompt> page = new PageImpl<>(prompts, PageRequest.of(0, 10), 1);

        when(sortStrategyFactory.getStrategy(null)).thenReturn(new LatestStrategy());
        when(promptRepository.findByStatusAndIsDeletedFalse(eq("PUBLISHED"), any())).thenReturn(page);

        Page<PromptVO> result = promptService.listPrompts(null, null, null, 0, 10);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
    }

    // 正常场景：更新 Prompt
    @Test
    void testUpdatePrompt_Success() {
        PromptUpdateDTO dto = new PromptUpdateDTO();
        dto.setTitle("更新后的标题");

        when(promptRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testPrompt));
        when(promptRepository.save(any(Prompt.class))).thenReturn(testPrompt);

        PromptVO result = promptService.updatePrompt(1L, dto, 1L);

        assertNotNull(result);
        verify(promptRepository, times(1)).save(any(Prompt.class));
    }

    // 异常场景：无权编辑他人的 Prompt
    @Test
    void testUpdatePrompt_NoPermission() {
        PromptUpdateDTO dto = new PromptUpdateDTO();
        dto.setTitle("更新后的标题");

        when(promptRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testPrompt));

        // 使用不同的用户ID尝试编辑
        assertThrows(BusinessException.class, () -> {
            promptService.updatePrompt(1L, dto, 999L);
        });
    }

    // 正常场景：删除 Prompt（逻辑删除）
    @Test
    void testDeletePrompt_Success() {
        when(promptRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testPrompt));

        promptService.deletePrompt(1L, 1L);

        assertTrue(testPrompt.getIsDeleted());
        verify(promptRepository, times(1)).save(testPrompt);
    }

    // 异常场景：无权删除他人的 Prompt
    @Test
    void testDeletePrompt_NoPermission() {
        when(promptRepository.findByIdAndIsDeletedFalse(1L)).thenReturn(Optional.of(testPrompt));

        assertThrows(BusinessException.class, () -> {
            promptService.deletePrompt(1L, 999L);
        });
    }

    // 正常场景：查询用户的 Prompt 列表
    @Test
    void testListUserPrompts_Success() {
        List<Prompt> prompts = new ArrayList<>();
        prompts.add(testPrompt);
        Page<Prompt> page = new PageImpl<>(prompts, PageRequest.of(0, 10), 1);

        when(promptRepository.findByAuthor_IdAndIsDeletedFalse(eq(1L), any())).thenReturn(page);

        Page<PromptVO> result = promptService.listUserPrompts(1L, 0, 10);

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
    }
}
