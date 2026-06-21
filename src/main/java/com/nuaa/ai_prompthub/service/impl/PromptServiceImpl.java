package com.nuaa.ai_prompthub.service.impl;

import com.nuaa.ai_prompthub.dto.PromptCreateDTO;
import com.nuaa.ai_prompthub.dto.PromptUpdateDTO;
import com.nuaa.ai_prompthub.pipeline.PromptDetailPipeline;
import com.nuaa.ai_prompthub.entity.AppUser;
import com.nuaa.ai_prompthub.entity.Category;
import com.nuaa.ai_prompthub.entity.Prompt;
import com.nuaa.ai_prompthub.entity.PromptReview;
import com.nuaa.ai_prompthub.entity.Tag;
import com.nuaa.ai_prompthub.exception.BusinessException;
import com.nuaa.ai_prompthub.repository.AppUserRepository;
import com.nuaa.ai_prompthub.repository.CategoryRepository;
import com.nuaa.ai_prompthub.repository.PromptRepository;
import com.nuaa.ai_prompthub.repository.PromptReviewRepository;
import com.nuaa.ai_prompthub.repository.TagRepository;
import com.nuaa.ai_prompthub.review.ReviewChainFactory;
import com.nuaa.ai_prompthub.review.ReviewHandler;
import com.nuaa.ai_prompthub.review.ReviewResult;
import com.nuaa.ai_prompthub.service.PromptCrudService;
import com.nuaa.ai_prompthub.service.PromptQueryService;
import com.nuaa.ai_prompthub.service.PromptService;
import com.nuaa.ai_prompthub.strategy.SortStrategy;
import com.nuaa.ai_prompthub.strategy.SortStrategyFactory;
import com.nuaa.ai_prompthub.template.OfflineOperation;
import com.nuaa.ai_prompthub.template.PublishOperation;
import com.nuaa.ai_prompthub.template.RejectOperation;
import com.nuaa.ai_prompthub.template.RevertToDraftOperation;
import com.nuaa.ai_prompthub.template.SubmitReviewOperation;
import com.nuaa.ai_prompthub.vo.PromptVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

//import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
//import java.util.stream.Collectors;

// Prompt 服务实现类（同时实现外观模式的子系统接口）
@Service
@Transactional
@Slf4j
public class PromptServiceImpl implements PromptService, PromptCrudService, PromptQueryService {

    private final PromptRepository promptRepository;
    private final AppUserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final TagRepository tagRepository;
    private final ReviewChainFactory reviewChainFactory;
    private final PromptReviewRepository promptReviewRepository;
    private final PromptDetailPipeline promptDetailPipeline;

    // 策略模式：排序策略工厂（持有所有策略的引用）
    private final SortStrategyFactory sortStrategyFactory;

    // 模板方法模式：5 种状态操作模板
    private final SubmitReviewOperation submitReviewOperation;
    private final PublishOperation publishOperation;
    private final OfflineOperation offlineOperation;
    private final RejectOperation rejectOperation;
    private final RevertToDraftOperation revertToDraftOperation;

    public PromptServiceImpl(
        PromptRepository promptRepository,
        AppUserRepository userRepository,
        CategoryRepository categoryRepository,
        TagRepository tagRepository,
        ReviewChainFactory reviewChainFactory,
        PromptReviewRepository promptReviewRepository,
        SortStrategyFactory sortStrategyFactory,
        SubmitReviewOperation submitReviewOperation,
        PublishOperation publishOperation,
        OfflineOperation offlineOperation,
        RejectOperation rejectOperation,
        RevertToDraftOperation revertToDraftOperation,
        PromptDetailPipeline promptDetailPipeline) {
        this.promptRepository = promptRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.tagRepository = tagRepository;
        this.reviewChainFactory = reviewChainFactory;
        this.promptReviewRepository = promptReviewRepository;
        this.sortStrategyFactory = sortStrategyFactory;
        this.submitReviewOperation = submitReviewOperation;
        this.publishOperation = publishOperation;
        this.offlineOperation = offlineOperation;
        this.rejectOperation = rejectOperation;
        this.revertToDraftOperation = revertToDraftOperation;
        this.promptDetailPipeline = promptDetailPipeline;
    }

