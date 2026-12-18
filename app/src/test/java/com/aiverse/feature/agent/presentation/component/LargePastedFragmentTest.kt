package com.aiverse.feature.agent.presentation.component

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class LargePastedFragmentTest {

    @Test
    fun normalTyping_returnsNull() {
        assertNull(largePastedFragment("hello", "hello world"))
    }

    @Test
    fun deletion_returnsNull() {
        assertNull(largePastedFragment(lines(1000), lines(500)))
    }

    @Test
    fun largeAsciiPaste_returnsInserted() {
        val pasted = lines(650)
        assertEquals(pasted, largePastedFragment("旧草稿", "旧草稿$pasted"))
    }

    @Test
    fun pasteInMiddle_returnsOnlyInserted() {
        val pasted = lines(LARGE_PASTE_TEXT_LINES)
        val old = "开头结尾"
        assertEquals(pasted, largePastedFragment(old, "开头${pasted}结尾"))
    }

    @Test
    fun belowLineThreshold_returnsNull() {
        assertNull(largePastedFragment("", lines(LARGE_PASTE_TEXT_LINES - 1)))
    }

    @Test
    fun replaceSelectionWithLargeText_returnsInserted() {
        val pasted = lines(800)
        val old = "旧草稿".repeat(100)
        assertEquals(pasted, largePastedFragment(old, pasted))
    }

    private fun lines(count: Int): String = (1..count).joinToString("\n") { "第 $it 行内容" }
}
