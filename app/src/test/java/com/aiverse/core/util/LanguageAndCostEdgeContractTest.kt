package com.aiverse.core.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LanguageAndCostEdgeContractTest {
    @Test fun languageRegistryHasChineseAndEnglish() { assertEquals(listOf("zh", "en"), LanguageRegistry.languages.map { it.tag }) }
    @Test fun chineseDisplayNameIsNative() { assertEquals("中文", LanguageRegistry.languages[0].displayName) }
    @Test fun englishDisplayNameIsNative() { assertEquals("English", LanguageRegistry.languages[1].displayName) }
    @Test fun zhSupported() { assertTrue(LanguageRegistry.isSupported("zh")) }
    @Test fun enSupported() { assertTrue(LanguageRegistry.isSupported("en")) }
    @Test fun followSystemIsNotSupported() { assertFalse(LanguageRegistry.isSupported(LanguageRegistry.FOLLOW_SYSTEM)) }
    @Test fun followSystemIsBlank() { assertEquals("", LanguageRegistry.FOLLOW_SYSTEM) }
    @Test fun upperCaseZhNotSupported() { assertFalse(LanguageRegistry.isSupported("ZH")) }
    @Test fun regionalZhNotSupported() { assertFalse(LanguageRegistry.isSupported("zh-CN")) }
    @Test fun unknownLanguageNotSupported() { assertFalse(LanguageRegistry.isSupported("fr")) }
    @Test fun supportedLanguageEquality() { assertEquals(SupportedLanguage("zh", "中文"), LanguageRegistry.languages[0]) }
    @Test fun supportedLanguageCopy() { assertEquals("Français", LanguageRegistry.languages[0].copy(tag = "fr", displayName = "Français").displayName) }
    @Test fun costZeroFormatted() { assertEquals("$0.00", formatCostUsd(0.0)) }
    @Test fun costTinyFormatted() { assertEquals("<$0.0001", formatCostUsd(0.000001)) }
    @Test fun costSmallStartsWithDollar() { assertTrue(formatCostUsd(0.005).startsWith("$")) }
    @Test fun costRegularStartsWithDollar() { assertTrue(formatCostUsd(1.5).startsWith("$")) }
    @Test fun costNegativeZeroIsDollarZero() { assertEquals("$0.00", formatCostUsd(-0.0)) }
    @Test fun costLargeContainsValue() { assertTrue(formatCostUsd(100.0).contains("100")) }
    @Test fun costOneCentContainsCents() { assertTrue(formatCostUsd(0.01).contains("01")) }
    @Test fun costSmallOneThousandthContainsDigits() { assertTrue(formatCostUsd(0.001).contains("001")) }
}
