package com.nuaa.ai_prompthub.repository;

import com.nuaa.ai_prompthub.entity.Rating;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

// 评分仓库（RatingRepository）
// 责任：封装用户评分查询、判重和平均分统计，供评分展示和 Prompt 统计使用。
public interface RatingRepository extends JpaRepository<Rating, Long> {

    // 根据用户ID和 PromptID 查询评分记录，找不到时返回 Optional.empty()
    Optional<Rating> findByUser_IdAndPrompt_Id(Long userId, Long promptId);

    // 判断用户是否已经给某个 Prompt 打分
    boolean existsByUser_IdAndPrompt_Id(Long userId, Long promptId);

    // 查询某个 Prompt 下的评分列表，按创建时间从新到旧排列
    List<Rating> findByPrompt_IdOrderByCreateTimeDesc(Long promptId);

    // 查询某个用户提交的评分列表，按创建时间从新到旧排列
    List<Rating> findByUser_IdOrderByCreateTimeDesc(Long userId);

    // 计算某个 Prompt 的平均分，没有评分时返回 0
    @Query("select coalesce(avg(r.score), 0) from Rating r where r.prompt.id = :promptId")
    Double calculateAverageScoreByPromptId(@Param("promptId") Long promptId);
}

