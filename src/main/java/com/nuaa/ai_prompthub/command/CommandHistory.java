package com.nuaa.ai_prompthub.command;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

// 命令历史记录（Command 模式辅助组件）
//
// 记录所有管理员命令的执行情况，支持审计追踪。
// 数据通过 CommandRecordRepository 持久化到 ph_command_history 表，服务重启不丢失。
@Component
@Slf4j
public class CommandHistory {

    private final CommandRecordRepository repository;

    public CommandHistory(CommandRecordRepository repository) {
        this.repository = repository;
    }

    // 记录一次命令执行（成功）
    public void recordSuccess(String commandName, String description, String operatorUsername) {
        persist(commandName, description, true, operatorUsername, null);
    }

    // 记录一次命令执行（失败，带异常信息）
    public void recordFailure(String commandName, String description,
                              String operatorUsername, String errorMessage) {
        persist(commandName, description, false, operatorUsername, errorMessage);
    }

    // 获取最近的命令记录（最多 maxCount 条）
    public List<CommandRecord> getRecent(int maxCount) {
        List<CommandRecord> all = repository.findTop20ByOrderByExecutedAtDesc();
        if (all.size() <= maxCount) {
            return all;
        }
        return all.subList(0, maxCount);
    }

    // 获取总记录数
    public long getTotalCount() {
        return repository.count();
    }

    // 按操作人查询
    public List<CommandRecord> findByOperator(String username) {
        return repository.findByOperatorUsernameOrderByExecutedAtDesc(username);
    }

    // ======================== 内部方法 ========================

    private void persist(String commandName, String description, boolean success,
                         String operatorUsername, String errorMessage) {
        try {
            CommandRecord record = new CommandRecord();
            record.setCommandName(commandName);
            record.setDescription(description);
            record.setSuccess(success);
            record.setOperatorUsername(operatorUsername != null ? operatorUsername : "unknown");
            record.setExecutedAt(LocalDateTime.now());
            record.setErrorMessage(errorMessage);
            repository.save(record);

            log.info("[CommandHistory] {} 执行{} | 操作人: {} | {}",
                    commandName,
                    success ? "成功" : "失败",
                    operatorUsername,
                    description);
        } catch (Exception e) {
            // 持久化失败不应影响业务流程
            log.error("[CommandHistory] 保存命令记录失败: {}", e.getMessage(), e);
        }
    }
}
