package com.aiverse.core.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TextLimitsBoundaryMatrixTest {
    @Test
    fun truncateUtf8Bytes_boundaryMatrix() {
        run {
            val source = "ééé"
            val actual = source.truncateToUtf8Bytes(1)
            assertEquals("", actual)
            assertEquals(0, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "ééé"
            val actual = source.truncateToUtf8Bytes(2)
            assertEquals("é", actual)
            assertEquals(1, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "ééé"
            val actual = source.truncateToUtf8Bytes(3)
            assertEquals("é", actual)
            assertEquals(1, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "ééé"
            val actual = source.truncateToUtf8Bytes(4)
            assertEquals("éé", actual)
            assertEquals(2, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "ééé"
            val actual = source.truncateToUtf8Bytes(5)
            assertEquals("éé", actual)
            assertEquals(2, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "ééé"
            val actual = source.truncateToUtf8Bytes(6)
            assertEquals("ééé", actual)
            assertEquals(3, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "ééé"
            val actual = source.truncateToUtf8Bytes(7)
            assertEquals("ééé", actual)
            assertEquals(3, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "ééé"
            val actual = source.truncateToUtf8Bytes(8)
            assertEquals("ééé", actual)
            assertEquals(3, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "ééé"
            val actual = source.truncateToUtf8Bytes(9)
            assertEquals("ééé", actual)
            assertEquals(3, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "ééé"
            val actual = source.truncateToUtf8Bytes(10)
            assertEquals("ééé", actual)
            assertEquals(3, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "ééé"
            val actual = source.truncateToUtf8Bytes(12)
            assertEquals("ééé", actual)
            assertEquals(3, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "ééé"
            val actual = source.truncateToUtf8Bytes(14)
            assertEquals("ééé", actual)
            assertEquals(3, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "ééé"
            val actual = source.truncateToUtf8Bytes(16)
            assertEquals("ééé", actual)
            assertEquals(3, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "ééé"
            val actual = source.truncateToUtf8Bytes(18)
            assertEquals("ééé", actual)
            assertEquals(3, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "ééé"
            val actual = source.truncateToUtf8Bytes(20)
            assertEquals("ééé", actual)
            assertEquals(3, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "ééé"
            val actual = source.truncateToUtf8Bytes(24)
            assertEquals("ééé", actual)
            assertEquals(3, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "ééé"
            val actual = source.truncateToUtf8Bytes(30)
            assertEquals("ééé", actual)
            assertEquals(3, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "中中中"
            val actual = source.truncateToUtf8Bytes(1)
            assertEquals("", actual)
            assertEquals(0, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "中中中"
            val actual = source.truncateToUtf8Bytes(2)
            assertEquals("", actual)
            assertEquals(0, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "中中中"
            val actual = source.truncateToUtf8Bytes(3)
            assertEquals("中", actual)
            assertEquals(1, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "中中中"
            val actual = source.truncateToUtf8Bytes(4)
            assertEquals("中", actual)
            assertEquals(1, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "中中中"
            val actual = source.truncateToUtf8Bytes(5)
            assertEquals("中", actual)
            assertEquals(1, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "中中中"
            val actual = source.truncateToUtf8Bytes(6)
            assertEquals("中中", actual)
            assertEquals(2, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "中中中"
            val actual = source.truncateToUtf8Bytes(7)
            assertEquals("中中", actual)
            assertEquals(2, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "中中中"
            val actual = source.truncateToUtf8Bytes(8)
            assertEquals("中中", actual)
            assertEquals(2, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "中中中"
            val actual = source.truncateToUtf8Bytes(9)
            assertEquals("中中中", actual)
            assertEquals(3, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "中中中"
            val actual = source.truncateToUtf8Bytes(10)
            assertEquals("中中中", actual)
            assertEquals(3, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "中中中"
            val actual = source.truncateToUtf8Bytes(12)
            assertEquals("中中中", actual)
            assertEquals(3, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "中中中"
            val actual = source.truncateToUtf8Bytes(14)
            assertEquals("中中中", actual)
            assertEquals(3, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "中中中"
            val actual = source.truncateToUtf8Bytes(16)
            assertEquals("中中中", actual)
            assertEquals(3, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "中中中"
            val actual = source.truncateToUtf8Bytes(18)
            assertEquals("中中中", actual)
            assertEquals(3, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "中中中"
            val actual = source.truncateToUtf8Bytes(20)
            assertEquals("中中中", actual)
            assertEquals(3, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "中中中"
            val actual = source.truncateToUtf8Bytes(24)
            assertEquals("中中中", actual)
            assertEquals(3, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "中中中"
            val actual = source.truncateToUtf8Bytes(30)
            assertEquals("中中中", actual)
            assertEquals(3, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "😀😀"
            val actual = source.truncateToUtf8Bytes(1)
            assertEquals("", actual)
            assertEquals(0, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "😀😀"
            val actual = source.truncateToUtf8Bytes(2)
            assertEquals("", actual)
            assertEquals(0, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "😀😀"
            val actual = source.truncateToUtf8Bytes(3)
            assertEquals("", actual)
            assertEquals(0, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "😀😀"
            val actual = source.truncateToUtf8Bytes(4)
            assertEquals("", actual)
            assertEquals(0, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "😀😀"
            val actual = source.truncateToUtf8Bytes(5)
            assertEquals("", actual)
            assertEquals(0, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "😀😀"
            val actual = source.truncateToUtf8Bytes(6)
            assertEquals("😀", actual)
            assertEquals(2, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "😀😀"
            val actual = source.truncateToUtf8Bytes(7)
            assertEquals("😀", actual)
            assertEquals(2, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "😀😀"
            val actual = source.truncateToUtf8Bytes(8)
            assertEquals("😀", actual)
            assertEquals(2, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "😀😀"
            val actual = source.truncateToUtf8Bytes(9)
            assertEquals("😀", actual)
            assertEquals(2, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "😀😀"
            val actual = source.truncateToUtf8Bytes(10)
            assertEquals("😀", actual)
            assertEquals(2, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "😀😀"
            val actual = source.truncateToUtf8Bytes(12)
            assertEquals("😀😀", actual)
            assertEquals(2, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "😀😀"
            val actual = source.truncateToUtf8Bytes(14)
            assertEquals("😀😀", actual)
            assertEquals(2, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "😀😀"
            val actual = source.truncateToUtf8Bytes(16)
            assertEquals("😀😀", actual)
            assertEquals(2, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "😀😀"
            val actual = source.truncateToUtf8Bytes(18)
            assertEquals("😀😀", actual)
            assertEquals(2, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "😀😀"
            val actual = source.truncateToUtf8Bytes(20)
            assertEquals("😀😀", actual)
            assertEquals(2, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "😀😀"
            val actual = source.truncateToUtf8Bytes(24)
            assertEquals("😀😀", actual)
            assertEquals(2, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "😀😀"
            val actual = source.truncateToUtf8Bytes(30)
            assertEquals("😀😀", actual)
            assertEquals(2, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "aé中😀"
            val actual = source.truncateToUtf8Bytes(1)
            assertEquals("a", actual)
            assertEquals(1, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "aé中😀"
            val actual = source.truncateToUtf8Bytes(2)
            assertEquals("a", actual)
            assertEquals(1, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "aé中😀"
            val actual = source.truncateToUtf8Bytes(3)
            assertEquals("aé", actual)
            assertEquals(2, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "aé中😀"
            val actual = source.truncateToUtf8Bytes(4)
            assertEquals("aé", actual)
            assertEquals(2, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "aé中😀"
            val actual = source.truncateToUtf8Bytes(5)
            assertEquals("aé", actual)
            assertEquals(2, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "aé中😀"
            val actual = source.truncateToUtf8Bytes(6)
            assertEquals("aé中", actual)
            assertEquals(3, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "aé中😀"
            val actual = source.truncateToUtf8Bytes(7)
            assertEquals("aé中", actual)
            assertEquals(3, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "aé中😀"
            val actual = source.truncateToUtf8Bytes(8)
            assertEquals("aé中", actual)
            assertEquals(3, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "aé中😀"
            val actual = source.truncateToUtf8Bytes(9)
            assertEquals("aé中", actual)
            assertEquals(3, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "aé中😀"
            val actual = source.truncateToUtf8Bytes(10)
            assertEquals("aé中", actual)
            assertEquals(3, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "aé中😀"
            val actual = source.truncateToUtf8Bytes(12)
            assertEquals("aé中😀", actual)
            assertEquals(4, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "aé中😀"
            val actual = source.truncateToUtf8Bytes(14)
            assertEquals("aé中😀", actual)
            assertEquals(4, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "aé中😀"
            val actual = source.truncateToUtf8Bytes(16)
            assertEquals("aé中😀", actual)
            assertEquals(4, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "aé中😀"
            val actual = source.truncateToUtf8Bytes(18)
            assertEquals("aé中😀", actual)
            assertEquals(4, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "aé中😀"
            val actual = source.truncateToUtf8Bytes(20)
            assertEquals("aé中😀", actual)
            assertEquals(4, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "aé中😀"
            val actual = source.truncateToUtf8Bytes(24)
            assertEquals("aé中😀", actual)
            assertEquals(4, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "aé中😀"
            val actual = source.truncateToUtf8Bytes(30)
            assertEquals("aé中😀", actual)
            assertEquals(4, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "long-ascii-string"
            val actual = source.truncateToUtf8Bytes(1)
            assertEquals("l", actual)
            assertEquals(1, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "long-ascii-string"
            val actual = source.truncateToUtf8Bytes(2)
            assertEquals("lo", actual)
            assertEquals(2, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "long-ascii-string"
            val actual = source.truncateToUtf8Bytes(3)
            assertEquals("lon", actual)
            assertEquals(3, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "long-ascii-string"
            val actual = source.truncateToUtf8Bytes(4)
            assertEquals("long", actual)
            assertEquals(4, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "long-ascii-string"
            val actual = source.truncateToUtf8Bytes(5)
            assertEquals("long-", actual)
            assertEquals(5, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "long-ascii-string"
            val actual = source.truncateToUtf8Bytes(6)
            assertEquals("long-a", actual)
            assertEquals(6, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "long-ascii-string"
            val actual = source.truncateToUtf8Bytes(7)
            assertEquals("long-as", actual)
            assertEquals(7, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "long-ascii-string"
            val actual = source.truncateToUtf8Bytes(8)
            assertEquals("long-asc", actual)
            assertEquals(8, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "long-ascii-string"
            val actual = source.truncateToUtf8Bytes(9)
            assertEquals("long-asci", actual)
            assertEquals(9, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "long-ascii-string"
            val actual = source.truncateToUtf8Bytes(10)
            assertEquals("long-ascii", actual)
            assertEquals(10, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "long-ascii-string"
            val actual = source.truncateToUtf8Bytes(12)
            assertEquals("long-ascii-s", actual)
            assertEquals(12, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "long-ascii-string"
            val actual = source.truncateToUtf8Bytes(14)
            assertEquals("long-ascii-str", actual)
            assertEquals(14, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "long-ascii-string"
            val actual = source.truncateToUtf8Bytes(16)
            assertEquals("long-ascii-strin", actual)
            assertEquals(16, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "long-ascii-string"
            val actual = source.truncateToUtf8Bytes(18)
            assertEquals("long-ascii-string", actual)
            assertEquals(17, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "long-ascii-string"
            val actual = source.truncateToUtf8Bytes(20)
            assertEquals("long-ascii-string", actual)
            assertEquals(17, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "long-ascii-string"
            val actual = source.truncateToUtf8Bytes(24)
            assertEquals("long-ascii-string", actual)
            assertEquals(17, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "long-ascii-string"
            val actual = source.truncateToUtf8Bytes(30)
            assertEquals("long-ascii-string", actual)
            assertEquals(17, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "xxxxxxxxxxxxxxxxxxxxxxxxxxxxxx中"
            val actual = source.truncateToUtf8Bytes(1)
            assertEquals("x", actual)
            assertEquals(1, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "xxxxxxxxxxxxxxxxxxxxxxxxxxxxxx中"
            val actual = source.truncateToUtf8Bytes(2)
            assertEquals("xx", actual)
            assertEquals(2, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "xxxxxxxxxxxxxxxxxxxxxxxxxxxxxx中"
            val actual = source.truncateToUtf8Bytes(3)
            assertEquals("xxx", actual)
            assertEquals(3, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "xxxxxxxxxxxxxxxxxxxxxxxxxxxxxx中"
            val actual = source.truncateToUtf8Bytes(4)
            assertEquals("xxxx", actual)
            assertEquals(4, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "xxxxxxxxxxxxxxxxxxxxxxxxxxxxxx中"
            val actual = source.truncateToUtf8Bytes(5)
            assertEquals("xxxxx", actual)
            assertEquals(5, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "xxxxxxxxxxxxxxxxxxxxxxxxxxxxxx中"
            val actual = source.truncateToUtf8Bytes(6)
            assertEquals("xxxxxx", actual)
            assertEquals(6, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "xxxxxxxxxxxxxxxxxxxxxxxxxxxxxx中"
            val actual = source.truncateToUtf8Bytes(7)
            assertEquals("xxxxxxx", actual)
            assertEquals(7, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "xxxxxxxxxxxxxxxxxxxxxxxxxxxxxx中"
            val actual = source.truncateToUtf8Bytes(8)
            assertEquals("xxxxxxxx", actual)
            assertEquals(8, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "xxxxxxxxxxxxxxxxxxxxxxxxxxxxxx中"
            val actual = source.truncateToUtf8Bytes(9)
            assertEquals("xxxxxxxxx", actual)
            assertEquals(9, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "xxxxxxxxxxxxxxxxxxxxxxxxxxxxxx中"
            val actual = source.truncateToUtf8Bytes(10)
            assertEquals("xxxxxxxxxx", actual)
            assertEquals(10, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "xxxxxxxxxxxxxxxxxxxxxxxxxxxxxx中"
            val actual = source.truncateToUtf8Bytes(12)
            assertEquals("xxxxxxxxxxxx", actual)
            assertEquals(12, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "xxxxxxxxxxxxxxxxxxxxxxxxxxxxxx中"
            val actual = source.truncateToUtf8Bytes(14)
            assertEquals("xxxxxxxxxxxxxx", actual)
            assertEquals(14, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "xxxxxxxxxxxxxxxxxxxxxxxxxxxxxx中"
            val actual = source.truncateToUtf8Bytes(16)
            assertEquals("xxxxxxxxxxxxxxxx", actual)
            assertEquals(16, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "xxxxxxxxxxxxxxxxxxxxxxxxxxxxxx中"
            val actual = source.truncateToUtf8Bytes(18)
            assertEquals("xxxxxxxxxxxxxxxxxx", actual)
            assertEquals(18, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "xxxxxxxxxxxxxxxxxxxxxxxxxxxxxx中"
            val actual = source.truncateToUtf8Bytes(20)
            assertEquals("xxxxxxxxxxxxxxxxxxxx", actual)
            assertEquals(20, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "xxxxxxxxxxxxxxxxxxxxxxxxxxxxxx中"
            val actual = source.truncateToUtf8Bytes(24)
            assertEquals("xxxxxxxxxxxxxxxxxxxxxxxx", actual)
            assertEquals(24, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "xxxxxxxxxxxxxxxxxxxxxxxxxxxxxx中"
            val actual = source.truncateToUtf8Bytes(30)
            assertEquals("xxxxxxxxxxxxxxxxxxxxxxxxxxxxxx", actual)
            assertEquals(30, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "🙂🙃😀"
            val actual = source.truncateToUtf8Bytes(1)
            assertEquals("", actual)
            assertEquals(0, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "🙂🙃😀"
            val actual = source.truncateToUtf8Bytes(2)
            assertEquals("", actual)
            assertEquals(0, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "🙂🙃😀"
            val actual = source.truncateToUtf8Bytes(3)
            assertEquals("", actual)
            assertEquals(0, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "🙂🙃😀"
            val actual = source.truncateToUtf8Bytes(4)
            assertEquals("", actual)
            assertEquals(0, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "🙂🙃😀"
            val actual = source.truncateToUtf8Bytes(5)
            assertEquals("", actual)
            assertEquals(0, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "🙂🙃😀"
            val actual = source.truncateToUtf8Bytes(6)
            assertEquals("🙂", actual)
            assertEquals(2, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "🙂🙃😀"
            val actual = source.truncateToUtf8Bytes(7)
            assertEquals("🙂", actual)
            assertEquals(2, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
        run {
            val source = "🙂🙃😀"
            val actual = source.truncateToUtf8Bytes(8)
            assertEquals("🙂", actual)
            assertEquals(2, actual.length)
            assertTrue(actual.length <= source.length)
            assertTrue(source.startsWith(actual))
            assertTrue(actual.toByteArray(Charsets.UTF_8).size >= 0)
        }
    }
}
