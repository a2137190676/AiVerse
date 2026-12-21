package com.aiverse.core.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class WindowWidthContractTest {
    @Test fun compactBelow600() {
        assertEquals(WindowWidthClass.COMPACT, windowWidthClassOf(0))
        assertEquals(WindowWidthClass.COMPACT, windowWidthClassOf(320))
        assertEquals(WindowWidthClass.COMPACT, windowWidthClassOf(599))
    }

    @Test fun mediumBetween600And839() {
        assertEquals(WindowWidthClass.MEDIUM, windowWidthClassOf(600))
        assertEquals(WindowWidthClass.MEDIUM, windowWidthClassOf(700))
        assertEquals(WindowWidthClass.MEDIUM, windowWidthClassOf(839))
    }

    @Test fun expandedAt840AndAbove() {
        assertEquals(WindowWidthClass.EXPANDED, windowWidthClassOf(840))
        assertEquals(WindowWidthClass.EXPANDED, windowWidthClassOf(1280))
        assertEquals(WindowWidthClass.EXPANDED, windowWidthClassOf(3000))
    }

    @Test fun widthClassesAreOrdered() {
        assertEquals(listOf(WindowWidthClass.COMPACT, WindowWidthClass.MEDIUM, WindowWidthClass.EXPANDED), WindowWidthClass.entries)
        assertEquals(3, WindowWidthClass.entries.size)
    }
}
