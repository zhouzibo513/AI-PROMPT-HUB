package com.nuaa.ai_prompthub.review;

import com.nuaa.ai_prompthub.entity.Prompt;
import com.nuaa.ai_prompthub.service.SystemConfigService;
import org.springframework.stereotype.Component;

// 内容质量审核处理器（责任链节点 2）
// 责任：检测 Prompt 内容是否符合质量标准（长度、格式等），是审核链的第二道关卡。
//
// SystemConfigService 集成：
//   所有质量阈值从 ph_system_config 表读取，管理员可通过后台 /api/admin/system-configs 实时修改：
//     review.content.min_title_length   — 标题最短长度（默认 3）
//     review.content.min_content_length — 内容最短长度（默认 10）
//     review.content.max_content_length — 内容最大长度（默认 50000）
@Component
public class ContentQualityHandler extends ReviewHandler {

    // ==================== 配置 key 常量 ====================
    public static final String CONFIG_MIN_TITLE_LENGTH = "review.content.min_title_length";
    public static final String CONFIG_MIN_CONTENT_LENGTH = "review.content.min_content_length";
    public static final String CONFIG_MAX_CONTENT_LENGTH = "review.content.max_content_length";

    // ==================== 默认值（兜底） ====================
    private static final int DEFAULT_MIN_TITLE_LENGTH = 3;
    private static final int DEFAULT_MIN_CONTENT_LENGTH = 10;
    private static final int DEFAULT_MAX_CONTENT_LENGTH = 50000;

    private final SystemConfigService systemConfigService;

    public ContentQualityHandler(SystemConfigService systemConfigService) {
        this.systemConfigService = systemConfigService;
    }

    @Override
    protected ReviewResult doReview(Prompt prompt) {
        // 从系统配置读取阈值（缓存 → 数据库 → 硬编码默认值）
        int minTitleLength = parseIntConfig(CONFIG_MIN_TITLE_LENGTH, DEFAULT_MIN_TITLE_LENGTH);
        int minContentLength = parseIntConfig(CONFIG_MIN_CONTENT_LENGTH, DEFAULT_MIN_CONTENT_LENGTH);
        int maxContentLength = parseIntConfig(CONFIG_MAX_CONTENT_LENGTH, DEFAULT_MAX_CONTENT_LENGTH);

        // 标题检查
        String title = prompt.getTitle() != null ? prompt.getTitle().trim() : "";
        if (title.length() < minTitleLength) {
            return ReviewResult.reject(getStageName(),
                "标题过短（至少 " + minTitleLength + " 个字符）");
        }

        // 内容检查
        String content = prompt.getContent() != null ? prompt.getContent().trim() : "";

        if (content.length() < minContentLength) {
            return ReviewResult.reject(getStageName(),
                "内容过短（至少 " + minContentLength + " 个字符），请补充详细说明");
        }

        if (content.length() > maxContentLength) {
            return ReviewResult.reject(getStageName(),
                "内容超长（最大 " + maxContentLength + " 个字符），请精简后重新提交");
        }

        // 检查是否全为空白字符或重复字符
        String stripped = content.replaceAll("\\s+", "");
        if (stripped.length() < minContentLength / 2) {
            return ReviewResult.reject(getStageName(),
                "内容有效字符不足，请勿使用纯空白或无意义内容");
        }

        return ReviewResult.pass(getStageName());
    }

    @Override
    protected String getStageName() {
        return "CONTENT_QUALITY_CHECK";
    }

    // 从 SystemConfigService 读取 int 型配置
    private int parseIntConfig(String key, int defaultValue) {
        String value = systemConfigService.getConfigValue(key, null);
        if (value == null || value.isBlank()) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
}
