package com.nuaa.ai_prompthub.command;

import java.util.function.Supplier;

// 通用管理命令（Command 模式 —— 泛型 ConcreteCommand）
//
// 责任：通过 Supplier<T> 包装任意管理操作，避免为每个简单操作单独创建命令类。
//       适用于 Category / User / SensitiveWord 等 CRUD 型管理操作。
//
// 使用示例：
//   new GenericAdminCommand<>("CreateCategory", "创建分类「Java」",
//       () -> categoryService.create("Java", "Java 相关"));
//
// 注意：对于状态变更、审核等具有更强领域语义的操作（Publish/Reject/Offline），
//       仍然使用专门的命令类以保持清晰的领域建模。
public class GenericAdminCommand<T> implements AdminCommand<T> {

    private final String commandName;
    private final String description;
    private final Supplier<T> action;

    // @param commandName 命令名称（用于审计日志标识）
    // @param description 命令描述（用于日志展示）
    // @param action     实际执行逻辑
    public GenericAdminCommand(String commandName, String description, Supplier<T> action) {
        this.commandName = commandName;
        this.description = description;
        this.action = action;
    }

    @Override
    public T execute() {
        return action.get();
    }

    @Override
    public String getCommandName() {
        return commandName;
    }

    @Override
    public String describe() {
        return description;
    }
}
