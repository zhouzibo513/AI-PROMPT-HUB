package com.nuaa.ai_prompthub.service;

import com.nuaa.ai_prompthub.entity.SystemConfig;

import java.util.List;

// 系统配置服务接口
public interface SystemConfigService {

    // 根据 key 获取配置值（优先走缓存）
    String getConfigValue(String configKey);

    // 根据 key 获取配置值，缓存未命中时使用默认值
    String getConfigValue(String configKey, String defaultValue);

    // 查询所有配置
    List<SystemConfig> listAll();

    // 保存或更新配置（key 存在则更新 value）
    SystemConfig saveOrUpdate(String configKey, String configValue, String description);

    // 删除配置
    void delete(Long id);

    // 刷新缓存
    void refreshCache();
}
