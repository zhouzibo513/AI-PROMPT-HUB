package com.nuaa.ai_prompthub.repository;

import com.nuaa.ai_prompthub.entity.SystemConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SystemConfigRepository extends JpaRepository<SystemConfig, Long> {

    Optional<SystemConfig> findByConfigKey(String configKey);

    boolean existsByConfigKey(String configKey);

    List<SystemConfig> findAllByOrderByConfigKeyAsc();

    @Query("SELECT sc.configKey FROM SystemConfig sc ORDER BY sc.configKey")
    List<String> findAllConfigKeys();
}
