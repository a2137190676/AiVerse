package com.aiverse.core.util

import org.junit.Assert.assertNotNull
import org.junit.Test
class ZipUtilSingleEntryTest {
    @Test fun buildsZip() { assertNotNull(buildZip(listOf("a.txt" to "hello".toByteArray()))) }
}
