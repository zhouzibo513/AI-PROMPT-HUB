package com.nuaa.ai_prompthub.facade;

import com.nuaa.ai_prompthub.dto.PromptCreateDTO;
import com.nuaa.ai_prompthub.dto.PromptUpdateDTO;
import com.nuaa.ai_prompthub.entity.PromptReview;
import com.nuaa.ai_prompthub.review.ReviewResult;
import com.nuaa.ai_prompthub.service.PromptCrudService;
import com.nuaa.ai_prompthub.service.PromptQueryService;
import com.nuaa.ai_prompthub.service.PromptService;
import com.nuaa.ai_prompthub.vo.PromptVO;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.util.List;

// Prompt 外观（Facade 模式）
// 责任：为 PromptController 提供统一的简化接口，内部委托给 CRUD、查询、状态管理三个子系统。
// 好处：Controller 只需依赖 PromptFacade，无需了解内部服务的拆分细节。
@Component
public class PromptFacade {

    private final PromptCrudService crudService;
    private final PromptQueryService queryService;
    private final PromptService stateService;

    public PromptFacade(PromptCrudService crudService,
                        PromptQueryService queryService,
                        PromptService stateService) {
        this.crudService = crudService;
        this.queryService = queryService;
        this.stateService = stateService;
    }

    // ===== CRUD 操作（委托给 CrudService 子系统） =====

    public PromptVO createPrompt(PromptCreateDTO dto, Long authorId) {
        return crudService.createPrompt(dto, authorId);
    }

    public PromptVO updatePrompt(Long id, PromptUpdateDTO dto, Long currentUserId) {
        return crudService.updatePrompt(id, dto, currentUserId);
    }

    public void deletePrompt(Long id, Long currentUserId) {
        crudService.deletePrompt(id, currentUserId);
    }

    // ===== 查询操作（委托给 QueryService 子系统） =====

    public PromptVO getPromptById(Long id, Long currentUserId) {
        return queryService.getPromptById(id, currentUserId);
    }

    public PromptVO getPromptDetail(Long id, Long currentUserId) {
        return queryService.getPromptDetail(id, currentUserId);
    }

    public Page<PromptVO> listPrompts(Long categoryId, String keyword, String sortBy, int page, int size) {
        return queryService.listPrompts(categoryId, keyword, sortBy, page, size);
    }

    public Page<PromptVO> listUserPrompts(Long userId, int page, int size) {
        return queryService.listUserPrompts(userId, page, size);
    }

    public Page<PromptVO> adminListPrompts(String status, int page, int size) {
        return queryService.adminListPrompts(status, page, size);
    }

    // ===== 状态管理操作（委托给 StateService 子系统） =====

    public void submitForReview(Long promptId, Long currentUserId) {
        stateService.submitForReview(promptId, currentUserId);
    }

    public void publishPrompt(Long promptId, Long currentUserId, String comment) {
        stateService.publishPrompt(promptId, currentUserId, comment);
    }

    public void offlinePrompt(Long promptId, Long currentUserId, String comment) {
        stateService.offlinePrompt(promptId, currentUserId, comment);
    }

    public void rejectPrompt(Long promptId, Long currentUserId, String comment) {
        stateService.rejectPrompt(promptId, currentUserId, comment);
    }

    public void revertToDraft(Long promptId, Long currentUserId) {
        stateService.revertToDraft(promptId, currentUserId);
    }

    // ===== 审核操作（委托给 StateService 子系统） =====

    public ReviewResult runReviewChain(Long promptId) {
        return stateService.runReviewChain(promptId);
    }

    public List<PromptReview> getReviewHistory(Long promptId) {
        return stateService.getReviewHistory(promptId);
    }
}
