package com.nuaa.ai_prompthub.service;

import com.nuaa.ai_prompthub.dto.PromptCreateDTO;
import com.nuaa.ai_prompthub.dto.PromptUpdateDTO;
import com.nuaa.ai_prompthub.vo.PromptVO;

// Prompt CRUD 服务接口（外观模式 —— 子系统）
// 责任：处理 Prompt 的创建、更新、删除等写操作。
public interface PromptCrudService {

    // 创建 Prompt
    PromptVO createPrompt(PromptCreateDTO dto, Long authorId);

    // 更新 Prompt
    PromptVO updatePrompt(Long id, PromptUpdateDTO dto, Long currentUserId);

    // 删除 Prompt（逻辑删除）
    void deletePrompt(Long id, Long currentUserId);
}
