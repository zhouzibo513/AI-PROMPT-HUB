package com.nuaa.ai_prompthub.repository;

import com.nuaa.ai_prompthub.entity.Category;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

// 分类仓库（CategoryRepository）
// 责任：封装分类的基础查询与名称唯一性校验，供分类管理和 Prompt 归类使用。
public interface CategoryRepository extends JpaRepository<Category, Long> {

    // 根据分类名称查询分类，找不到时返回 Optional.empty()
    Optional<Category> findByName(String name);

    // 判断分类名称是否已存在
    boolean existsByName(String name);
}

