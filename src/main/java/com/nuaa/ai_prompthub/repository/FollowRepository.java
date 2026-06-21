package com.nuaa.ai_prompthub.repository;

import com.nuaa.ai_prompthub.entity.Follow;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

// 关注仓库（FollowRepository）
// 责任：封装关注关系查询与判重逻辑，供关注/取消关注/粉丝列表使用。
public interface FollowRepository extends JpaRepository<Follow, Long> {

    // 根据关注者ID和作者ID查询关注关系，找不到时返回 Optional.empty()
    Optional<Follow> findByFollower_IdAndAuthor_Id(Long followerId, Long authorId);

    // 判断关注者是否已经关注该作者
    boolean existsByFollower_IdAndAuthor_Id(Long followerId, Long authorId);

    // 查询某个关注者关注的作者列表，按创建时间从新到旧排列
    List<Follow> findByFollower_IdOrderByCreateTimeDesc(Long followerId);

    // 查询某个作者的粉丝列表，按创建时间从新到旧排列
    List<Follow> findByAuthor_IdOrderByCreateTimeDesc(Long authorId);

    // 查询某个作者的粉丝数量
    long countByAuthor_Id(Long authorId);

    // 查询某个用户的关注数量
    long countByFollower_Id(Long followerId);
}

