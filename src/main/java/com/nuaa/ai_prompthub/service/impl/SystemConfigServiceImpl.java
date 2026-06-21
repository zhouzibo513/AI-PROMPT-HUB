package com.nuaa.ai_prompthub.service.impl;

import com.nuaa.ai_prompthub.entity.SystemConfig;
import com.nuaa.ai_prompthub.exception.BusinessException;
import com.nuaa.ai_prompthub.repository.SystemConfigRepository;
import com.nuaa.ai_prompthub.service.SystemConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

// 系统配置服务实现
// 特性：ConcurrentHashMap 内存缓存 + 读写穿透，修改后立即刷新缓存。
@Service
@Slf4j
public class SystemConfigServiceImpl implements SystemConfigService {

    private final SystemConfigRepository repository;

    // 内存缓存（线程安全），避免每次 AI 审核都查数据库
    private volatile ConcurrentHashMap<String, String> cache = new ConcurrentHashMap<>();

    public SystemConfigServiceImpl(SystemConfigRepository repository) {
        this.repository = repository;
        // 启动时预热缓存
        refreshCache();
    }

    @Override
    public String getConfigValue(String configKey) {
        return getConfigValue(configKey, null);
    }

    @Override
    public String getConfigValue(String configKey, String defaultValue) {
        // 先查缓存
        String cached = cache.get(configKey);
        if (cached != null) {
            return cached;
        }
        // 缓存未命中，查数据库并回填缓存
        return repository.findByConfigKey(configKey)
                .map(config -> {
                    cache.put(configKey, config.getConfigValue());
                    return config.getConfigValue();
                })
                .orElse(defaultValue);
    }

    @Override
    @Transactional(readOnly = true)
    public List<SystemConfig> listAll() {
        return repository.findAllByOrderByConfigKeyAsc();
    }

    @Override
    @Transactional
    public SystemConfig saveOrUpdate(String configKey, String configValue, String description) {
        if (configKey == null || configKey.isBlank()) {
            throw new BusinessException("配置键不能为空");
        }
        if (configValue == null) {
            throw new BusinessException("配置值不能为空");
        }

        SystemConfig config = repository.findByConfigKey(configKey)
                .orElseGet(SystemConfig::new);

        config.setConfigKey(configKey.trim());
        config.setConfigValue(configValue);
        config.setDescription(description);

        SystemConfig saved = repository.save(config);

        // 立即更新缓存
        cache.put(configKey, configValue);

        log.info("系统配置已更新: key={}, id={}", configKey, saved.getId());
        return saved;
    }

    @Override
    @Transactional
    public void delete(Long id) {
        SystemConfig config = repository.findById(id)
                .orElseThrow(() -> new BusinessException("配置不存在，ID=" + id));

        String key = config.getConfigKey();
        repository.delete(config);

        // 从缓存中移除
        cache.remove(key);

        log.info("系统配置已删除: key={}, id={}", key, id);
    }

    @Override
    public void refreshCache() {
        ConcurrentHashMap<String, String> newCache = new ConcurrentHashMap<>();
        List<SystemConfig> all = repository.findAll();
        for (SystemConfig config : all) {
            newCache.put(config.getConfigKey(), config.getConfigValue());
        }
        this.cache = newCache;
        log.info("系统配置缓存已刷新，共 {} 项", newCache.size());
    }
}
