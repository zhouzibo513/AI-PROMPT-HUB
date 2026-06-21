package com.nuaa.ai_prompthub.service.impl;

import com.nuaa.ai_prompthub.dto.RatingDTO;
import com.nuaa.ai_prompthub.entity.AppUser;
import com.nuaa.ai_prompthub.entity.Prompt;
import com.nuaa.ai_prompthub.entity.Rating;
import com.nuaa.ai_prompthub.exception.BusinessException;
import com.nuaa.ai_prompthub.repository.AppUserRepository;
import com.nuaa.ai_prompthub.repository.PromptRepository;
import com.nuaa.ai_prompthub.repository.RatingRepository;
import com.nuaa.ai_prompthub.service.RatingService;
import com.nuaa.ai_prompthub.vo.RatingVO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.stream.Collectors;

// 评分服务实现类
@Service
@Transactional
public class RatingServiceImpl implements RatingService {

    private final RatingRepository ratingRepository;
    private final AppUserRepository userRepository;
    private final PromptRepository promptRepository;

    public RatingServiceImpl(
        RatingRepository ratingRepository,
        AppUserRepository userRepository,
        PromptRepository promptRepository) {
        this.ratingRepository = ratingRepository;
        this.userRepository = userRepository;
        this.promptRepository = promptRepository;
    }

    // 给 Prompt 评分（首次评分或修改评分）
    @Override
    public RatingVO ratePrompt(Long userId, Long promptId, RatingDTO dto) {
        // 检查用户是否存在
        AppUser user = userRepository.findById(userId)
            .orElseThrow(() -> new BusinessException("用户不存在"));

        // 检查 Prompt 是否存在
        Prompt prompt = promptRepository.findByIdAndIsDeletedFalse(promptId)
            .orElseThrow(() -> new BusinessException("Prompt 不存在或已删除"));

        // 验证评分范围
        Integer score = dto.getScore();
        if (score < 1 || score > 5) {
            throw new BusinessException("评分必须在 1-5 之间");
        }

        // 查询是否已有评分
        Rating existingRating = ratingRepository.findByUser_IdAndPrompt_Id(userId, promptId).orElse(null);

        if (existingRating != null) {
            // 修改评分
            existingRating.setScore(score);
            ratingRepository.save(existingRating);
        } else {
            // 创建新评分
            Rating rating = new Rating();
            rating.setUser(user);
            rating.setPrompt(prompt);
            rating.setScore(score);
            ratingRepository.save(rating);
        }

        // 重新计算平均分并更新 Prompt（coalesce 保证不为 null，但防御性处理）
        Double avgScore = ratingRepository.calculateAverageScoreByPromptId(promptId);
        double safeAvg = avgScore != null ? avgScore : 0.0;
        prompt.setRatingAvg(BigDecimal.valueOf(safeAvg).setScale(2, RoundingMode.HALF_UP));
        promptRepository.save(prompt);

        // 返回评分信息
        Rating ratingToReturn = existingRating != null ? existingRating : 
            ratingRepository.findByUser_IdAndPrompt_Id(userId, promptId).orElseThrow();
        
        return convertToVO(ratingToReturn);
    }

    // 查询某 Prompt 的所有评分列表
    @Override
    @Transactional(readOnly = true)
    public List<RatingVO> listPromptRatings(Long promptId) {
        // 检查 Prompt 是否存在
        promptRepository.findByIdAndIsDeletedFalse(promptId)
            .orElseThrow(() -> new BusinessException("Prompt 不存在或已删除"));

        List<Rating> ratings = ratingRepository.findByPrompt_IdOrderByCreateTimeDesc(promptId);
        return ratings.stream()
            .map(this::convertToVO)
            .collect(Collectors.toList());
    }

    // 查询用户的评分历史
    @Override
    @Transactional(readOnly = true)
    public List<RatingVO> listUserRatings(Long userId) {
        // 检查用户是否存在
        userRepository.findById(userId)
            .orElseThrow(() -> new BusinessException("用户不存在"));

        List<Rating> ratings = ratingRepository.findByUser_IdOrderByCreateTimeDesc(userId);
        return ratings.stream()
            .map(this::convertToVO)
            .collect(Collectors.toList());
    }

    // 检查用户是否已评分
    @Override
    @Transactional(readOnly = true)
    public boolean hasRated(Long userId, Long promptId) {
        return ratingRepository.existsByUser_IdAndPrompt_Id(userId, promptId);
    }

    // 将 Entity 转换为 VO（建造者模式）
    private RatingVO convertToVO(Rating rating) {
        return RatingVO.fromEntity(rating);
    }
}
