package com.nuaa.ai_prompthub.entity;

// 通知类型枚举（类型安全模式）
// 责任：统一管理所有通知类型的标识、显示标签，消除字符串魔法值。
public enum NotificationType {

    FOLLOW("关注", "新粉丝关注"),
    COMMENT("评论", "收到新评论"),
    FAVORITE("收藏", "Prompt 被收藏"),
    SYSTEM("系统", "系统通知");

    // 类型标签（用于前端展示）
    private final String label;

    // 默认标题模板
    private final String defaultTitle;

    NotificationType(String label, String defaultTitle) {
        this.label = label;
        this.defaultTitle = defaultTitle;
    }

    public String getLabel() {
        return label;
    }

    public String getDefaultTitle() {
        return defaultTitle;
    }

    // 返回枚举名称，用于数据库存储和 MQ 传输
    public String getCode() {
        return name();
    }

    // 从字符串安全解析枚举，无法识别时返回 SYSTEM
    public static NotificationType fromCode(String code) {
        if (code == null) return SYSTEM;
        try {
            return valueOf(code);
        } catch (IllegalArgumentException e) {
            return SYSTEM;
        }
    }
}
