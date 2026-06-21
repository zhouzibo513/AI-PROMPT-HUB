package com.nuaa.ai_prompthub.pipeline;

import com.nuaa.ai_prompthub.vo.PromptVO;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

// Pipeline 模式测试
// 测试对象：各 PromptEnricher 实现 + PromptDetailPipeline
class PipelinePatternTest {

    private static final String TITLE = "Spring Boot Unit Testing Guide";
    private static final String CONTENT = "This guide covers unit testing with Spring Boot using JUnit 5 and Mockito. "
        + "It includes best practices for mocking dependencies, testing controllers, and verifying state transitions. "
        + "Mockito is used extensively for isolating components. Spring Boot testing features like @SpringBootTest "
        + "and @WebMvcTest are also covered in this comprehensive guide.";

    // ===== MarkdownRenderEnricher =====

    @Test
    void testMarkdownRenderEnricher() {
        PromptVO vo = buildVO("Hello World", "Some content", "A brief description");
        new MarkdownRenderEnricher().enrich(vo);

        assertEquals("## Hello World", vo.getTitle());
        assertTrue(vo.getContent().startsWith("### 正文开始"));
        assertEquals("*A brief description*", vo.getDescription());
        assertEquals("markdown", vo.getEnhancements().get("renderFormat"));
    }

    @Test
    void testMarkdownRenderEnricher_EmptySafe() {
        PromptVO vo = buildVO("", "", "");
        new MarkdownRenderEnricher().enrich(vo);

        assertEquals("", vo.getTitle());
        assertEquals("", vo.getContent());
        assertEquals("", vo.getDescription());
    }

    @Test
    void testMarkdownRenderEnricher_NullSafe() {
        PromptVO vo = buildVO(null, null, null);
        new MarkdownRenderEnricher().enrich(vo);

        assertNull(vo.getTitle());
        assertNull(vo.getContent());
        assertNull(vo.getDescription());
    }

    // ===== WordCountEnricher =====

    @Test
    void testWordCountEnricher() {
        PromptVO vo = buildVO(TITLE, CONTENT, "");
        new WordCountEnricher().enrich(vo);

        Map<String, Object> e = vo.getEnhancements();
        assertNotNull(e.get("totalChars"));
        assertNotNull(e.get("titleChars"));
        assertNotNull(e.get("effectiveChars"));
        assertNotNull(e.get("estimatedReadingMinutes"));
        assertTrue((int) e.get("totalChars") > 0);
        assertTrue((int) e.get("estimatedReadingMinutes") >= 1);
    }

    // ===== KeywordExtractorEnricher =====

    @Test
    void testKeywordExtractorEnricher() {
        String content = "Spring Boot testing Spring Boot unit test Spring testing Mockito Spring";
        PromptVO vo = buildVO(TITLE, content, "");
        new KeywordExtractorEnricher().enrich(vo);

        Map<String, Object> e = vo.getEnhancements();
        @SuppressWarnings("unchecked")
        List<String> keywords = (List<String>) e.get("keywords");
        assertNotNull(keywords);
        assertFalse(keywords.isEmpty());
        assertTrue(keywords.contains("spring")); // 出现 4 次
    }

    @Test
    void testKeywordExtractorEnricher_NoKeywords() {
        PromptVO vo = buildVO("Hi", "Hello world", "");
        new KeywordExtractorEnricher().enrich(vo);

        @SuppressWarnings("unchecked")
        List<String> keywords = (List<String>) vo.getEnhancements().get("keywords");
        assertTrue(keywords.isEmpty());
    }

    // ===== ContentPreviewEnricher =====

    @Test
    void testContentPreviewEnricher_ShortContent() {
        String shortContent = "Short content here.";
        PromptVO vo = buildVO(TITLE, shortContent, "");
        new ContentPreviewEnricher().enrich(vo);

        Map<String, Object> e = vo.getEnhancements();
        assertEquals(shortContent, e.get("preview"));
        assertNotNull(e.get("qualityScore"));
        assertNotNull(e.get("paragraphCount"));
        int qualityScore = (int) e.get("qualityScore");
        assertTrue(qualityScore >= 0 && qualityScore <= 100);
    }

