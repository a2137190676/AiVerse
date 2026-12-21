package com.aiverse.feature.git.domain

import com.aiverse.core.util.LineDiff
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PatchDiffParserContractTest {
    @Test fun emptyOrHeaderOnlyPatchReturnsEmpty() {
        assertTrue(PatchDiffParser.parsePatch("").isEmpty())
        assertTrue(PatchDiffParser.parsePatch("diff --git a/x b/x\n--- a/x\n+++ b/x\n").isEmpty())
        assertTrue(PatchDiffParser.parsePatch("not a patch").isEmpty())
    }

    @Test fun singleHunkTracksLineNumbers() {
        val rows = PatchDiffParser.parsePatch("@@ -1,3 +1,3 @@\n ctx\n-old\n+new\n tail")
        assertEquals(4, rows.size)
        assertEquals(PatchLine(LineDiff.LineType.CONTEXT, "ctx", 1, 1), rows[0])
        assertEquals(PatchLine(LineDiff.LineType.REMOVE, "old", 2, null), rows[1])
        assertEquals(PatchLine(LineDiff.LineType.ADD, "new", null, 2), rows[2])
        assertEquals(PatchLine(LineDiff.LineType.CONTEXT, "tail", 3, 3), rows[3])
    }

    @Test fun omittedCountsAreAccepted() {
        val rows = PatchDiffParser.parsePatch("@@ -5 +8 @@\n-a\n+b")
        assertEquals(5, rows[0].oldLineNum)
        assertEquals(8, rows[1].newLineNum)
        assertNull(rows[0].newLineNum)
        assertNull(rows[1].oldLineNum)
    }

    @Test fun multipleHunksResetLineNumbers() {
        val patch = "@@ -1,1 +1,1 @@\n-a\n+b\n@@ -10,2 +20,2 @@\n c\n-d\n+e"
        val rows = PatchDiffParser.parsePatch(patch)
        assertEquals(5, rows.size)
        assertEquals(10, rows[2].oldLineNum)
        assertEquals(20, rows[2].newLineNum)
        assertEquals(11, rows[3].oldLineNum)
        assertEquals(21, rows[4].newLineNum)
    }

    @Test fun noNewlineMarkerIsIgnored() {
        val rows = PatchDiffParser.parsePatch("@@ -1,1 +1,1 @@\n-a\n\\ No newline at end of file\n+a")
        assertEquals(2, rows.size)
        assertEquals(LineDiff.LineType.REMOVE, rows[0].type)
        assertEquals(LineDiff.LineType.ADD, rows[1].type)
    }

    @Test fun blankRawLineIsTreatedAsEmptyContext() {
        val rows = PatchDiffParser.parsePatch("@@ -2,2 +2,2 @@\n\n-x")
        assertEquals(2, rows.size)
        assertEquals(PatchLine(LineDiff.LineType.CONTEXT, "", 2, 2), rows[0])
        assertEquals(3, rows[1].oldLineNum)
    }

    @Test fun addedAndRemovedPrefixOnlyStrippedOnce() {
        val rows = PatchDiffParser.parsePatch("@@ -1,1 +1,1 @@\n--literal\n++literal")
        assertEquals("-literal", rows[0].text)
        assertEquals("+literal", rows[1].text)
    }

    @Test fun contentBeforeAnyValidHunkIsIgnored() {
        val rows = PatchDiffParser.parsePatch("+junk\n@@ broken\n-more\n@@ -1,1 +1,1 @@\n+real")
        assertEquals(1, rows.size)
        assertEquals("real", rows[0].text)
        assertEquals(1, rows[0].newLineNum)
    }

    @Test fun malformedHunkHeaderDoesNotStartHunk() {
        val rows = PatchDiffParser.parsePatch("@@ -x +y @@\n+a")
        assertTrue(rows.isEmpty())
    }
}
