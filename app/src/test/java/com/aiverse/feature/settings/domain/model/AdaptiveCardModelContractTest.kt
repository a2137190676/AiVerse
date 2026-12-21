package com.aiverse.feature.settings.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AdaptiveCardModelContractTest {
    @Test fun cardColorParsesNamedAndCustomValues() {
        assertEquals(CardColor.Default, CardColor.fromString(null))
        assertEquals(CardColor.Default, CardColor.fromString("   "))
        assertEquals(CardColor.Subtle, CardColor.fromString(" subtle "))
        assertEquals(CardColor.Accent, CardColor.fromString("ACCENT"))
        assertEquals(CardColor.Good, CardColor.fromString("good"))
        assertEquals(CardColor.Warning, CardColor.fromString("warning"))
        assertEquals(CardColor.Attention, CardColor.fromString("attention"))
        assertEquals(CardColor.Attention, CardColor.fromString("error"))
        assertEquals(CardColor.Attention, CardColor.fromString("danger"))
        assertEquals(CardColor.Custom("#FFAA00"), CardColor.fromString("#FFAA00"))
        assertEquals(CardColor.Default, CardColor.fromString("orange"))
        assertEquals(CardColor.Default, CardColor.fromString(" #hashspace"))
    }

    @Test fun containerStyleParsesAliasesAndFallback() {
        assertEquals(ContainerStyle.DEFAULT, ContainerStyle.fromString(null))
        assertEquals(ContainerStyle.DEFAULT, ContainerStyle.fromString("unknown"))
        assertEquals(ContainerStyle.SUBTLE, ContainerStyle.fromString("SUBTLE"))
        assertEquals(ContainerStyle.EMPHASIS, ContainerStyle.fromString("emphasis"))
        assertEquals(ContainerStyle.GOOD, ContainerStyle.fromString("good"))
        assertEquals(ContainerStyle.WARNING, ContainerStyle.fromString("warning"))
        assertEquals(ContainerStyle.ATTENTION, ContainerStyle.fromString("error"))
        assertEquals(ContainerStyle.ATTENTION, ContainerStyle.fromString("danger"))
        assertEquals(ContainerStyle.ACCENT, ContainerStyle.fromString("accent"))
    }

    @Test fun textSizeParsesAliases() {
        assertEquals(TextSize.MICRO, TextSize.fromString("micro"))
        assertEquals(TextSize.SMALL, TextSize.fromString("SMALL"))
        assertEquals(TextSize.DEFAULT, TextSize.fromString(null))
        assertEquals(TextSize.DEFAULT, TextSize.fromString("default"))
        assertEquals(TextSize.MEDIUM, TextSize.fromString("medium"))
        assertEquals(TextSize.LARGE, TextSize.fromString("large"))
        assertEquals(TextSize.EXTRA_LARGE, TextSize.fromString("extraLarge"))
        assertEquals(TextSize.EXTRA_LARGE, TextSize.fromString("extra_large"))
        assertEquals(TextSize.EXTRA_LARGE, TextSize.fromString("xl"))
        assertEquals(TextSize.DEFAULT, TextSize.fromString("huge"))
    }

    @Test fun textWeightAndSpacingParseAliases() {
        assertEquals(TextWeight.LIGHTER, TextWeight.fromString("light"))
        assertEquals(TextWeight.LIGHTER, TextWeight.fromString("lighter"))
        assertEquals(TextWeight.BOLDER, TextWeight.fromString("bold"))
        assertEquals(TextWeight.BOLDER, TextWeight.fromString("semibold"))
        assertEquals(TextWeight.BOLDER, TextWeight.fromString("bolder"))
        assertEquals(TextWeight.DEFAULT, TextWeight.fromString("900"))
        assertEquals(SpacingSize.NONE, SpacingSize.fromString("none"))
        assertEquals(SpacingSize.SMALL, SpacingSize.fromString("sm"))
        assertEquals(SpacingSize.SMALL, SpacingSize.fromString("small"))
        assertEquals(SpacingSize.MEDIUM, SpacingSize.fromString(null))
        assertEquals(SpacingSize.LARGE, SpacingSize.fromString("lg"))
        assertEquals(SpacingSize.LARGE, SpacingSize.fromString("large"))
    }

    @Test fun cardPaddingFactoriesShareSameValue() {
        assertTrue(CardPadding.Zero.isZero)
        assertFalse(CardPadding.all(1).isZero)
        assertEquals(CardPadding(2, 2, 2, 2), CardPadding.all(2))
        assertEquals(CardPadding(3, 4, 3, 4), CardPadding.symmetric(vertical = 3, horizontal = 4))
        assertEquals(CardPadding(5, 0, 5, 0), CardPadding.symmetric(vertical = 5))
        assertFalse(CardPadding(1, 0, 0, 0).isZero)
        assertFalse(CardPadding(0, 1, 0, 0).isZero)
        assertFalse(CardPadding(0, 0, 1, 0).isZero)
        assertFalse(CardPadding(0, 0, 0, 1).isZero)
    }

    @Test fun columnWidthParsesAutoStretchFixedAndWeighted() {
        assertEquals(ColumnWidth.Stretch, ColumnWidth.fromString(null))
        assertEquals(ColumnWidth.Stretch, ColumnWidth.fromString("  "))
        assertEquals(ColumnWidth.Auto, ColumnWidth.fromString("AUTO"))
        assertEquals(ColumnWidth.Stretch, ColumnWidth.fromString("stretch"))
        assertEquals(ColumnWidth.Fixed(80), ColumnWidth.fromString("80dp"))
        assertEquals(ColumnWidth.Fixed(12), ColumnWidth.fromString(" 12px "))
        assertEquals(ColumnWidth.Stretch, ColumnWidth.fromString("0dp"))
        assertEquals(ColumnWidth.Stretch, ColumnWidth.fromString("-4dp"))
        assertEquals(ColumnWidth.Stretch, ColumnWidth.fromString("abcpx"))
        assertEquals(ColumnWidth.Weighted(2.5f), ColumnWidth.fromString("2.5"))
        assertEquals(ColumnWidth.Stretch, ColumnWidth.fromString("0"))
        assertEquals(ColumnWidth.Stretch, ColumnWidth.fromString("-1"))
        assertEquals(ColumnWidth.Stretch, ColumnWidth.fromString("wide"))
    }

    @Test fun adaptiveCardRootDefaultsAndDataEquality() {
        val root = AdaptiveCardRoot()
        assertEquals("1.5", root.version)
        assertEquals(null, root.compact)
        assertTrue(root.body.isEmpty())
        val text = TextBlockElement(text = "hello")
        val withBody = root.copy(body = listOf(text), compact = text)
        assertEquals(listOf<AdaptiveCardElement>(text), withBody.body)
        assertEquals<AdaptiveCardElement?>(text, withBody.compact)
        assertNotEquals(root, withBody)
        assertEquals(FactItem("a", "b"), FactItem("a", "b"))
        assertEquals(ProviderDashboardState.Idle, ProviderDashboardState.Idle)
        assertNotEquals(ProviderDashboardState.Error("x"), ProviderDashboardState.Error("y"))
        assertEquals(ProviderDashboardResult(card = root, rawOutput = "raw"), ProviderDashboardResult(card = root, rawOutput = "raw"))
    }
}
