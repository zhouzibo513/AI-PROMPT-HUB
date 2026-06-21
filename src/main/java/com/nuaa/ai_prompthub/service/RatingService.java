package com.nuaa.ai_prompthub.service;

import com.nuaa.ai_prompthub.dto.RatingDTO;
import com.nuaa.ai_prompthub.vo.RatingVO;
import java.util.List;

// 评分服务接口
public interface RatingService {

    // 给 Prompt 评分（首次评分或修改评分）
    RatingVO ratePrompt(Long userId, Long promptId, RatingDTO dto);

    // 查询某 Prompt 的所有评分列表
    List<RatingVO> listPromptRatings(Long promptId);

    // 查询用户的评分历史
    List<RatingVO> listUserRatings(Long userId);

    // 检查用户是否已评分
    boolean hasRated(Long userId, Long promptId);
}
