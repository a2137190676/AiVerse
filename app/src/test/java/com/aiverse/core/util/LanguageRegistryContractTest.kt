package com.aiverse.core.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LanguageRegistryContractTest {
    @Test fun followSystemIsEmptyPlaceholder() {
        assertEquals("", LanguageRegistry.FOLLOW_SYSTEM)
        assertFalse(LanguageRegistry.isSupported(LanguageRegistry.FOLLOW_SYSTEM))
    }

    @Test fun supportedLanguagesContainChineseAndEnglish() {
        assertEquals(listOf("zh", "en"), LanguageRegistry.languages.map { it.tag })
        assertEquals(listOf("中文", "English"), LanguageRegistry.languages.map { it.displayName })
        assertTrue(LanguageRegistry.isSupported("zh"))
        assertTrue(LanguageRegistry.isSupported("en"))
    }

    @Test fun unsupportedAndCaseSensitiveTagsRejected() {
        assertFalse(LanguageRegistry.isSupported("ZH"))
        assertFalse(LanguageRegistry.isSupported("ja"))
        assertFalse(LanguageRegistry.isSupported("zh-CN"))
        assertFalse(LanguageRegistry.isSupported(" en"))
    }

    @Test fun tagsAreUniqueAndNonBlank() {
        val tags = LanguageRegistry.languages.map { it.tag }
        assertEquals(tags.size, tags.toSet().size)
        assertTrue(tags.all { it.isNotBlank() })
        assertTrue(LanguageRegistry.languages.all { it.displayName.isNotBlank() })
    }
}
