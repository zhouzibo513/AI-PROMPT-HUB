package com.nuaa.ai_prompthub.repository;

import com.nuaa.ai_prompthub.entity.Prompt;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

// Prompt 仓库（PromptRepository）
// 责任：封装 Prompt 的检索、分页和基础统计查询，供首页、搜索页和个人中心使用。
public interface PromptRepository extends JpaRepository<Prompt, Long>, JpaSpecificationExecutor<Prompt> {

    // 根据主键查询未删除的 Prompt，找不到时返回 Optional.empty()
    Optional<Prompt> findByIdAndIsDeletedFalse(Long id);

    // 分页查询所有未删除的 Prompt
    Page<Prompt> findByIsDeletedFalse(Pageable pageable);

    // 按状态分页查询未删除的 Prompt
    Page<Prompt> findByStatusAndIsDeletedFalse(String status, Pageable pageable);

    // 按作者ID分页查询未删除的 Prompt
    Page<Prompt> findByAuthor_IdAndIsDeletedFalse(Long authorId, Pageable pageable);

    // 按作者用户名分页查询未删除的 Prompt
    Page<Prompt> findByAuthor_UsernameAndIsDeletedFalse(String username, Pageable pageable);

    // 按分类ID分页查询未删除的 Prompt
    Page<Prompt> findByCategory_IdAndIsDeletedFalse(Long categoryId, Pageable pageable);

    // 按状态 + 分类分页查询未删除的 Prompt（公共广场用）
    Page<Prompt> findByStatusAndCategory_IdAndIsDeletedFalse(String status, Long categoryId, Pageable pageable);

    // 按状态 + 标题模糊查询未删除的 Prompt（公共广场搜索用）
    Page<Prompt> findByStatusAndTitleContainingIgnoreCaseAndIsDeletedFalse(String status, String keyword, Pageable pageable);

    // 按标签名称分页查询未删除的 Prompt
    Page<Prompt> findByTags_NameAndIsDeletedFalse(String tagName, Pageable pageable);

    // 按状态 + 标签名称分页查询未删除的 Prompt
    Page<Prompt> findByStatusAndTags_NameAndIsDeletedFalse(String status, String tagName, Pageable pageable);

    // 按标题模糊查询未删除的 Prompt
    Page<Prompt> findByTitleContainingIgnoreCaseAndIsDeletedFalse(String keyword, Pageable pageable);

    // 按摘要模糊查询未删除的 Prompt
    Page<Prompt> findBySummaryContainingIgnoreCaseAndIsDeletedFalse(String keyword, Pageable pageable);

    // 查询浏览量最高的前 10 条未删除 Prompt
    List<Prompt> findTop10ByIsDeletedFalseOrderByViewCountDesc();

    // 查询指定状态下浏览量最高的前 6 条 Prompt（首页精选）
    List<Prompt> findTop6ByStatusAndIsDeletedFalseOrderByViewCountDesc(String status);

    // 查询最近发布的前 10 条未删除 Prompt
    List<Prompt> findTop10ByIsDeletedFalseOrderByCreateTimeDesc();

    // 按状态统计未删除的 Prompt 数量
    long countByStatusAndIsDeletedFalse(String status);

    // 统计未删除的 Prompt 总数
    long countByIsDeletedFalse();

    // 统计已发布 Prompt 的独立作者数（活跃创作者）
    @Query("SELECT COUNT(DISTINCT p.author.id) FROM Prompt p WHERE p.status = :status AND p.isDeleted = false")
    long countDistinctAuthorsByStatusAndIsDeletedFalse(@Param("status") String status);

    // === 原子计数更新（避免并发 read-modify-write 导致数据不一致）===

    @Modifying
    @Query("UPDATE Prompt p SET p.viewCount = p.viewCount + 1 WHERE p.id = :id")
    void incrementViewCount(@Param("id") Long id);

    @Modifying
    @Query("UPDATE Prompt p SET p.commentCount = p.commentCount + 1 WHERE p.id = :id")
    void incrementCommentCount(@Param("id") Long id);

    @Modifying
    @Query("UPDATE Prompt p SET p.commentCount = GREATEST(p.commentCount - 1, 0) WHERE p.id = :id")
    void decrementCommentCount(@Param("id") Long id);

    @Modifying
    @Query("UPDATE Prompt p SET p.favoriteCount = p.favoriteCount + 1 WHERE p.id = :id")
    void incrementFavoriteCount(@Param("id") Long id);

    @Modifying
    @Query("UPDATE Prompt p SET p.favoriteCount = GREATEST(p.favoriteCount - 1, 0) WHERE p.id = :id")
    void decrementFavoriteCount(@Param("id") Long id);
}

