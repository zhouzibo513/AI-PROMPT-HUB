package com.nuaa.ai_prompthub.command;

// 管理员命令接口（Command 模式）
// 所有管理员操作都封装为命令对象，支持统一执行、审计和扩展。
public interface AdminCommand<T> {

    // 执行命令，返回结果
    T execute();

    // 命令名称（用于审计日志）
    String getCommandName();

    // 命令描述（用于日志展示）
    default String describe() {
        return getCommandName();
    }
}