    @Test
    void testContentPreviewEnricher_LongContent() {
        String longContent = "A".repeat(200);
        PromptVO vo = buildVO(TITLE, longContent, "");
        new ContentPreviewEnricher().enrich(vo);

        String preview = (String) vo.getEnhancements().get("preview");
        assertTrue(preview.endsWith("..."));
        assertEquals(103, preview.length()); // 100 + "..."
    }

    @Test
    void testContentPreviewEnricher_QualityScore_WithCodeBlock() {
        String codeContent = "# Title\n\nSome text\n\n```java\npublic void test() {}\n```\n\n- item1\n- item2";
        PromptVO vo = buildVO(TITLE, codeContent, "");
        new ContentPreviewEnricher().enrich(vo);

        int qualityScore = (int) vo.getEnhancements().get("qualityScore");
        assertTrue(qualityScore >= 50, "Content with code blocks should score higher");
    }

    // ===== PromptDetailPipeline =====

    @Test
    void testPipeline_FullExecution() {
        // 手动组装管道（测试用）
        List<PromptEnricher> enrichers = List.of(
            new MarkdownRenderEnricher(),
            new WordCountEnricher(),
            new KeywordExtractorEnricher(),
            new ContentPreviewEnricher()
        );
        PromptDetailPipeline pipeline = new PromptDetailPipeline(enrichers);

        PromptVO vo = buildVO(TITLE, CONTENT, "A test description");
        pipeline.execute(vo);

        // Markdown 渲染
        assertTrue(vo.getTitle().startsWith("## "));
        assertTrue(vo.getContent().startsWith("### 正文开始"));
        assertTrue(vo.getDescription().startsWith("*"));

        // 增强属性
        Map<String, Object> e = vo.getEnhancements();
        assertTrue(e.containsKey("renderFormat"));     // MarkdownRender
        assertTrue(e.containsKey("totalChars"));       // WordCount
        assertTrue(e.containsKey("keywords"));         // KeywordExtractor
        assertTrue(e.containsKey("preview"));          // ContentPreview
        assertTrue(e.size() >= 8, "Full pipeline should have at least 8 enhancement keys");
    }

    @Test
    void testPipeline_LiteExecution() {
        List<PromptEnricher> enrichers = List.of(
            new MarkdownRenderEnricher(),
            new WordCountEnricher(),
            new KeywordExtractorEnricher(),
            new ContentPreviewEnricher()
        );
        PromptDetailPipeline pipeline = new PromptDetailPipeline(enrichers);

        PromptVO vo = buildVO(TITLE, CONTENT, "");
        pipeline.executeLite(vo);

        Map<String, Object> e = vo.getEnhancements();
        assertTrue(e.containsKey("renderFormat"));     // MarkdownRender ✓
        assertTrue(e.containsKey("totalChars"));       // WordCount ✓
        assertFalse(e.containsKey("keywords"));        // KeywordExtractor 被跳过
        assertTrue(e.containsKey("preview"));          // ContentPreview ✓
    }

    @Test
    void testPipeline_StageCountAndNames() {
        List<PromptEnricher> enrichers = List.of(
            new MarkdownRenderEnricher(),
            new WordCountEnricher(),
            new KeywordExtractorEnricher(),
            new ContentPreviewEnricher()
        );
        PromptDetailPipeline pipeline = new PromptDetailPipeline(enrichers);

        assertEquals(4, pipeline.getStageCount());
        assertEquals(List.of("MarkdownRender", "WordCount", "KeywordExtractor", "ContentPreview"),
                pipeline.getStageNames());
    }

    @Test
    void testPipeline_OrderByStage() {
        // 乱序注入，管道自动排序
        List<PromptEnricher> enrichers = List.of(
            new ContentPreviewEnricher(),   // Order=4
            new MarkdownRenderEnricher(),   // Order=1
            new KeywordExtractorEnricher(), // Order=3
            new WordCountEnricher()         // Order=2
        );
        PromptDetailPipeline pipeline = new PromptDetailPipeline(enrichers);

        assertEquals(List.of("MarkdownRender", "WordCount", "KeywordExtractor", "ContentPreview"),
                pipeline.getStageNames());
    }

    // ===== 辅助方法 =====

    private PromptVO buildVO(String title, String content, String description) {
        return PromptVO.builder()
                .title(title)
                .content(content)
                .description(description)
                .build();
    }
}
