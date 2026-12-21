package com.aiverse.feature.settings.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProviderKeyImporterContractTest {
    private fun success(text: String, existing: List<ProviderKey> = emptyList()): ProviderKeyImportResult.Success {
        val r = ProviderKeyImporter.parse(text, existing)
        assertTrue("expected success but was $r", r is ProviderKeyImportResult.Success)
        return r as ProviderKeyImportResult.Success
    }
    private fun failure(text: String, line: Int, reason: ProviderKeyImportError) {
        val r = ProviderKeyImporter.parse(text)
        assertEquals(ProviderKeyImportResult.Failure(line, reason), r)
    }

    @Test fun emptyAndBlankTextProduceEmptySuccess() {
        assertTrue(success("").keys.isEmpty())
        assertTrue(success("   \n\n  ").keys.isEmpty())
        assertEquals(0, success("").skippedDuplicates)
    }

    @Test fun parsesSingleKeyWithDefaults() {
        val r = success("sk-abc_123.XYZ")
        assertEquals(1, r.keys.size)
        assertEquals("sk-abc_123.XYZ", r.keys[0].value)
        assertEquals(DEFAULT_KEY_WEIGHT, r.keys[0].weight)
        assertEquals("", r.keys[0].name)
        assertEquals(0, r.skippedDuplicates)
    }

    @Test fun parsesNameAndWeightColumns() {
        val r = success("key1,主号,5\nkey2,备用,0")
        assertEquals(listOf("key1", "key2"), r.keys.map { it.value })
        assertEquals(listOf("主号", "备用"), r.keys.map { it.name })
        assertEquals(listOf(5, 0), r.keys.map { it.weight })
    }

    @Test fun blankWeightUsesDefaultWhileBlankNameIsAllowed() {
        val r = success("key1,,3\nkey2,,\nkey3, ,")
        assertEquals(3, r.keys.size)
        assertEquals(3, r.keys[0].weight)
        assertEquals(DEFAULT_KEY_WEIGHT, r.keys[1].weight)
        assertEquals("", r.keys[1].name)
        assertEquals(DEFAULT_KEY_WEIGHT, r.keys[2].weight)
        assertEquals("", r.keys[2].name)
    }

    @Test fun skipsBlankLinesButReportsOriginalLineNumbers() {
        val r = success("\n\nkey1\n   \nkey2")
        assertEquals(2, r.keys.size)
        failure("\n\nbad key!", 3, ProviderKeyImportError.INVALID_KEY)
    }

    @Test fun skipsExistingAndBatchDuplicates() {
        val existing = listOf(ProviderKey(value = "old", weight = 2, name = "Old"))
        val r = success("old,New,9\nnew\nnew,Again,2\nfresh", existing)
        assertEquals(listOf("new", "fresh"), r.keys.map { it.value })
        assertEquals(2, r.skippedDuplicates)
        assertEquals(1, r.keys[0].weight)
    }

    @Test fun deduplicatesExistingNamesCaseSensitivelyByValue() {
        val existing = listOf(ProviderKey(value = "abc", weight = 1))
        val r = success("ABC\nabc", existing)
        assertEquals(listOf("ABC"), r.keys.map { it.value })
        assertEquals(1, r.skippedDuplicates)
    }

    @Test fun rejectsEmptyKeyColumn() {
        failure(",name", 1, ProviderKeyImportError.EMPTY_KEY)
        failure(" ,name,1", 1, ProviderKeyImportError.EMPTY_KEY)
    }

    @Test fun rejectsInvalidKeyCharacters() {
        listOf("a b", "a/b", "a:b", "中文", "a@b", "key#1").forEach { bad ->
            val first = bad.lineSequence().first()
            failure(first, 1, ProviderKeyImportError.INVALID_KEY)
        }
        failure("ok\nbad key", 2, ProviderKeyImportError.INVALID_KEY)
    }

    @Test fun rejectsTooManyColumns() {
        failure("a,b,c,d", 1, ProviderKeyImportError.TOO_MANY_COLUMNS)
        failure("a,b,c,d,e", 1, ProviderKeyImportError.TOO_MANY_COLUMNS)
        failure("\na,b,c,d", 2, ProviderKeyImportError.TOO_MANY_COLUMNS)
    }

    @Test fun rejectsInvalidWeightVariants() {
        listOf("x", "-1", "1000001", "1.5", "inf").forEach { bad ->
            failure("key,,$bad", 1, ProviderKeyImportError.INVALID_WEIGHT)
        }
        failure("ok\nkey,name,bad", 2, ProviderKeyImportError.INVALID_WEIGHT)
    }

    @Test fun acceptsWeightBoundaryValues() {
        val r = success("a,,0\nb,,1000000")
        assertEquals(listOf(0, 1000000), r.keys.map { it.weight })
        assertEquals(MAX_KEY_WEIGHT, 1000000)
    }

    @Test fun failureAbortsWholeBatchNotPartialResult() {
        failure("good\nbad key", 2, ProviderKeyImportError.INVALID_KEY)
        val r = ProviderKeyImporter.parse("good\nbad key\nlater")
        assertTrue(r is ProviderKeyImportResult.Failure)
        assertEquals(2, (r as ProviderKeyImportResult.Failure).lineNumber)
    }

    @Test fun trimsColumnsAroundCommas() {
        val r = success("  key1  ,  名称  ,  2  ")
        assertEquals("key1", r.keys[0].value)
        assertEquals("名称", r.keys[0].name)
        assertEquals(2, r.keys[0].weight)
    }
}
