package com.nuaa.ai_prompthub.command;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

// 命令调用者（Command 模式的 Invoker）
// 负责执行命令并记录到持久化的 CommandHistory，实现命令的统一调度和审计。
@Component
@Slf4j
public class AdminCommandInvoker {

    private final CommandHistory commandHistory;

    public AdminCommandInvoker(CommandHistory commandHistory) {
        this.commandHistory = commandHistory;
    }

    // 执行命令并记录历史（成功/失败均持久化到 ph_command_history 表）
    // @return 命令执行结果，由调用方用于构建响应
    public <T> T execute(AdminCommand<T> command, String operatorUsername) {
        log.info("[AdminCommand] 开始执行: {} | 操作人: {}", command.getCommandName(), operatorUsername);
        try {
            T result = command.execute();
            commandHistory.recordSuccess(command.getCommandName(), command.describe(), operatorUsername);
            log.info("[AdminCommand] 执行成功: {}", command.getCommandName());
            return result;
        } catch (Exception e) {
            String errorMsg = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
            commandHistory.recordFailure(
                    command.getCommandName(),
                    command.describe(),
                    operatorUsername,
                    errorMsg);
            log.error("[AdminCommand] 执行失败: {} | 原因: {}", command.getCommandName(), errorMsg, e);
            throw e;
        }
    }

    // 获取命令历史
    public CommandHistory getHistory() {
        return commandHistory;
    }
}
