package com.nuaa.ai_prompthub.command;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

// 命令执行记录 Repository
@Repository
public interface CommandRecordRepository extends JpaRepository<CommandRecord, Long> {

    // 查询最近的 N 条记录（按执行时间倒序）
    List<CommandRecord> findTop20ByOrderByExecutedAtDesc();

    // 按操作人查询
    List<CommandRecord> findByOperatorUsernameOrderByExecutedAtDesc(String username);

    // 按命令名称查询
    List<CommandRecord> findByCommandNameOrderByExecutedAtDesc(String commandName);
}
