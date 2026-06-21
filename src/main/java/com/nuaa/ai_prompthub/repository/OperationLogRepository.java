package com.nuaa.ai_prompthub.repository;

import com.nuaa.ai_prompthub.entity.OperationLog;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

// 操作日志仓库（OperationLogRepository）
// 责任：封装操作日志分页与时间序查询，供审计、排障和性能分析使用。
public interface OperationLogRepository extends JpaRepository<OperationLog, Long> {

    // 分页查询所有操作日志，按创建时间从新到旧排列
    Page<OperationLog> findAllByOrderByCreateTimeDesc(Pageable pageable);

    // 分页查询某个用户的操作日志，按创建时间从新到旧排列
    Page<OperationLog> findByUser_IdOrderByCreateTimeDesc(Long userId, Pageable pageable);

    // 查询某个用户最近的 100 条操作日志
    List<OperationLog> findTop100ByUser_IdOrderByCreateTimeDesc(Long userId);

    // 查询最近的 100 条操作日志
    List<OperationLog> findTop100ByOrderByCreateTimeDesc();
}

