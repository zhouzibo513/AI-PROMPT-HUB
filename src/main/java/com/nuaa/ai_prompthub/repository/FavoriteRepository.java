package com.nuaa.ai_prompthub.repository;

import com.nuaa.ai_prompthub.entity.Favorite;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

// 收藏仓库（FavoriteRepository）
// 责任：封装收藏关系的查询和判重逻辑，供收藏/取消收藏/收藏列表使用。
public interface FavoriteRepository extends JpaRepository<Favorite, Long> {

    // 根据用户ID和 PromptID 查询收藏记录，找不到时返回 Optional.empty()
    Optional<Favorite> findByUser_IdAndPrompt_Id(Long userId, Long promptId);

    // 判断用户是否已经收藏某个 Prompt
    boolean existsByUser_IdAndPrompt_Id(Long userId, Long promptId);

    // 查询用户的收藏列表，分页返回
    Page<Favorite> findByUser_IdOrderByCreateTimeDesc(Long userId, Pageable pageable);

    // 查询用户的全部收藏列表，按收藏时间从新到旧排列
    List<Favorite> findByUser_IdOrderByCreateTimeDesc(Long userId);

    // 查询某个 Prompt 的收藏总数
    long countByPrompt_Id(Long promptId);
}

