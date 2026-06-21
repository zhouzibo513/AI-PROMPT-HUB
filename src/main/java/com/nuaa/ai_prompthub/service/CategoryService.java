package com.nuaa.ai_prompthub.service;

import com.nuaa.ai_prompthub.entity.Category;
import java.util.List;

// 分类服务接口
public interface CategoryService {

    // 查询所有分类
    List<Category> listAll();

    // 新增分类
    Category create(String name, String description);

    // 修改分类
    Category update(Long id, String name, String description);

    // 删除分类
    void delete(Long id);
}
