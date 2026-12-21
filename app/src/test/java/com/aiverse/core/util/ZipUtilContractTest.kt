package com.aiverse.core.util

import java.io.ByteArrayInputStream
import java.util.zip.ZipInputStream
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ZipUtilContractTest {
    private fun unzip(bytes: ByteArray): Map<String, ByteArray> {
        val out = linkedMapOf<String, ByteArray>()
        ZipInputStream(ByteArrayInputStream(bytes)).use { zis ->
            while (true) {
                val entry = zis.nextEntry ?: break
                out[entry.name] = zis.readBytes()
            }
        }
        return out
    }

    @Test fun emptyEntryListIsValidEmptyZip() {
        val z = buildZip(emptyList())
        assertNotNull(z)
        assertEquals(emptyMap<String, ByteArray>(), unzip(z!!))
    }

    @Test fun singleFileRoundTrip() {
        val data = "hello".toByteArray()
        val map = unzip(buildZip(listOf("a.txt" to data))!!)
        assertEquals(setOf("a.txt"), map.keys)
        assertArrayEquals(data, map["a.txt"])
    }

    @Test fun nestedPathRoundTrips() {
        val map = unzip(buildZip(listOf("dir/sub/a.bin" to byteArrayOf(1, 2, 3)))!!)
        assertEquals(setOf("dir/sub/a.bin"), map.keys)
        assertArrayEquals(byteArrayOf(1, 2, 3), map["dir/sub/a.bin"])
    }

    @Test fun multipleEntriesKeepNamesAndContents() {
        val map = unzip(buildZip(listOf("a" to "1".toByteArray(), "b" to "22".toByteArray(), "c/d" to "333".toByteArray()))!!)
        assertEquals(listOf("a", "b", "c/d"), map.keys.toList())
        assertEquals("1", String(map.getValue("a")))
        assertEquals("22", String(map.getValue("b")))
        assertEquals("333", String(map.getValue("c/d")))
    }

    @Test fun binaryBytesArePreserved() {
        val all = ByteArray(256) { it.toByte() }
        val map = unzip(buildZip(listOf("all.bin" to all))!!)
        assertArrayEquals(all, map.getValue("all.bin"))
    }

    @Test fun duplicateEntryNamesReturnNullBecauseZipRejectsThem() {
        assertNull(buildZip(listOf("dup" to byteArrayOf(1), "dup" to byteArrayOf(2))))
    }
}
