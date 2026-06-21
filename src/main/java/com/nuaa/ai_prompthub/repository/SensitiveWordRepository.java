package com.nuaa.ai_prompthub.repository;

import com.nuaa.ai_prompthub.entity.SensitiveWord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SensitiveWordRepository extends JpaRepository<SensitiveWord, Long> {

    // 按词精确查找（用于去重校验）
    Optional<SensitiveWord> findByWord(String word);

    // 查询所有已启用的敏感词（审核使用）
    List<SensitiveWord> findByEnabledTrue();

    // 分页 + 关键词搜索（管理后台）
    @Query("SELECT w FROM SensitiveWord w WHERE " +
           "(:keyword IS NULL OR w.word LIKE %:keyword% OR w.category LIKE %:keyword% OR w.remark LIKE %:keyword%)")
    Page<SensitiveWord> searchByKeyword(@Param("keyword") String keyword, Pageable pageable);

    // 按分类查询
    Page<SensitiveWord> findByCategory(String category, Pageable pageable);

    // 获取所有已使用的分类列表
    @Query("SELECT DISTINCT w.category FROM SensitiveWord w WHERE w.category IS NOT NULL ORDER BY w.category")
    List<String> findAllCategories();

    // 批量检查词是否存在
    @Query("SELECT w.word FROM SensitiveWord w WHERE w.word IN :words")
    List<String> findExistingWords(@Param("words") List<String> words);
}
