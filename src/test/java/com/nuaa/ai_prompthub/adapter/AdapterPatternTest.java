package com.nuaa.ai_prompthub.adapter;

import com.nuaa.ai_prompthub.entity.Prompt;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

// 适配器模式测试
// 验证：CSV/JSON/Markdown 三种适配器正确转换 Prompt 领域模型，工厂正确路由
class AdapterPatternTest {

    private PromptCsvAdapter csvAdapter;
    private PromptJsonAdapter jsonAdapter;
    private PromptMarkdownAdapter markdownAdapter;
    private PromptExportFactory factory;

    private Prompt samplePrompt;

    @BeforeEach
    void setUp() {
        csvAdapter = new PromptCsvAdapter();
        jsonAdapter = new PromptJsonAdapter();
        markdownAdapter = new PromptMarkdownAdapter();
        factory = new PromptExportFactory(csvAdapter, jsonAdapter, markdownAdapter);

        samplePrompt = createSamplePrompt(1L, "Test Prompt", "This is test content for adapter pattern");
    }

    private Prompt createSamplePrompt(Long id, String title, String content) {
        Prompt p = new Prompt();
        p.setId(id);
        p.setTitle(title);
        p.setContent(content);
        p.setStatus("PUBLISHED");
        p.setPromptType("CODE");
        p.setViewCount(100);
        p.setFavoriteCount(20);
        p.setRatingAvg(new BigDecimal("4.50"));
        p.setCreateTime(LocalDateTime.of(2026, 1, 15, 10, 30));
        return p;
    }

    // ===== CSV 适配器测试 =====

    @Test
    void testCsvAdapter_SingleExport() {
        String csv = csvAdapter.export(samplePrompt);
        assertNotNull(csv);
        assertTrue(csv.startsWith("id,title,"));
        assertTrue(csv.contains("Test Prompt"));
        assertTrue(csv.contains("This is test content"));
    }

    @Test
    void testCsvAdapter_ListExport() {
        Prompt p2 = createSamplePrompt(2L, "Second Prompt", "Content for second prompt");
        String csv = csvAdapter.exportList(List.of(samplePrompt, p2));

        assertNotNull(csv);
        String[] lines = csv.split("\n");
        assertEquals(3, lines.length); // header + 2 rows
        assertTrue(lines[0].startsWith("id,"));
        assertTrue(lines[1].contains("Test Prompt"));
        assertTrue(lines[2].contains("Second Prompt"));
    }

    @Test
    void testCsvAdapter_EscapeSpecialChars() {
        Prompt p = createSamplePrompt(3L, "Title with, comma", "Content with \"quotes\"");
        String csv = csvAdapter.export(p);
        // Field with comma should be quoted
        assertTrue(csv.contains("\"Title with, comma\""));
        // Field with quotes should be double-quoted
        assertTrue(csv.contains("\"Content with \"\"quotes\"\"\""));
    }

    @Test
    void testCsvAdapter_FormatInfo() {
        assertEquals("CSV", csvAdapter.getFormatName());
        assertEquals("text/csv", csvAdapter.getMimeType());
    }

    // ===== JSON 适配器测试 =====

    @Test
    void testJsonAdapter_SingleExport() {
        String json = jsonAdapter.export(samplePrompt);
        assertNotNull(json);
        assertTrue(json.contains("\"id\": 1"));
        assertTrue(json.contains("\"title\":"));
        assertTrue(json.contains("Test Prompt"));
        assertTrue(json.contains("\"viewCount\": 100"));
    }

    @Test
    void testJsonAdapter_ListExport() {
        Prompt p2 = createSamplePrompt(2L, "Second", "Content");
        String json = jsonAdapter.exportList(List.of(samplePrompt, p2));

        assertTrue(json.startsWith("["));
        assertTrue(json.endsWith("]"));
        assertTrue(json.contains("Test Prompt"));
        assertTrue(json.contains("Second"));
    }

