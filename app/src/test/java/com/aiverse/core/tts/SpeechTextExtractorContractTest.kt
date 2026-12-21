package com.aiverse.core.tts

import com.aiverse.feature.settings.data.repository.TtsCodeBlockMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SpeechTextExtractorContractTest {
    @Test fun stripsHeadingAndListMarkers() {
        assertEquals("标题", SpeechTextExtractor.extract("# 标题", TtsCodeBlockMode.SKIP))
        assertEquals("二级标题", SpeechTextExtractor.extract("## 二级标题", TtsCodeBlockMode.SKIP))
        assertEquals("一级 二级", SpeechTextExtractor.extract("# 一级\n## 二级", TtsCodeBlockMode.SKIP))
        assertEquals("项一", SpeechTextExtractor.extract("- 项一", TtsCodeBlockMode.SKIP))
        assertEquals("项二", SpeechTextExtractor.extract("* 项二", TtsCodeBlockMode.SKIP))
        assertEquals("项三", SpeechTextExtractor.extract("+ 项三", TtsCodeBlockMode.SKIP))
        assertEquals("有序", SpeechTextExtractor.extract("12. 有序", TtsCodeBlockMode.SKIP))
    }

    @Test fun stripsBlockquotesAndHorizontalRules() {
        assertEquals("引用", SpeechTextExtractor.extract("> 引用", TtsCodeBlockMode.SKIP))
        assertEquals("嵌套", SpeechTextExtractor.extract(">> 嵌套", TtsCodeBlockMode.SKIP))
        assertEquals("前 后", SpeechTextExtractor.extract("前\n---\n后", TtsCodeBlockMode.SKIP))
        assertEquals("前 后", SpeechTextExtractor.extract("前\n***\n后", TtsCodeBlockMode.SKIP))
        assertEquals("前 后", SpeechTextExtractor.extract("前\n___\n后", TtsCodeBlockMode.SKIP))
    }

    @Test fun extractsInlineCodeAndLinkText() {
        assertEquals("运行 ls 即可", SpeechTextExtractor.extract("运行 `ls` 即可", TtsCodeBlockMode.SKIP))
        assertEquals("访问 官网 查看", SpeechTextExtractor.extract("访问 [官网](https://example.com) 查看", TtsCodeBlockMode.SKIP))
        assertEquals("链接 内联", SpeechTextExtractor.extract("[链接](http://a) `内联`", TtsCodeBlockMode.SKIP))
    }

    @Test fun removesImages() {
        assertEquals("前 后", SpeechTextExtractor.extract("前 ![图](https://x/a.png) 后", TtsCodeBlockMode.SKIP))
        assertEquals("", SpeechTextExtractor.extract("![](a.png)", TtsCodeBlockMode.SKIP))
        assertEquals("标题", SpeechTextExtractor.extract("# 标题 ![图](a.png)", TtsCodeBlockMode.SKIP))
    }

    @Test fun fencedCodeRespectsSkipMode() {
        assertEquals("前 后", SpeechTextExtractor.extract("前\n```kt\nval a = 1\n```\n后", TtsCodeBlockMode.SKIP))
        assertFalse(SpeechTextExtractor.extract("```\nsecret\n```", TtsCodeBlockMode.SKIP).contains("secret"))
    }

    @Test fun fencedCodeRespectsAnnounceMode() {
        val out = SpeechTextExtractor.extract("前\n```\ncode\n```\n后", TtsCodeBlockMode.ANNOUNCE)
        assertTrue(out.contains("代码块，请查看"))
        assertEquals("前 ，代码块，请查看。 后", out)
    }

    @Test fun tablePipesBecomeSpaces() {
        assertEquals("A B", SpeechTextExtractor.extract("| A | B |", TtsCodeBlockMode.SKIP))
        assertEquals("甲 乙", SpeechTextExtractor.extract("甲 | 乙", TtsCodeBlockMode.SKIP))
        val table = SpeechTextExtractor.extract("| h1 | h2 |\n| --- | --- |\n| v1 | v2 |", TtsCodeBlockMode.SKIP)
        assertTrue(table.contains("h1"))
        assertTrue(table.contains("v2"))
        assertFalse(table.contains("|"))
    }

    @Test fun collapsesEmphasisAndWhitespace() {
        assertEquals("粗体", SpeechTextExtractor.extract("**粗体**", TtsCodeBlockMode.SKIP))
        assertEquals("斜体", SpeechTextExtractor.extract("*斜体*", TtsCodeBlockMode.SKIP))
        assertEquals("下划", SpeechTextExtractor.extract("__下划__", TtsCodeBlockMode.SKIP))
        assertEquals("多行 合并", SpeechTextExtractor.extract("多行\n\n\n合并", TtsCodeBlockMode.SKIP))
        assertEquals("", SpeechTextExtractor.extract("   ", TtsCodeBlockMode.SKIP))
    }
}
