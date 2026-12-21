package com.aiverse.core.util

import java.util.zip.ZipInputStream
import org.junit.Assert.assertEquals
import org.junit.Test

class ZipUtilRoundTripTest {
    @Test fun entryContentReadable() {
        val zip = buildZip(listOf("a.txt" to "hi".toByteArray()))!!
        val input = ZipInputStream(zip.inputStream())
        assertEquals("a.txt", input.nextEntry.name)
        assertEquals("hi", input.readBytes().decodeToString())
    }
}
