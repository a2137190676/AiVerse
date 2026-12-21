package com.aiverse.feature.plugins.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class LocalizedTextContractTest {
    @Test fun singleUsesDefaultForEveryLanguage() {
        val t = LocalizedText.single("Hello")
        assertEquals("Hello", t.resolve("zh"))
        assertEquals("Hello", t.resolve("en"))
        assertEquals("Hello", t.resolve(""))
    }

    @Test fun exactLanguageTagWins() {
        val t = LocalizedText(mapOf("zh-CN" to "简体", "zh-TW" to "繁體", "en" to "English"))
        assertEquals("简体", t.resolve("zh-CN"))
        assertEquals("繁體", t.resolve("zh-TW"))
    }

    @Test fun languageFallbackMatchesFirstRegionalEntry() {
        val t = LocalizedText(mapOf("zh-CN" to "中文", "en" to "English"))
        assertEquals("中文", t.resolve("zh"))
        assertEquals("中文", t.resolve("zh-SG"))
        assertEquals("English", t.resolve("en-US"))
    }

    @Test fun normalizeHandlesCaseUnderscoreAndWhitespace() {
        assertEquals("zh-cn", LocalizedText.normalize(" ZH_cn "))
        assertEquals("en-us", LocalizedText.normalize("en_US"))
        assertEquals("", LocalizedText.normalize("   "))
    }

    @Test fun defaultThenEnglishThenFirstAreFallbacks() {
        val withDefault = LocalizedText(mapOf("default" to "D", "en" to "E"))
        assertEquals("D", withDefault.resolve("fr"))
        val withEnglish = LocalizedText(mapOf("en" to "E", "ja" to "J"))
        assertEquals("E", withEnglish.resolve("fr"))
        val firstOnly = LocalizedText(mapOf("ja" to "J", "de" to "G"))
        assertEquals("J", firstOnly.resolve("fr"))
    }

    @Test fun emptyValuesAreRejected() {
        assertThrows(IllegalArgumentException::class.java) { LocalizedText(emptyMap()) }
    }

    @Test fun directLanguageKeyIsPreferredOverRegionalEntry() {
        val t = LocalizedText(mapOf("zh" to "泛中文", "zh-CN" to "简中"))
        assertEquals("泛中文", t.resolve("zh"))
        assertEquals("简中", t.resolve("zh-CN"))
        assertEquals("泛中文", t.resolve("zh-SG"))
    }
}