    @Test
    void testJsonAdapter_EscapeSpecialChars() {
        Prompt p = createSamplePrompt(4L, "Title with \"quotes\"", "Line1\nLine2");
        String json = jsonAdapter.export(p);
        assertTrue(json.contains("\\\"quotes\\\""));
        assertTrue(json.contains("\\n"));
    }

    @Test
    void testJsonAdapter_FormatInfo() {
        assertEquals("JSON", jsonAdapter.getFormatName());
        assertEquals("application/json", jsonAdapter.getMimeType());
    }

    // ===== Markdown 适配器测试 =====

    @Test
    void testMarkdownAdapter_SingleExport() {
        String md = markdownAdapter.export(samplePrompt);
        assertNotNull(md);
        assertTrue(md.contains("## Test Prompt"));
        assertTrue(md.contains("| 状态 | PUBLISHED |"));
        assertTrue(md.contains("This is test content"));
    }

    @Test
    void testMarkdownAdapter_ListExport() {
        Prompt p2 = createSamplePrompt(2L, "Second Prompt", "Second content");
        String md = markdownAdapter.exportList(List.of(samplePrompt, p2));

        assertTrue(md.startsWith("# Prompt"));
        assertTrue(md.contains("2 个 Prompt"));
        assertTrue(md.contains("## Test Prompt"));
        assertTrue(md.contains("## Second Prompt"));
    }

    @Test
    void testMarkdownAdapter_FormatInfo() {
        assertEquals("Markdown", markdownAdapter.getFormatName());
        assertEquals("text/markdown", markdownAdapter.getMimeType());
    }

    // ===== 工厂测试 =====

    @Test
    void testFactory_GetExporter_Csv() {
        DataExporter<Prompt, String> exporter = factory.getExporter("csv");
        assertNotNull(exporter);
        assertEquals("CSV", exporter.getFormatName());
    }

    @Test
    void testFactory_GetExporter_Json() {
        DataExporter<Prompt, String> exporter = factory.getExporter("JSON"); // case-insensitive
        assertNotNull(exporter);
        assertEquals("JSON", exporter.getFormatName());
    }

    @Test
    void testFactory_GetExporter_Markdown() {
        DataExporter<Prompt, String> exporter = factory.getExporter("Markdown");
        assertNotNull(exporter);
        assertEquals("Markdown", exporter.getFormatName());
    }

    @Test
    void testFactory_UnsupportedFormat() {
        assertThrows(IllegalArgumentException.class, () -> factory.getExporter("xml"));
    }

    @Test
    void testFactory_SupportedFormats() {
        List<String> formats = factory.getSupportedFormats();
        assertEquals(3, formats.size());
        assertTrue(formats.contains("csv"));
        assertTrue(formats.contains("json"));
        assertTrue(formats.contains("markdown"));
    }

    // ===== 适配器模式核心原则验证 =====

    @Test
    void testAdapter_InterfaceConsistency() {
        // 所有适配器实现相同接口，客户端无需关心具体实现
        List<DataExporter<Prompt, String>> exporters = List.of(csvAdapter, jsonAdapter, markdownAdapter);
        for (DataExporter<Prompt, String> exporter : exporters) {
            String result = exporter.export(samplePrompt);
            assertNotNull(result);
            assertFalse(result.isEmpty());
            assertNotNull(exporter.getFormatName());
            assertNotNull(exporter.getMimeType());
        }
    }

    @Test
    void testAdapter_SameInputDifferentOutput() {
        // 相同输入，不同适配器产生不同格式输出
        String csv = csvAdapter.export(samplePrompt);
        String json = jsonAdapter.export(samplePrompt);
        String md = markdownAdapter.export(samplePrompt);

        // 三种格式应该不同
        assertNotEquals(csv, json);
        assertNotEquals(json, md);
        assertNotEquals(csv, md);

        // 但都包含相同的核心数据
        assertTrue(csv.contains("Test Prompt"));
        assertTrue(json.contains("Test Prompt"));
        assertTrue(md.contains("Test Prompt"));
    }
}
