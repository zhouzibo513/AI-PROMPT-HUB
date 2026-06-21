package com.nuaa.ai_prompthub.pipeline;

import com.nuaa.ai_prompthub.vo.PromptVO;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

// Markdown 渲染增强器（Pipeline 模式 —— Stage 1）
// 责任：对 Prompt 标题、内容、描述进行 Markdown 格式渲染，添加格式标记。
@Component
@Order(1)
public class MarkdownRenderEnricher implements PromptEnricher {

    @Override
    public void enrich(PromptVO vo) {
        // 标题添加 H2 格式标记
        if (vo.getTitle() != null && !vo.getTitle().isEmpty()) {
            vo.setTitle("## " + vo.getTitle());
        }

        // 内容添加 H3 区块标记 + 统一换行
        if (vo.getContent() != null && !vo.getContent().isEmpty()) {
            vo.setContent("### 正文开始\n\n" + vo.getContent().replace("\\n", "\n"));
        }

        // 描述添加斜体格式标记
        if (vo.getDescription() != null && !vo.getDescription().isEmpty()) {
            vo.setDescription("*" + vo.getDescription() + "*");
        }

        // 记录渲染格式
        getEnhancements(vo).put("renderFormat", "markdown");
    }

    @Override
    public int getOrder() { return 1; }

    @Override
    public String getStageName() { return "MarkdownRender"; }

    // 确保 enhancements Map 存在
    private Map<String, Object> getEnhancements(PromptVO vo) {
        if (vo.getEnhancements() == null) {
            vo.setEnhancements(new HashMap<>());
        }
        return vo.getEnhancements();
    }
}