    // 创建 Prompt
    @Override
    public PromptVO createPrompt(PromptCreateDTO dto, Long authorId) {
        // 查询作者
        AppUser author = userRepository.findById(authorId)
            .orElseThrow(() -> new BusinessException("用户不存在"));

        // 创建 Prompt 实体
        Prompt prompt = new Prompt();
        prompt.setTitle(dto.getTitle());
        prompt.setContent(dto.getContent());
        prompt.setSummary(dto.getSummary());
        prompt.setPromptType(dto.getPromptType() != null ? dto.getPromptType() : "CUSTOM");
        prompt.setStatus("DRAFT"); // 默认草稿状态
        prompt.setAuthor(author);

        // 设置分类（如果提供）
        if (dto.getCategoryId() != null) {
            Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new BusinessException("分类不存在"));
            prompt.setCategory(category);
        }

        // 设置标签（支持 tagNames 自由输入 + tagIds 选择）
        Set<Tag> tags = resolveTags(dto.getTagIds(), dto.getTagNames());
        if (!tags.isEmpty()) {
            prompt.setTags(tags);
        }

        // 保存
        Prompt saved = promptRepository.save(prompt);

        // 转换为 VO 返回
        return convertToVO(saved);
    }

    // 根据 ID 查询 Prompt 详情（作者和管理员可查看非发布状态的 Prompt）
    @Override
    @Transactional
    public PromptVO getPromptById(Long id, Long currentUserId) {
        Prompt prompt = promptRepository.findByIdAndIsDeletedFalse(id)
            .orElseThrow(() -> new BusinessException("Prompt 不存在或已删除"));

        // 状态检查：非发布状态只允许作者本人或管理员查看
        if (!"PUBLISHED".equals(prompt.getStatus())) {
            boolean isAuthor = prompt.getAuthor() != null && prompt.getAuthor().getId().equals(currentUserId);
            boolean isAdmin = "ROLE_ADMIN".equals(getCurrentUserRole(currentUserId));
            if (!isAuthor && !isAdmin) {
                throw new BusinessException("该提示词尚未发布，无法查看");
            }
        }

        // 原子增加浏览量（仅已发布状态增加浏览计数，避免并发丢失）
        if ("PUBLISHED".equals(prompt.getStatus())) {
            promptRepository.incrementViewCount(id);
            prompt.setViewCount(prompt.getViewCount() + 1); // 更新内存中的值用于返回VO
        }

        return convertToVO(prompt);
    }

    // 根据 ID 查询 Prompt 增强详情（Pipeline 模式，作者和管理员可查看非发布状态的 Prompt）
    @Override
    @Transactional(readOnly = true)
    public PromptVO getPromptDetail(Long id, Long currentUserId) {
        PromptVO vo = getPromptById(id, currentUserId);

        // 设置描述字段（从 summary 映射）
        vo.setDescription(vo.getSummary() != null ? vo.getSummary() : "");

        // Pipeline 模式：Markdown渲染 → 字数统计 → 关键词提取 → 内容预览
        promptDetailPipeline.execute(vo);

        log.info("Pipeline 模式：Prompt ID={} 增强完成，增强属性数={}", id,
                vo.getEnhancements() != null ? vo.getEnhancements().size() : 0);
        return vo;
    }

    // 分页查询 Prompt 列表（支持分类筛选、关键词搜索和排序）
    // 公共广场只展示已发布（PUBLISHED）状态的提示词
    // 策略模式：排序通过策略提供的 Sort 对象下推到数据库层执行，保证全局排序正确
    @Override
    @Transactional(readOnly = true)
    public Page<PromptVO> listPrompts(Long categoryId, String keyword, String sortBy, int page, int size) {
        // 策略模式：从工厂获取策略，策略返回 Sort 对象用于数据库层排序
        SortStrategy strategy = sortStrategyFactory.getStrategy(sortBy);
        Pageable pageable = PageRequest.of(page, size, strategy.getSort());
        log.info("策略模式：使用 [{}] 排序策略，Sort={}", strategy.getStrategyName(), strategy.getSort());

        final String PUBLISHED = "PUBLISHED";
        Page<Prompt> prompts;

        if (categoryId != null) {
            // 按分类 + 状态查询（排序由 Pageable 中的 Sort 在数据库层执行）
            prompts = promptRepository.findByStatusAndCategory_IdAndIsDeletedFalse(PUBLISHED, categoryId, pageable);
        } else if (keyword != null && !keyword.trim().isEmpty()) {
            // 按关键词 + 状态搜索（标题）
            prompts = promptRepository.findByStatusAndTitleContainingIgnoreCaseAndIsDeletedFalse(PUBLISHED, keyword, pageable);
        } else {
            // 查询所有已发布且未删除的 Prompt
            prompts = promptRepository.findByStatusAndIsDeletedFalse(PUBLISHED, pageable);
        }

        return prompts.map(this::convertToVO);
    }

    // 更新 Prompt
    @Override
    public PromptVO updatePrompt(Long id, PromptUpdateDTO dto, Long currentUserId) {
        // 查询 Prompt
        Prompt prompt = promptRepository.findByIdAndIsDeletedFalse(id)
            .orElseThrow(() -> new BusinessException("Prompt 不存在或已删除"));

        // 权限检查：只有作者可以编辑
        if (prompt.getAuthor() == null || !prompt.getAuthor().getId().equals(currentUserId)) {
            throw new BusinessException(403, "无权编辑他人的 Prompt");
        }

        // 更新字段（只更新提供的字段）
        if (dto.getTitle() != null) {
            prompt.setTitle(dto.getTitle());
        }
        if (dto.getContent() != null) {
            prompt.setContent(dto.getContent());
        }
        if (dto.getSummary() != null) {
            prompt.setSummary(dto.getSummary());
        }
        if (dto.getCategoryId() != null) {
            Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new BusinessException("分类不存在"));
            prompt.setCategory(category);
        }
        if (dto.getTagIds() != null || dto.getTagNames() != null) {
            Set<Tag> tags = resolveTags(dto.getTagIds(), dto.getTagNames());
            prompt.setTags(tags);
        }

        // 保存
        Prompt updated = promptRepository.save(prompt);

        return convertToVO(updated);
    }

    // 删除 Prompt（逻辑删除）
    @Override
    public void deletePrompt(Long id, Long currentUserId) {
        // 查询 Prompt
        Prompt prompt = promptRepository.findByIdAndIsDeletedFalse(id)
            .orElseThrow(() -> new BusinessException("Prompt 不存在或已删除"));

        // 权限检查：只有作者或管理员可以删除
        boolean isAuthor = prompt.getAuthor() != null && prompt.getAuthor().getId().equals(currentUserId);
        boolean isAdmin = "ROLE_ADMIN".equals(getCurrentUserRole(currentUserId));

        if (!isAuthor && !isAdmin) {
            throw new BusinessException(403, "无权删除此 Prompt");
        }

        // 逻辑删除
        prompt.setIsDeleted(true);
        promptRepository.save(prompt);
    }

    // 查询用户的 Prompt 列表
    @Override
    @Transactional(readOnly = true)
    public Page<PromptVO> listUserPrompts(Long userId, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Prompt> prompts = promptRepository.findByAuthor_IdAndIsDeletedFalse(userId, pageable);
        return prompts.map(this::convertToVO);
    }

    // 管理员查询所有 Prompt 列表（支持按状态过滤）
    @Override
    @Transactional(readOnly = true)
    public Page<PromptVO> adminListPrompts(String status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size);
        Page<Prompt> prompts;
        if (status != null && !status.trim().isEmpty()) {
            prompts = promptRepository.findByStatusAndIsDeletedFalse(status, pageable);
        } else {
            prompts = promptRepository.findByIsDeletedFalse(pageable);
        }
        return prompts.map(this::convertToVO);
    }
    
    // 状态管理相关方法（状态模式）
    
    // 提交审核：DRAFT → PENDING（模板方法模式：委托给 SubmitReviewOperation）
    @Override
    public void submitForReview(Long promptId, Long currentUserId) {
        submitReviewOperation.execute(promptId, currentUserId);
    }
    
    // 发布 Prompt：PENDING → PUBLISHED（模板方法模式：委托给 PublishOperation）
    @Override
    public void publishPrompt(Long promptId, Long currentUserId, String comment) {
        publishOperation.execute(promptId, currentUserId, comment);
    }
    
    // 下架 Prompt：PUBLISHED → OFFLINE（模板方法模式：委托给 OfflineOperation）
    @Override
    public void offlinePrompt(Long promptId, Long currentUserId, String comment) {
        offlineOperation.execute(promptId, currentUserId, comment);
    }
    
    // 拒绝审核：PENDING → DRAFT（模板方法模式：委托给 RejectOperation）
    @Override
    public void rejectPrompt(Long promptId, Long currentUserId, String comment) {
        rejectOperation.execute(promptId, currentUserId, comment);
    }
    
    // 重新编辑：OFFLINE → DRAFT（模板方法模式：委托给 RevertToDraftOperation）
    @Override
    public void revertToDraft(Long promptId, Long currentUserId) {
        revertToDraftOperation.execute(promptId, currentUserId);
    }

    // 运行审核责任链（责任链模式）
    @Override
    public ReviewResult runReviewChain(Long promptId) {
        Prompt prompt = promptRepository.findByIdAndIsDeletedFalse(promptId)
            .orElseThrow(() -> new BusinessException("Prompt 不存在或已删除"));
        
        log.info("责任链模式：开始审核 Prompt ID={}", promptId);
        ReviewHandler chain = reviewChainFactory.buildChain();
        ReviewResult result = chain.handle(prompt);
        log.info("责任链模式：审核完成 Prompt ID={}, 结果={}, 阶段={}",
            promptId, result.isPassed() ? "通过" : "拒绝", result.getStage());
        return result;
    }

    // 查询 Prompt 的审核记录
    @Override
    @Transactional(readOnly = true)
    public List<PromptReview> getReviewHistory(Long promptId) {
        return promptReviewRepository.findByPrompt_IdOrderByCreateTimeDesc(promptId);
    }

    // 解析标签：优先使用 tagNames（自由输入），其次使用 tagIds（选择已有标签）
    // tagNames 中不存在的标签会自动创建
    private Set<Tag> resolveTags(List<Long> tagIds, List<String> tagNames) {
        Set<Tag> result = new HashSet<>();

        // 方式1：通过标签名称（自由输入，自动创建不存在的标签）
        if (tagNames != null && !tagNames.isEmpty()) {
            for (String name : tagNames) {
                String trimmed = name.trim();
                if (trimmed.isEmpty()) continue;
                Tag tag = tagRepository.findByName(trimmed).orElseGet(() -> {
                    Tag newTag = new Tag();
                    newTag.setName(trimmed);
                    return tagRepository.save(newTag);
                });
                result.add(tag);
            }
        }

        // 方式2：通过标签ID（选择已有标签）
        if (tagIds != null && !tagIds.isEmpty()) {
            List<Tag> byIds = tagRepository.findAllById(tagIds);
            result.addAll(byIds);
        }

        return result;
    }

    // 获取当前用户的角色（用于权限判断）
    private String getCurrentUserRole(Long userId) {
        if (userId == null) return null;
        return userRepository.findById(userId)
            .map(AppUser::getRole)
            .orElse(null);
    }

    // 将 Entity 转换为 VO（建造者模式）
    private PromptVO convertToVO(Prompt prompt) {
        return PromptVO.fromEntity(prompt);
    }
}
