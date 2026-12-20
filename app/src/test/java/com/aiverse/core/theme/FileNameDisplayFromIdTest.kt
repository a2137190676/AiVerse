package com.aiverse.core.theme

import org.junit.Assert.assertEquals
import org.junit.Test
class FileNameDisplayFromIdTest {
    @Test fun parsesAndFallsBack() {
        assertEquals(FileNameDisplay.TWO_LINES, FileNameDisplay.fromId("two_lines"))
        assertEquals(FileNameDisplay.SINGLE_LINE_SCROLL, FileNameDisplay.fromId("unknown"))
    }
}
