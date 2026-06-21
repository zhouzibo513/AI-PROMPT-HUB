package com.nuaa.ai_prompthub.review;

import com.nuaa.ai_prompthub.entity.Prompt;
import com.nuaa.ai_prompthub.service.SensitiveWordService;
import org.springframework.stereotype.Component;

import java.util.List;

// 敏感词审核处理器（责任链节点 1）
// 责任：检测 Prompt 标题和内容是否包含敏感词，是审核链的第一道关卡。
// 敏感词从数据库动态加载（带内存缓存），由管理员通过后台维护。
@Component
public class SensitiveWordHandler extends ReviewHandler {

    private final SensitiveWordService sensitiveWordService;

    public SensitiveWordHandler(SensitiveWordService sensitiveWordService) {
        this.sensitiveWordService = sensitiveWordService;
    }

    @Override
    protected ReviewResult doReview(Prompt prompt) {
        String title = prompt.getTitle() != null ? prompt.getTitle() : "";
        String content = prompt.getContent() != null ? prompt.getContent() : "";
        String combined = (title + " " + content).toLowerCase();

        // 从缓存获取已启用的敏感词列表
        List<String> sensitiveWords = sensitiveWordService.getEnabledWords();

        for (String word : sensitiveWords) {
            if (combined.contains(word)) {
                return ReviewResult.reject(getStageName(),
                    "检测到敏感词「" + word + "」，请修改后重新提交");
            }
        }

        return ReviewResult.pass(getStageName());
    }

    @Override
    protected String getStageName() {
        return "SENSITIVE_WORD_CHECK";
    }
}
