package com.nuaa.ai_prompthub.service;

import com.nuaa.ai_prompthub.vo.PromptVO;
import org.springframework.data.domain.Page;

// Prompt 查询服务接口（外观模式 —— 子系统）
// 责任：处理 Prompt 的各种查询操作（详情、列表、搜索、管理查询）。
public interface PromptQueryService {

    // 根据 ID 查询 Prompt 详情
    PromptVO getPromptById(Long id, Long currentUserId);

    // 查询 Prompt 增强详情（装饰器模式）
    PromptVO getPromptDetail(Long id, Long currentUserId);

    // 分页查询已发布的 Prompt 列表（支持分类筛选、搜索、排序）
    Page<PromptVO> listPrompts(Long categoryId, String keyword, String sortBy, int page, int size);

    // 查询用户的 Prompt 列表
    Page<PromptVO> listUserPrompts(Long userId, int page, int size);

    // 管理员查询所有 Prompt（支持状态过滤）
    Page<PromptVO> adminListPrompts(String status, int page, int size);
}
