package com.aiverse.core.theme

import org.junit.Assert.assertEquals
import org.junit.Test
class FileTreeIndentFromIdTest {
    @Test fun parsesAndFallsBack() {
        assertEquals(FileTreeIndentDensity.COMPACT, FileTreeIndentDensity.fromId("compact"))
        assertEquals(FileTreeIndentDensity.STANDARD, FileTreeIndentDensity.fromId(null))
    }
}
