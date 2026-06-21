package com.nuaa.ai_prompthub.service;

import com.nuaa.ai_prompthub.entity.SensitiveWord;
import org.springframework.data.domain.Page;

import java.util.List;

// 敏感词管理服务接口
public interface SensitiveWordService {

    // 分页查询（支持关键词搜索）
    Page<SensitiveWord> list(String keyword, int page, int size);

    // 获取所有分类列表
    List<String> listCategories();

    // 新增敏感词
    SensitiveWord create(SensitiveWord word);

    // 批量新增敏感词（返回成功数和跳过数）
    int[] batchCreate(List<String> words, String category, Integer level);

    // 更新敏感词
    SensitiveWord update(Long id, SensitiveWord word);

    // 删除敏感词
    void delete(Long id);

    // 切换启用/禁用状态
    SensitiveWord toggleEnabled(Long id);

    // 获取所有已启用的敏感词列表（带缓存，供审核使用）
    List<String> getEnabledWords();

    // 刷新缓存（数据变更后调用）
    void refreshCache();
}
