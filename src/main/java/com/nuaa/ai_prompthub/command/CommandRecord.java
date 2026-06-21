package com.nuaa.ai_prompthub.command;

import jakarta.persistence.*;
import java.time.LocalDateTime;

// 命令执行记录（JPA 实体，持久化到 ph_command_history 表）
// 每条记录对应一次 AdminCommandInvoker 执行的命令，支持审计追踪和服务重启后保留。
@Entity
@Table(name = "ph_command_history")
public class CommandRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 命令名称（如 "PublishPrompt"、"CreateCategory"）
    @Column(name = "command_name", nullable = false, length = 100)
    private String commandName;

    // 命令描述（如 "发布 Prompt #1 | 意见: 审核通过"）
    @Column(name = "description", length = 500)
    private String description;

    // 执行是否成功
    @Column(name = "success", nullable = false)
    private boolean success;

    // 操作人用户名
    @Column(name = "operator_username", nullable = false, length = 50)
    private String operatorUsername;

    // 执行时间
    @Column(name = "executed_at", nullable = false)
    private LocalDateTime executedAt;

    // 异常信息（仅失败时记录）
    @Column(name = "error_message", length = 1000)
    private String errorMessage;

    // ========== getters & setters ==========

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCommandName() { return commandName; }
    public void setCommandName(String commandName) { this.commandName = commandName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }

    public String getOperatorUsername() { return operatorUsername; }
    public void setOperatorUsername(String operatorUsername) { this.operatorUsername = operatorUsername; }

    public LocalDateTime getExecutedAt() { return executedAt; }
    public void setExecutedAt(LocalDateTime executedAt) { this.executedAt = executedAt; }

    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
}
