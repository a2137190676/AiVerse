package com.aiverse.feature.settings.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AdaptiveCardElementContractTest {
    @Test fun textBlockDefaultsArePlainText() {
        val t = TextBlockElement("hello")
        assertEquals(TextSize.DEFAULT, t.size)
        assertNull(t.fontSizeSp)
        assertNull(t.lineHeightSp)
        assertEquals(TextWeight.DEFAULT, t.weight)
        assertEquals(CardColor.Default, t.color)
        assertFalse(t.isSubtle)
        assertNull(t.maxLines)
        assertNull(t.verticalAlignment)
        assertNull(t.horizontalAlignment)
        assertNull(t.padding)
        assertNull(t.margin)
    }

    @Test fun textBlockCopyChangesOnlyRequestedFields() {
        val t = TextBlockElement("hello")
        val styled = t.copy(size = TextSize.LARGE, weight = TextWeight.BOLDER, color = CardColor.Warning, isSubtle = true, maxLines = 2)
        assertEquals("hello", styled.text)
        assertEquals(TextSize.LARGE, styled.size)
        assertEquals(TextWeight.BOLDER, styled.weight)
        assertEquals(CardColor.Warning, styled.color)
        assertTrue(styled.isSubtle)
        assertEquals(2, styled.maxLines)
        assertEquals(t, styled.copy(size = TextSize.DEFAULT, weight = TextWeight.DEFAULT, color = CardColor.Default, isSubtle = false, maxLines = null))
    }

    @Test fun columnSetAndColumnDefaults() {
        val set = ColumnSetElement()
        assertTrue(set.columns.isEmpty())
        assertEquals(SpacingSize.MEDIUM, set.spacing)
        assertNull(set.gapDp)
        val col = ColumnElement()
        assertEquals(ColumnWidth.Stretch, col.width)
        assertFalse(col.separator)
        assertEquals(SpacingSize.NONE, col.spacing)
        assertTrue(col.items.isEmpty())
        val filled = set.copy(columns = listOf(col.copy(width = ColumnWidth.Fixed(80), items = listOf(TextBlockElement("x")))))
        assertEquals(1, filled.columns.size)
        assertEquals(ColumnWidth.Fixed(80), filled.columns[0].width)
        assertEquals(1, filled.columns[0].items.size)
    }

    @Test fun containerDefaultsAndCopy() {
        val c = ContainerElement()
        assertEquals(ContainerStyle.DEFAULT, c.style)
        assertFalse(c.bleed)
        assertTrue(c.items.isEmpty())
        assertNull(c.cornerRadiusDp)
        val styled = c.copy(style = ContainerStyle.GOOD, bleed = true, cornerRadiusDp = 12, items = listOf(TextBlockElement("a")))
        assertEquals(ContainerStyle.GOOD, styled.style)
        assertTrue(styled.bleed)
        assertEquals(12, styled.cornerRadiusDp)
        assertEquals(1, styled.items.size)
    }

    @Test fun rowDefaultsAndWeights() {
        val r = RowElement()
        assertEquals(SpacingSize.SMALL, r.spacing)
        assertTrue(r.items.isEmpty())
        assertTrue(r.itemWeights.isEmpty())
        val weighted = r.copy(itemWeights = listOf(1f, null, 2f), items = listOf(TextBlockElement("a"), TextBlockElement("b")))
        assertEquals(listOf<Float?>(1f, null, 2f), weighted.itemWeights)
        assertEquals(2, weighted.items.size)
    }

    @Test fun progressBarDefaultsAndPercentText() {
        val p = ProgressBarElement()
        assertEquals(0f, p.value, 0f)
        assertEquals(CardColor.Accent, p.color)
        assertNull(p.trackColor)
        assertEquals(6, p.heightDp)
        assertTrue(p.animated)
        assertNull(p.cornerRadiusDp)
        assertNull(p.text)
        assertFalse(p.showPercent)
        assertNull(p.textColor)
        val custom = p.copy(value = 0.5f, text = "50%", showPercent = true, animated = false)
        assertEquals(0.5f, custom.value, 0f)
        assertEquals("50%", custom.text)
        assertTrue(custom.showPercent)
        assertFalse(custom.animated)
    }

    @Test fun metricDefaultsAndTrend() {
        val m = MetricElement()
        assertEquals("", m.label); assertEquals("", m.value); assertEquals("", m.unit); assertEquals("", m.subText)
        assertNull(m.percent); assertEquals(CardColor.Default, m.color); assertNull(m.trend)
        val filled = m.copy(label = "CPU", value = "42", unit = "%", percent = 42f, trend = "up", color = CardColor.Good)
        assertEquals("CPU", filled.label)
        assertEquals(42f, filled.percent!!, 0f)
        assertEquals("up", filled.trend)
        assertEquals(CardColor.Good, filled.color)
    }

    @Test fun badgeStatusAndFactDefaults() {
        val b = BadgeElement("beta")
        assertEquals(ContainerStyle.DEFAULT, b.style)
        assertNull(b.icon)
        assertEquals(ContainerStyle.ACCENT, b.copy(style = ContainerStyle.ACCENT, icon = "zap").style)
        val dot = StatusDotElement()
        assertEquals(CardColor.Good, dot.color)
        assertEquals(6, dot.sizeDp)
        assertEquals(10, dot.copy(sizeDp = 10).sizeDp)
        val facts = FactSetElement()
        assertTrue(facts.facts.isEmpty())
        assertEquals(listOf(FactItem("a", "1")), facts.copy(facts = listOf(FactItem("a", "1"))).facts)
    }

    @Test fun imageElementDefaultsAndCopy() {
        val i = ImageElement()
        assertNull(i.icon)
        assertEquals(16, i.sizeDp)
        assertEquals(CardColor.Default, i.color)
        val icon = i.copy(icon = "star", sizeDp = 24, color = CardColor.Warning)
        assertEquals("star", icon.icon)
        assertEquals(24, icon.sizeDp)
        assertEquals(CardColor.Warning, icon.color)
    }

    @Test fun tabElementAndTabSetDefaults() {
        val tab = TabElement("One")
        assertNull(tab.icon); assertNull(tab.badge); assertNull(tab.color); assertTrue(tab.items.isEmpty())
        val set = TabSetElement()
        assertTrue(set.tabs.isEmpty())
        assertNull(set.tabPosition); assertNull(set.tabStyle); assertNull(set.indicatorColor)
        assertNull(set.tabBackgroundColor); assertNull(set.tabContentColor); assertNull(set.cornerRadiusDp)
        val populated = set.copy(tabs = listOf(tab, tab.copy(label = "Two", badge = "3")), tabPosition = "bottom")
        assertEquals(2, populated.tabs.size)
        assertEquals("3", populated.tabs[1].badge)
        assertEquals("bottom", populated.tabPosition)
    }

    @Test fun actionButtonDefaultsToOpenUrlStyle() {
        val b = ActionButtonElement("Open")
        assertEquals("openUrl", b.actionType)
        assertNull(b.url); assertNull(b.value); assertNull(b.icon)
        assertEquals(ContainerStyle.DEFAULT, b.style)
        assertEquals(CardColor.Accent, b.color)
        val copy = b.copy(actionType = "submit", value = "v", url = "https://x", style = ContainerStyle.ACCENT)
        assertEquals("submit", copy.actionType)
        assertEquals("v", copy.value)
        assertEquals("https://x", copy.url)
        assertEquals(ContainerStyle.ACCENT, copy.style)
    }

    @Test fun adaptiveCardActionTitlesAreExposedThroughInterface() {
        val actions: List<AdaptiveCardAction> = listOf(
            AdaptiveCardAction.OpenUrl("Open", "https://x"),
            AdaptiveCardAction.CopyToClipboard("Copy", "value")
        )
        assertEquals(listOf("Open", "Copy"), actions.map { it.title })
        val open = actions[0] as AdaptiveCardAction.OpenUrl
        assertEquals("https://x", open.url)
        assertNull(open.icon)
        val copy = actions[1] as AdaptiveCardAction.CopyToClipboard
        assertEquals("value", copy.value)
    }

    @Test fun cardPaddingZeroAndAllEquality() {
        assertEquals(CardPadding.Zero, CardPadding(0, 0, 0, 0))
        assertEquals(CardPadding(4, 4, 4, 4), CardPadding.all(4))
        assertEquals(CardPadding.all(4), CardPadding.symmetric(4, 4))
        assertTrue(CardPadding.Zero.isZero)
        assertFalse(CardPadding.all(4).isZero)
    }

    @Test fun separatorDividerSpacerDefaultsDoNotCrash() {
        val elements: List<AdaptiveCardElement> = listOf(DividerElement(), SpacerElement(), FactSetElement(), ColumnSetElement(), ContainerElement(), RowElement())
        assertEquals(6, elements.size)
        assertTrue(elements.distinct().size == elements.size)
        assertEquals(TextBlockElement("x"), TextBlockElement("x"))
        assertTrue(TextBlockElement("x") != ColumnElement())
    }

    @Test fun rootStoresMixedElementBodyInOrder() {
        val first: AdaptiveCardElement = TextBlockElement("first")
        val second: AdaptiveCardElement = BadgeElement("second")
        val root = AdaptiveCardRoot(body = listOf(first, second), compact = RowElement(items = listOf(first)))
        assertEquals(listOf(first, second), root.body)
        assertEquals(RowElement(items = listOf(first)), root.compact)
        assertEquals("1.5", AdaptiveCardRoot().version)
    }
}
