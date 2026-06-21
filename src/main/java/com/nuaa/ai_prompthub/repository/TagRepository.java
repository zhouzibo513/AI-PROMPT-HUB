package com.nuaa.ai_prompthub.repository;

import com.nuaa.ai_prompthub.entity.Tag;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

// 标签仓库（TagRepository）
// 责任：封装标签查询与批量检索能力，供 Prompt 标签绑定和标签管理使用。
public interface TagRepository extends JpaRepository<Tag, Long> {

    // 根据标签名称查询标签，找不到时返回 Optional.empty()
    Optional<Tag> findByName(String name);

    // 判断标签名称是否已存在
    boolean existsByName(String name);

    // 根据多个标签名称批量查询标签列表，未命中的名称会被忽略
    List<Tag> findByNameIn(Collection<String> names);

    // 按名称模糊搜索标签（不区分大小写）
    List<Tag> findByNameContainingIgnoreCase(String keyword);
}

