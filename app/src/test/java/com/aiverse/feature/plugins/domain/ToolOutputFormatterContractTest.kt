package com.aiverse.feature.plugins.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ToolOutputFormatterContractTest {
    private fun fmt(vararg parts: ByteArray): ToolOutputFormatter =
        ToolOutputFormatter(10).apply {
            parts.forEach(::feed)
            finish()
        }

    @Test fun plainTextSplitsLines() {
        val f = fmt("one\ntwo\n".toByteArray())
        assertEquals(listOf("one", "two"), f.snapshot())
        assertNull(f.exitCode)
    }

    @Test fun stripsAnsiCsiColors() {
        val f = fmt("\u001B[31mred\u001B[0m\n".toByteArray())
        assertEquals(listOf("red"), f.snapshot())
    }

    @Test fun stripsOscSequencesTerminatedByBell() {
        val f = fmt("\u001B]0;title\u0007visible\n".toByteArray())
        assertEquals(listOf("visible"), f.snapshot())
    }

    @Test fun stripsOscSequencesTerminatedBySt() {
        val f = fmt("\u001B]0;title\u001B\\shown\n".toByteArray())
        assertEquals(listOf("shown"), f.snapshot())
    }

    @Test fun carriageReturnReplacesCurrentLine() {
        val f = fmt("progress 10\rprogress 100\n".toByteArray())
        assertEquals(listOf("progress 100"), f.snapshot())
    }

    @Test fun backspaceDeletesPreviousCharacter() {
        val f = fmt("abc\bZ\n".toByteArray())
        assertEquals(listOf("abZ"), f.snapshot())
    }

    @Test fun controlCharactersAreDropped() {
        val f = fmt("a\u0001\u0002b\n".toByteArray())
        assertEquals(listOf("ab"), f.snapshot())
    }

    @Test fun exitMarkerSetsCodeAndStopsFurtherLines() {
        val f = fmt("work\n[command exited: 7]\nprompt$ ".toByteArray())
        assertEquals(7, f.exitCode)
        assertEquals(listOf("work"), f.snapshot())
    }

    @Test fun malformedExitMarkerIsJustText() {
        val f = fmt("[command exited: x]\n".toByteArray())
        assertNull(f.exitCode)
        assertEquals(listOf("[command exited: x]"), f.snapshot())
    }

    @Test fun limitsVisibleLineCount() {
        val f = ToolOutputFormatter(3)
        repeat(5) { f.feed("line$it\n".toByteArray()) }
        f.finish()
        assertEquals(listOf("line2", "line3", "line4"), f.snapshot())
    }

    @Test fun keepsPartialFinalLineInSnapshotAndCommitsOnFinish() {
        val f = ToolOutputFormatter(5)
        f.feed("tail".toByteArray())
        assertEquals(listOf("tail"), f.snapshot())
        f.finish()
        assertEquals(listOf("tail"), f.snapshot())
    }

    @Test fun decodesUtf8SplitAcrossChunks() {
        val bytes = "中文😀\n".toByteArray(Charsets.UTF_8)
        val f = ToolOutputFormatter(5)
        f.feed(bytes.copyOfRange(0, 2))
        f.feed(bytes.copyOfRange(2, bytes.size))
        f.finish()
        assertEquals(listOf("中文😀"), f.snapshot())
    }

    @Test fun malformedUtf8IsReplaced() {
        val f = fmt(byteArrayOf(0xC3.toByte(), 0x28, '\n'.code.toByte()))
        assertEquals(1, f.snapshot().size)
        assertEquals('\uFFFD', f.snapshot().first()[0])
    }

    @Test fun emptyFeedDoesNothingAndTabIsPreserved() {
        val f = ToolOutputFormatter(5)
        f.feed(ByteArray(0))
        f.feed("a\tb\n".toByteArray())
        f.finish()
        assertEquals(listOf("a\tb"), f.snapshot())
    }
}
