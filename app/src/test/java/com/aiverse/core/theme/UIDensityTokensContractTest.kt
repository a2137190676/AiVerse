package com.aiverse.core.theme

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UIDensityTokensContractTest {
    @Test fun densityIdsAndScalesAreStable() {
        assertEquals("compact", UIDensity.COMPACT.id)
        assertEquals("standard", UIDensity.STANDARD.id)
        assertEquals("comfortable", UIDensity.COMFORTABLE.id)
        assertEquals(0.85f, UIDensity.COMPACT.scale, 0f)
        assertEquals(1.0f, UIDensity.STANDARD.scale, 0f)
        assertEquals(1.2f, UIDensity.COMFORTABLE.scale, 0f)
    }

    @Test fun fromIdFallsBackToStandard() {
        assertEquals(UIDensity.COMPACT, UIDensity.fromId("compact"))
        assertEquals(UIDensity.STANDARD, UIDensity.fromId("standard"))
        assertEquals(UIDensity.COMFORTABLE, UIDensity.fromId("comfortable"))
        assertEquals(UIDensity.STANDARD, UIDensity.fromId(null))
        assertEquals(UIDensity.STANDARD, UIDensity.fromId(""))
        assertEquals(UIDensity.STANDARD, UIDensity.fromId("unknown"))
        assertEquals(UIDensity.STANDARD, UIDensity.fromId("COMPACT"))
    }

    @Test fun standardTokensMatchBaseSpacingAndRadius() {
        val t = UIDensityTokens.Standard
        assertEquals(Spacing.xs, t.xs)
        assertEquals(Spacing.sm, t.sm)
        assertEquals(Spacing.md, t.md)
        assertEquals(Spacing.lg, t.lg)
        assertEquals(Spacing.xl, t.xl)
        assertEquals(Spacing.xxl, t.xxl)
        assertEquals(Radius.xs, t.rXs)
        assertEquals(Radius.sm, t.rSm)
        assertEquals(Radius.md, t.rMd)
        assertEquals(Radius.mdLarge, t.rMdLarge)
        assertEquals(Radius.lg, t.rLg)
        assertEquals(Radius.xl, t.rXl)
    }

    @Test fun standardSemanticSizesMatchDocumentedDefaults() {
        val t = UIDensityTokens.Standard
        assertEquals(12.dp, t.cardCorner)
        assertEquals(10.dp, t.buttonCorner)
        assertEquals(10.dp, t.bubbleCorner)
        assertEquals(8.dp, t.chipCorner)
        assertEquals(12.dp, t.imageCorner)
        assertEquals(48.dp, t.touchTarget)
        assertEquals(52.dp, t.fieldHeight)
        assertEquals(32.dp, t.chipHeight)
        assertEquals(44.dp, t.menuItemDenseHeight)
        assertEquals(68.dp, t.tabBarHeight)
        assertEquals(74.dp, t.pluginTabBarReserve)
    }

    @Test fun compactScalesEveryDensityDrivenToken() {
        val c = UIDensityTokens.forDensity(UIDensity.COMPACT)
        val s = UIDensityTokens.Standard
        assertEquals(s.xs.value * 0.85f, c.xs.value, 0.001f)
        assertEquals(s.md.value * 0.85f, c.md.value, 0.001f)
        assertEquals(s.cardCorner.value * 0.85f, c.cardCorner.value, 0.001f)
        assertEquals(s.touchTarget.value * 0.85f, c.touchTarget.value, 0.001f)
        assertEquals(s.pluginTabBarReserve.value * 0.85f, c.pluginTabBarReserve.value, 0.001f)
        assertEquals(Radius.pill, c.rPill)
    }

    @Test fun comfortableScalesEveryDensityDrivenToken() {
        val c = UIDensityTokens.forDensity(UIDensity.COMFORTABLE)
        val s = UIDensityTokens.Standard
        assertEquals(s.lg.value * 1.2f, c.lg.value, 0.001f)
        assertEquals(s.rMd.value * 1.2f, c.rMd.value, 0.001f)
        assertEquals(s.buttonCorner.value * 1.2f, c.buttonCorner.value, 0.001f)
        assertEquals(s.iconLg.value * 1.2f, c.iconLg.value, 0.001f)
        assertEquals(s.tabBarHeight.value * 1.2f, c.tabBarHeight.value, 0.001f)
    }

    @Test fun overridesReplaceOnlyRequestedCorners() {
        val t = UIDensityTokens.forDensity(
            UIDensity.STANDARD,
            cardCornerOverride = 20,
            buttonCornerOverride = 18,
            fieldCornerOverride = 14,
            bubbleCornerOverride = 16,
            imageCornerOverride = 22
        )
        assertEquals(20.dp, t.cardCorner)
        assertEquals(18.dp, t.buttonCorner)
        assertEquals(14.dp, t.fieldCorner)
        assertEquals(16.dp, t.bubbleCorner)
        assertEquals(22.dp, t.imageCorner)
        assertEquals(UIDensityTokens.Standard.chipCorner, t.chipCorner)
    }

    @Test fun overridesAreScaledByDensity() {
        val t = UIDensityTokens.forDensity(
            UIDensity.COMPACT,
            cardCornerOverride = 20,
            imageCornerOverride = 10
        )
        assertEquals(17f, t.cardCorner.value, 0.001f)
        assertEquals(8.5f, t.imageCorner.value, 0.001f)
    }

    @Test fun scaleFunctionUsesDensityFactor() {
        assertEquals(100f, UIDensityTokens.forDensity(UIDensity.STANDARD).scale(100).value, 0.001f)
        assertEquals(85f, UIDensityTokens.forDensity(UIDensity.COMPACT).scale(100).value, 0.001f)
        assertEquals(120f, UIDensityTokens.forDensity(UIDensity.COMFORTABLE).scale(100).value, 0.001f)
        assertEquals(0f, UIDensityTokens.Standard.scale(0).value, 0.001f)
    }

    @Test fun semanticShapesUseMatchingCorners() {
        val t = UIDensityTokens.Standard
        assertEquals(t.cardShape, androidx.compose.foundation.shape.RoundedCornerShape(t.cardCorner))
        assertEquals(t.buttonShape, androidx.compose.foundation.shape.RoundedCornerShape(t.buttonCorner))
        assertEquals(t.fieldShape, androidx.compose.foundation.shape.RoundedCornerShape(t.fieldCorner))
        assertEquals(t.bubbleShape, androidx.compose.foundation.shape.RoundedCornerShape(t.bubbleCorner))
        assertEquals(t.chipShape, androidx.compose.foundation.shape.RoundedCornerShape(t.chipCorner))
    }

    @Test fun compactIsSmallerThanStandardAndComfortableLarger() {
        val c = UIDensityTokens.forDensity(UIDensity.COMPACT)
        val s = UIDensityTokens.Standard
        val m = UIDensityTokens.forDensity(UIDensity.COMFORTABLE)
        assertTrue(c.touchTarget < s.touchTarget)
        assertTrue(m.touchTarget > s.touchTarget)
        assertTrue(c.fieldHeight < s.fieldHeight)
        assertTrue(m.fieldHeight > s.fieldHeight)
        assertTrue(c.elevationMd < s.elevationMd)
        assertTrue(m.elevationMd > s.elevationMd)
    }
}
