package com.aiverse.core.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LineDiffContractTest {
    @Test fun identicalTextProducesOnlyContext() {
        val d = LineDiff.diff("a\nb", "a\nb")
        assertEquals(listOf(LineDiff.LineType.CONTEXT, LineDiff.LineType.CONTEXT), d.map { it.type })
        assertEquals(listOf("a", "b"), d.map { it.text })
    }

    @Test fun addedLineIsReported() {
        val d = LineDiff.diff("a", "a\nb")
        assertEquals(LineDiff.LineType.ADD, d.last().type)
        assertEquals("b", d.last().text)
        assertEquals(" a\n+b", LineDiff.toUnified("a", "a\nb"))
    }

    @Test fun removedLineIsReported() {
        val d = LineDiff.diff("a\nb", "a")
        assertEquals(LineDiff.LineType.REMOVE, d.last().type)
        assertEquals("b", d.last().text)
        assertEquals(" a\n-b", LineDiff.toUnified("a\nb", "a"))
    }

    @Test fun replacementContainsRemoveThenAdd() {
        val d = LineDiff.diff("a\nold\nz", "a\nnew\nz")
        assertTrue(d.any { it.type == LineDiff.LineType.REMOVE && it.text == "old" })
        assertTrue(d.any { it.type == LineDiff.LineType.ADD && it.text == "new" })
        assertEquals(listOf("a", "z"), d.filter { it.type == LineDiff.LineType.CONTEXT }.map { it.text })
    }

    @Test fun emptyToNonEmptyAndBack() {
        assertEquals(
            listOf(LineDiff.DiffLine(LineDiff.LineType.REMOVE, ""), LineDiff.DiffLine(LineDiff.LineType.ADD, "x")),
            LineDiff.diff("", "x")
        )
        assertEquals(
            listOf(LineDiff.DiffLine(LineDiff.LineType.REMOVE, "x"), LineDiff.DiffLine(LineDiff.LineType.ADD, "")),
            LineDiff.diff("x", "")
        )
    }

    @Test fun prefixMarkersRoundTripInUnifiedText() {
        val unified = LineDiff.toUnified("+keep", "-keep")
        assertEquals("-+keep\n+-keep", unified)
    }

    @Test fun multiLineReorderKeepsLcsContext() {
        val d = LineDiff.diff("a\nb\nc", "b\nc\na")
        assertTrue(d.any { it.type == LineDiff.LineType.REMOVE && it.text == "a" })
        assertTrue(d.any { it.type == LineDiff.LineType.ADD && it.text == "a" })
        assertEquals(2, d.count { it.type == LineDiff.LineType.CONTEXT })
    }

    @Test fun blankLinesParticipateAsContent() {
        val d = LineDiff.diff("a\n\nb", "a\n\n\nb")
        assertEquals(1, d.count { it.type == LineDiff.LineType.ADD && it.text == "" })
        assertEquals(3, d.count { it.type == LineDiff.LineType.CONTEXT })
    }
}
