package com.nuaa.ai_prompthub.review;

import com.nuaa.ai_prompthub.entity.Prompt;
import com.nuaa.ai_prompthub.proxy.AIService;
import com.nuaa.ai_prompthub.service.SystemConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

// AI 智能审核处理器（责任链节点 3 —— 在人工审核之前）
// 责任：调用 AI 服务对 Prompt 内容进行智能化审核，检测自动规则难以覆盖的
//       深层问题（如语义矛盾、误导性内容、非专业表述等），降低人工审核负担。
// 链序：SensitiveWordHandler → ContentQualityHandler → AIReviewHandler → AdminReviewHandler
//
// SystemConfigService 集成：
//   审核提示词不再硬编码，而是从 ph_system_config 表读取（configKey = "ai.review.system_prompt"），
//   管理员可通过后台 /api/admin/system-configs 实时修改，无需重启服务。
@Slf4j
@Component
public class AIReviewHandler extends ReviewHandler {

    // 默认审核提示词（SystemConfigService 读取失败时使用）
    private static final String DEFAULT_SYSTEM_PROMPT = """
        你是一个专业的 Prompt 内容审核员，负责对用户提交的 Prompt（提示词）进行内容质量审核。
        请从以下几个维度进行审查：

        1. **安全性**：是否包含有害、违法、诱导 AI 绕过安全限制的内容（如越狱提示、恶意代码生成等）

        请你只审核内容的上述维度，忽略政治、意识形态等高风险判断，仅关注技术质量和安全。

        **输出格式要求（严格按此格式回复）：**
        第一行：仅回复「通过」或「不通过」
        第二行：如果不通过，简要说明原因（不超过 50 字）；如果通过，回复「无」
        第三行：给出 1-5 的综合质量评分（仅数字）

        注意：
        - 严禁在第一行回复除「通过」或「不通过」以外的任何内容
        - 如果是明显恶意的内容（越狱攻击、生成恶意代码等），必须判定为不通过
        - 如果内容只是简短/不够完善但有基本框架，可以给通过但评分较低""";

    // SystemConfigService 中的配置 key
    public static final String CONFIG_KEY_SYSTEM_PROMPT = "ai.review.system_prompt";
    public static final String CONFIG_KEY_MAX_CONTENT_CHARS = "ai.review.max_content_chars";

    // 内容截断默认值
    private static final int DEFAULT_MAX_CONTENT_CHARS = 4000;

    private final AIService aiService;
    private final SystemConfigService systemConfigService;

    @Autowired
    public AIReviewHandler(AIService aiService,
                           SystemConfigService systemConfigService) {
        this.aiService = aiService;
        this.systemConfigService = systemConfigService;
    }

    @Override
    protected ReviewResult doReview(Prompt prompt) {
        String title = prompt.getTitle() != null ? prompt.getTitle() : "";
        String content = prompt.getContent() != null ? prompt.getContent() : "";
        String promptType = prompt.getPromptType() != null ? prompt.getPromptType() : "CUSTOM";

        // 从 SystemConfigService 获取审核提示词（缓存 + 数据库回退 + 硬编码兜底）
        String systemPrompt = systemConfigService.getConfigValue(
                CONFIG_KEY_SYSTEM_PROMPT, DEFAULT_SYSTEM_PROMPT);

        // 构建发送给 AI 的审核消息
        String userMessage = buildReviewMessage(title, content, promptType);

        log.info("AIReviewHandler: 开始 AI 智能审核, title={}, contentLength={}", title, content.length());

        try {
            // 调用 AI 服务（通过缓存代理，避免短时间内重复审核相同内容）
            String aiResponse = aiService.chat(systemPrompt, userMessage, null);

            log.info("AIReviewHandler: AI 审核完成, response preview={}",
                aiResponse != null ? aiResponse.substring(0, Math.min(100, aiResponse.length())) : "null");

            // 解析 AI 回复
            ParsedReviewResult parsed = parseResponse(aiResponse);

            if (parsed.passed) {
                log.info("AIReviewHandler: AI 审核通过, score={}", parsed.score);
                return ReviewResult.pass(getStageName());
            } else {
                log.warn("AIReviewHandler: AI 审核拒绝, reason={}, score={}", parsed.reason, parsed.score);
                return ReviewResult.reject(getStageName(), "AI 审核不通过：" + parsed.reason);
            }
        } catch (Exception e) {
            // AI 调用失败时降级为通过（避免因 AI 服务故障阻塞审核流程）
            log.error("AIReviewHandler: AI 审核调用失败，降级为通过", e);
            return ReviewResult.pass(getStageName());
        }
    }

    @Override
    protected String getStageName() {
        return "AI_REVIEW";
    }

    // 构建发送给 AI 的审核消息
    private String buildReviewMessage(String title, String content, String promptType) {
        int maxChars = parseIntConfig(CONFIG_KEY_MAX_CONTENT_CHARS, DEFAULT_MAX_CONTENT_CHARS);

        StringBuilder sb = new StringBuilder();
        sb.append("请审核以下 Prompt 内容：\n\n");
        sb.append("【标题】").append(title).append("\n\n");
        sb.append("【类型】").append(promptType).append("\n\n");
        sb.append("【内容】\n");
        // 内容过长时截断，避免超出 token 限制
        if (content.length() > maxChars) {
            sb.append(content, 0, maxChars)
              .append("\n\n[内容过长，已截断至前 ")
              .append(maxChars).append(" 字符]");
        } else {
            sb.append(content);
        }
        return sb.toString();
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

    // 解析 AI 回复
    private ParsedReviewResult parseResponse(String response) {
        if (response == null || response.isBlank()) {
            log.warn("AIReviewHandler: AI 返回空响应，降级为通过");
            return new ParsedReviewResult(true, "AI 返回空响应，降级通过", 3);
        }

        String[] lines = response.trim().split("\\n");
        String firstLine = lines[0].trim();

        // 解析第一行：通过 / 不通过
        boolean passed;
        if (firstLine.contains("不通过")) {
            passed = false;
        } else if (firstLine.contains("通过")) {
            passed = true;
        } else {
            // 无法解析时降级为通过
            log.warn("AIReviewHandler: 无法解析 AI 回复第一行：{}，降级为通过", firstLine);
            passed = true;
        }

        // 解析第二行：原因
        String reason = "无";
        if (lines.length > 1) {
            String secondLine = lines[1].trim();
            if (!secondLine.isBlank() && !"无".equals(secondLine)) {
                reason = secondLine.length() > 100 ? secondLine.substring(0, 100) : secondLine;
            }
        }

        // 解析第三行：评分
        int score = 3;
        if (lines.length > 2) {
            try {
                String thirdLine = lines[2].trim().replaceAll("[^0-9]", "");
                if (!thirdLine.isEmpty()) {
                    score = Integer.parseInt(thirdLine);
                    score = Math.max(1, Math.min(5, score));
                }
            } catch (NumberFormatException e) {
                log.debug("AIReviewHandler: 无法解析评分数值: {}", lines[2]);
            }
        }

        return new ParsedReviewResult(passed, reason, score);
    }

    // AI 回复解析结果（内部类）
    private static class ParsedReviewResult {
        final boolean passed;
        final String reason;
        final int score;

        ParsedReviewResult(boolean passed, String reason, int score) {
            this.passed = passed;
            this.reason = reason;
            this.score = score;
        }
    }
}
