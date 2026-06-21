package com.nuaa.ai_prompthub.service.impl;

import com.nuaa.ai_prompthub.entity.SensitiveWord;
import com.nuaa.ai_prompthub.exception.BusinessException;
import com.nuaa.ai_prompthub.repository.SensitiveWordRepository;
import com.nuaa.ai_prompthub.service.SensitiveWordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

// 敏感词管理服务实现
// 特性：内存缓存 + CopyOnWriteArrayList，审核时直接读缓存，避免每次查库。
@Service
@Slf4j
public class SensitiveWordServiceImpl implements SensitiveWordService {

    private final SensitiveWordRepository repository;

    // 已启用敏感词缓存（线程安全）
    private volatile List<String> enabledWordCache = new CopyOnWriteArrayList<>();
    private volatile boolean cacheLoaded = false;

    public SensitiveWordServiceImpl(SensitiveWordRepository repository) {
        this.repository = repository;
    }

    // ==================== 查询 ====================

    @Override
    @Transactional(readOnly = true)
    public Page<SensitiveWord> list(String keyword, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createTime"));
        String kw = (keyword != null && !keyword.isBlank()) ? keyword.trim() : null;
        return repository.searchByKeyword(kw, pageable);
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> listCategories() {
        return repository.findAllCategories();
    }

    // ==================== 新增 ====================

    @Override
    @Transactional
    public SensitiveWord create(SensitiveWord word) {
        if (word.getWord() == null || word.getWord().isBlank()) {
            throw new BusinessException("敏感词内容不能为空");
        }
        String trimmed = word.getWord().trim();
        // 去重校验
        if (repository.findByWord(trimmed).isPresent()) {
            throw new BusinessException("敏感词「" + trimmed + "」已存在");
        }
        word.setWord(trimmed);
        if (word.getLevel() == null) word.setLevel(2);
        if (word.getEnabled() == null) word.setEnabled(true);

        SensitiveWord saved = repository.save(word);
        refreshCache();
        log.info("新增敏感词: {} (分类={}, 等级={})", saved.getWord(), saved.getCategory(), saved.getLevel());
        return saved;
    }

    @Override
    @Transactional
    public int[] batchCreate(List<String> words, String category, Integer level) {
        if (words == null || words.isEmpty()) {
            throw new BusinessException("批量新增的词列表不能为空");
        }
        int created = 0;
        int skipped = 0;
        for (String w : words) {
            String trimmed = w.trim();
            if (trimmed.isEmpty()) { skipped++; continue; }
            if (repository.findByWord(trimmed).isPresent()) {
                skipped++;
                continue;
            }
            SensitiveWord entity = new SensitiveWord();
            entity.setWord(trimmed);
            entity.setCategory(category);
            entity.setLevel(level != null ? level : 2);
            entity.setEnabled(true);
            repository.save(entity);
            created++;
        }
        refreshCache();
        log.info("批量新增敏感词: 成功={}, 跳过={}", created, skipped);
        return new int[]{ created, skipped };
    }

    // ==================== 更新 ====================

    @Override
    @Transactional
    public SensitiveWord update(Long id, SensitiveWord word) {
        SensitiveWord existing = repository.findById(id)
                .orElseThrow(() -> new BusinessException("敏感词不存在，ID=" + id));

        if (word.getWord() != null && !word.getWord().isBlank()) {
            String trimmed = word.getWord().trim();
            // 检查新词是否与其他记录冲突
            repository.findByWord(trimmed).ifPresent(other -> {
                if (!other.getId().equals(id)) {
                    throw new BusinessException("敏感词「" + trimmed + "」已被其他记录占用");
                }
            });
            existing.setWord(trimmed);
        }
        if (word.getCategory() != null) existing.setCategory(word.getCategory());
        if (word.getLevel() != null) existing.setLevel(word.getLevel());
        if (word.getEnabled() != null) existing.setEnabled(word.getEnabled());
        if (word.getRemark() != null) existing.setRemark(word.getRemark());

        SensitiveWord saved = repository.save(existing);
        refreshCache();
        return saved;
    }

    // ==================== 删除 ====================

    @Override
    @Transactional
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new BusinessException("敏感词不存在，ID=" + id);
        }
        repository.deleteById(id);
        refreshCache();
        log.info("删除敏感词: ID={}", id);
    }

    // ==================== 启用/禁用 ====================

    @Override
    @Transactional
    public SensitiveWord toggleEnabled(Long id) {
        SensitiveWord word = repository.findById(id)
                .orElseThrow(() -> new BusinessException("敏感词不存在，ID=" + id));
        word.setEnabled(!word.getEnabled());
        SensitiveWord saved = repository.save(word);
        refreshCache();
        log.info("敏感词 [{}] 已{}", saved.getWord(), saved.getEnabled() ? "启用" : "禁用");
        return saved;
    }

    // ==================== 缓存 ====================

    @Override
    public List<String> getEnabledWords() {
        if (!cacheLoaded) {
            synchronized (this) {
                if (!cacheLoaded) {
                    refreshCache();
                }
            }
        }
        return enabledWordCache;
    }

    @Override
    public void refreshCache() {
        List<String> words = repository.findByEnabledTrue().stream()
                .map(SensitiveWord::getWord)
                .map(String::toLowerCase)
                .toList();
        enabledWordCache = new CopyOnWriteArrayList<>(words);
        cacheLoaded = true;
        log.debug("敏感词缓存已刷新，共 {} 个词", enabledWordCache.size());
    }
}
