package com.nuaa.ai_prompthub.repository;

import com.nuaa.ai_prompthub.entity.Comment;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

// 评论仓库（CommentRepository）
// 责任：封装评论查询、分页和统计能力，供评论列表和评论计数使用。
public interface CommentRepository extends JpaRepository<Comment, Long> {

    // 根据主键查询未删除评论，找不到时返回 Optional.empty()
    Optional<Comment> findByIdAndIsDeletedFalse(Long id);

    // 分页查询某个 Prompt 下的未删除评论，按创建时间由新到旧排序由调用方控制
    Page<Comment> findByPrompt_IdAndIsDeletedFalse(Long promptId, Pageable pageable);

    // 分页查询某个用户发表的评论
    Page<Comment> findByUser_Id(Long userId, Pageable pageable);

    // 分页查询某个用户发表的未删除评论，供"我的评论"页面使用
    Page<Comment> findByUser_IdAndIsDeletedFalse(Long userId, Pageable pageable);

    // 查询某个 Prompt 下的全部未删除评论数量
    long countByPrompt_IdAndIsDeletedFalse(Long promptId);

    // 查询某个用户发表的全部评论数量
    long countByUser_Id(Long userId);

    // 查询某个 Prompt 下最近的 20 条未删除评论
    List<Comment> findTop20ByPrompt_IdAndIsDeletedFalseOrderByCreateTimeDesc(Long promptId);
}

