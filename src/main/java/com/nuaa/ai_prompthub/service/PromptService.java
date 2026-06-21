package com.nuaa.ai_prompthub.service;

import com.nuaa.ai_prompthub.dto.PromptCreateDTO;
import com.nuaa.ai_prompthub.dto.PromptUpdateDTO;
import com.nuaa.ai_prompthub.entity.PromptReview;
import com.nuaa.ai_prompthub.review.ReviewResult;
import com.nuaa.ai_prompthub.vo.PromptVO;
import org.springframework.data.domain.Page;

import java.util.List;

// Prompt 服务接口
public interface PromptService {

    // 创建 Prompt
    PromptVO createPrompt(PromptCreateDTO dto, Long authorId);

    // 根据 ID 查询 Prompt 详情（作者和管理员可查看非发布状态的 Prompt）
    PromptVO getPromptById(Long id, Long currentUserId);

    // 根据 ID 查询 Prompt 增强详情（装饰器模式，作者和管理员可查看非发布状态的 Prompt）
    PromptVO getPromptDetail(Long id, Long currentUserId);

    // 分页查询 Prompt 列表（支持分类筛选、关键词搜索和排序）
    // @param categoryId 分类ID（可选）
    // @param keyword 搜索关键词（可选）
    // @param sortBy 排序策略（LATEST/POPULARITY/RATING，默认 LATEST）
    // @param page 页码
    // @param size 每页数量
    Page<PromptVO> listPrompts(Long categoryId, String keyword, String sortBy, int page, int size);

    // 更新 Prompt
    PromptVO updatePrompt(Long id, PromptUpdateDTO dto, Long currentUserId);

    // 删除 Prompt（逻辑删除）
    void deletePrompt(Long id, Long currentUserId);

    // 查询用户的 Prompt 列表
    Page<PromptVO> listUserPrompts(Long userId, int page, int size);

    // 管理员查询所有 Prompt 列表（支持按状态过滤，不受 PUBLISHED 限制）
    Page<PromptVO> adminListPrompts(String status, int page, int size);
    
    // 状态管理相关方法（状态模式）
    
    // 提交审核：DRAFT → PENDING
    // @param promptId Prompt ID
    // @param currentUserId 当前用户ID
    void submitForReview(Long promptId, Long currentUserId);
    
    // 发布 Prompt：PENDING → PUBLISHED
    // @param promptId Prompt ID
    // @param currentUserId 当前用户ID（管理员或作者）
    // @param comment 审核意见（可选）
    void publishPrompt(Long promptId, Long currentUserId, String comment);
    
    // 下架 Prompt：PUBLISHED → OFFLINE
    // @param promptId Prompt ID
    // @param currentUserId 当前用户ID（管理员或作者）
    // @param comment 下架原因（可选）
    void offlinePrompt(Long promptId, Long currentUserId, String comment);
    
    // 拒绝审核：PENDING → DRAFT
    // @param promptId Prompt ID
    // @param currentUserId 当前用户ID（管理员）
    // @param comment 拒绝原因
    void rejectPrompt(Long promptId, Long currentUserId, String comment);
    
    // 重新编辑：OFFLINE → DRAFT
    // @param promptId Prompt ID
    // @param currentUserId 当前用户ID（作者）
    void revertToDraft(Long promptId, Long currentUserId);

    // 运行审核责任链（责任链模式）
    // @param promptId Prompt ID
    // @return 审核结果（通过或拒绝及原因）
    ReviewResult runReviewChain(Long promptId);

    // 查询 Prompt 的审核记录
    // @param promptId Prompt ID
    // @return 审核记录列表
    List<PromptReview> getReviewHistory(Long promptId);
}
