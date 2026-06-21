package com.nuaa.ai_prompthub.service.impl;

import com.nuaa.ai_prompthub.entity.Category;
import com.nuaa.ai_prompthub.exception.BusinessException;
import com.nuaa.ai_prompthub.repository.CategoryRepository;
import com.nuaa.ai_prompthub.service.CategoryService;
import org.springframework.stereotype.Service;

import java.util.List;

// 分类服务实现
@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryServiceImpl(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    public List<Category> listAll() {
        return categoryRepository.findAll();
    }

    @Override
    public Category create(String name, String description) {
        if (name == null || name.isBlank()) {
            throw new BusinessException("分类名称不能为空");
        }
        if (categoryRepository.existsByName(name.trim())) {
            throw new BusinessException("分类名称已存在：" + name);
        }
        Category category = new Category();
        category.setName(name.trim());
        category.setDescription(description);
        return categoryRepository.save(category);
    }

    @Override
    public Category update(Long id, String name, String description) {
        Category existing = categoryRepository.findById(id)
                .orElseThrow(() -> new BusinessException("分类不存在，ID=" + id));
        if (name != null && !name.isBlank()) {
            String newName = name.trim();
            categoryRepository.findByName(newName).ifPresent(other -> {
                if (!other.getId().equals(id)) {
                    throw new BusinessException("分类名称已存在：" + newName);
                }
            });
            existing.setName(newName);
        }
        if (description != null) {
            existing.setDescription(description);
        }
        return categoryRepository.save(existing);
    }

    @Override
    public void delete(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new BusinessException("分类不存在，ID=" + id);
        }
        categoryRepository.deleteById(id);
    }
}
