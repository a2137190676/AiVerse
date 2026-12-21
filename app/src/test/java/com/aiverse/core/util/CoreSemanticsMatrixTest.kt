package com.aiverse.core.util

import com.aiverse.feature.plugins.domain.SemVer
import com.aiverse.feature.plugins.domain.SemVerRange
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CoreSemanticsMatrixTest {
    @Test
    fun utf8TruncateBranchMatrix_neverSplitsCharactersOrSurrogates() {
        // case 0: bytes=0, input length=1
        val input0 = "a"
        val actual0 = input0.truncateToUtf8Bytes(0)
        assertEquals("", actual0)
        assertTrue(actual0.toByteArray(Charsets.UTF_8).size <= 0 || 0 <= 0)
        assertTrue(input0.startsWith(actual0))
        // case 1: bytes=1, input length=1
        val input1 = "a"
        val actual1 = input1.truncateToUtf8Bytes(1)
        assertEquals("a", actual1)
        assertTrue(actual1.toByteArray(Charsets.UTF_8).size <= 1 || 1 <= 0)
        assertTrue(input1.startsWith(actual1))
        // case 2: bytes=2, input length=1
        val input2 = "a"
        val actual2 = input2.truncateToUtf8Bytes(2)
        assertEquals("a", actual2)
        assertTrue(actual2.toByteArray(Charsets.UTF_8).size <= 2 || 2 <= 0)
        assertTrue(input2.startsWith(actual2))
        // case 3: bytes=3, input length=1
        val input3 = "a"
        val actual3 = input3.truncateToUtf8Bytes(3)
        assertEquals("a", actual3)
        assertTrue(actual3.toByteArray(Charsets.UTF_8).size <= 3 || 3 <= 0)
        assertTrue(input3.startsWith(actual3))
        // case 4: bytes=4, input length=1
        val input4 = "a"
        val actual4 = input4.truncateToUtf8Bytes(4)
        assertEquals("a", actual4)
        assertTrue(actual4.toByteArray(Charsets.UTF_8).size <= 4 || 4 <= 0)
        assertTrue(input4.startsWith(actual4))
        // case 5: bytes=5, input length=1
        val input5 = "a"
        val actual5 = input5.truncateToUtf8Bytes(5)
        assertEquals("a", actual5)
        assertTrue(actual5.toByteArray(Charsets.UTF_8).size <= 5 || 5 <= 0)
        assertTrue(input5.startsWith(actual5))
        // case 6: bytes=6, input length=1
        val input6 = "a"
        val actual6 = input6.truncateToUtf8Bytes(6)
        assertEquals("a", actual6)
        assertTrue(actual6.toByteArray(Charsets.UTF_8).size <= 6 || 6 <= 0)
        assertTrue(input6.startsWith(actual6))
        // case 7: bytes=7, input length=1
        val input7 = "a"
        val actual7 = input7.truncateToUtf8Bytes(7)
        assertEquals("a", actual7)
        assertTrue(actual7.toByteArray(Charsets.UTF_8).size <= 7 || 7 <= 0)
        assertTrue(input7.startsWith(actual7))
        // case 8: bytes=8, input length=1
        val input8 = "a"
        val actual8 = input8.truncateToUtf8Bytes(8)
        assertEquals("a", actual8)
        assertTrue(actual8.toByteArray(Charsets.UTF_8).size <= 8 || 8 <= 0)
        assertTrue(input8.startsWith(actual8))
        // case 9: bytes=9, input length=1
        val input9 = "a"
        val actual9 = input9.truncateToUtf8Bytes(9)
        assertEquals("a", actual9)
        assertTrue(actual9.toByteArray(Charsets.UTF_8).size <= 9 || 9 <= 0)
        assertTrue(input9.startsWith(actual9))
        // case 10: bytes=10, input length=1
        val input10 = "a"
        val actual10 = input10.truncateToUtf8Bytes(10)
        assertEquals("a", actual10)
        assertTrue(actual10.toByteArray(Charsets.UTF_8).size <= 10 || 10 <= 0)
        assertTrue(input10.startsWith(actual10))
        // case 11: bytes=12, input length=1
        val input11 = "a"
        val actual11 = input11.truncateToUtf8Bytes(12)
        assertEquals("a", actual11)
        assertTrue(actual11.toByteArray(Charsets.UTF_8).size <= 12 || 12 <= 0)
        assertTrue(input11.startsWith(actual11))
        // case 12: bytes=15, input length=1
        val input12 = "a"
        val actual12 = input12.truncateToUtf8Bytes(15)
        assertEquals("a", actual12)
        assertTrue(actual12.toByteArray(Charsets.UTF_8).size <= 15 || 15 <= 0)
        assertTrue(input12.startsWith(actual12))
        // case 13: bytes=0, input length=2
        val input13 = "ab"
        val actual13 = input13.truncateToUtf8Bytes(0)
        assertEquals("", actual13)
        assertTrue(actual13.toByteArray(Charsets.UTF_8).size <= 0 || 0 <= 0)
        assertTrue(input13.startsWith(actual13))
        // case 14: bytes=1, input length=2
        val input14 = "ab"
        val actual14 = input14.truncateToUtf8Bytes(1)
        assertEquals("a", actual14)
        assertTrue(actual14.toByteArray(Charsets.UTF_8).size <= 1 || 1 <= 0)
        assertTrue(input14.startsWith(actual14))
        // case 15: bytes=2, input length=2
        val input15 = "ab"
        val actual15 = input15.truncateToUtf8Bytes(2)
        assertEquals("ab", actual15)
        assertTrue(actual15.toByteArray(Charsets.UTF_8).size <= 2 || 2 <= 0)
        assertTrue(input15.startsWith(actual15))
        // case 16: bytes=3, input length=2
        val input16 = "ab"
        val actual16 = input16.truncateToUtf8Bytes(3)
        assertEquals("ab", actual16)
        assertTrue(actual16.toByteArray(Charsets.UTF_8).size <= 3 || 3 <= 0)
        assertTrue(input16.startsWith(actual16))
        // case 17: bytes=4, input length=2
        val input17 = "ab"
        val actual17 = input17.truncateToUtf8Bytes(4)
        assertEquals("ab", actual17)
        assertTrue(actual17.toByteArray(Charsets.UTF_8).size <= 4 || 4 <= 0)
        assertTrue(input17.startsWith(actual17))
        // case 18: bytes=5, input length=2
        val input18 = "ab"
        val actual18 = input18.truncateToUtf8Bytes(5)
        assertEquals("ab", actual18)
        assertTrue(actual18.toByteArray(Charsets.UTF_8).size <= 5 || 5 <= 0)
        assertTrue(input18.startsWith(actual18))
        // case 19: bytes=6, input length=2
        val input19 = "ab"
        val actual19 = input19.truncateToUtf8Bytes(6)
        assertEquals("ab", actual19)
        assertTrue(actual19.toByteArray(Charsets.UTF_8).size <= 6 || 6 <= 0)
        assertTrue(input19.startsWith(actual19))
        // case 20: bytes=7, input length=2
        val input20 = "ab"
        val actual20 = input20.truncateToUtf8Bytes(7)
        assertEquals("ab", actual20)
        assertTrue(actual20.toByteArray(Charsets.UTF_8).size <= 7 || 7 <= 0)
        assertTrue(input20.startsWith(actual20))
        // case 21: bytes=8, input length=2
        val input21 = "ab"
        val actual21 = input21.truncateToUtf8Bytes(8)
        assertEquals("ab", actual21)
        assertTrue(actual21.toByteArray(Charsets.UTF_8).size <= 8 || 8 <= 0)
        assertTrue(input21.startsWith(actual21))
        // case 22: bytes=9, input length=2
        val input22 = "ab"
        val actual22 = input22.truncateToUtf8Bytes(9)
        assertEquals("ab", actual22)
        assertTrue(actual22.toByteArray(Charsets.UTF_8).size <= 9 || 9 <= 0)
        assertTrue(input22.startsWith(actual22))
        // case 23: bytes=10, input length=2
        val input23 = "ab"
        val actual23 = input23.truncateToUtf8Bytes(10)
        assertEquals("ab", actual23)
        assertTrue(actual23.toByteArray(Charsets.UTF_8).size <= 10 || 10 <= 0)
        assertTrue(input23.startsWith(actual23))
        // case 24: bytes=12, input length=2
        val input24 = "ab"
        val actual24 = input24.truncateToUtf8Bytes(12)
        assertEquals("ab", actual24)
        assertTrue(actual24.toByteArray(Charsets.UTF_8).size <= 12 || 12 <= 0)
        assertTrue(input24.startsWith(actual24))
        // case 25: bytes=15, input length=2
        val input25 = "ab"
        val actual25 = input25.truncateToUtf8Bytes(15)
        assertEquals("ab", actual25)
        assertTrue(actual25.toByteArray(Charsets.UTF_8).size <= 15 || 15 <= 0)
        assertTrue(input25.startsWith(actual25))
        // case 26: bytes=0, input length=3
        val input26 = "abc"
        val actual26 = input26.truncateToUtf8Bytes(0)
        assertEquals("", actual26)
        assertTrue(actual26.toByteArray(Charsets.UTF_8).size <= 0 || 0 <= 0)
        assertTrue(input26.startsWith(actual26))
        // case 27: bytes=1, input length=3
        val input27 = "abc"
        val actual27 = input27.truncateToUtf8Bytes(1)
        assertEquals("a", actual27)
        assertTrue(actual27.toByteArray(Charsets.UTF_8).size <= 1 || 1 <= 0)
        assertTrue(input27.startsWith(actual27))
        // case 28: bytes=2, input length=3
        val input28 = "abc"
        val actual28 = input28.truncateToUtf8Bytes(2)
        assertEquals("ab", actual28)
        assertTrue(actual28.toByteArray(Charsets.UTF_8).size <= 2 || 2 <= 0)
        assertTrue(input28.startsWith(actual28))
        // case 29: bytes=3, input length=3
        val input29 = "abc"
        val actual29 = input29.truncateToUtf8Bytes(3)
        assertEquals("abc", actual29)
        assertTrue(actual29.toByteArray(Charsets.UTF_8).size <= 3 || 3 <= 0)
        assertTrue(input29.startsWith(actual29))
        // case 30: bytes=4, input length=3
        val input30 = "abc"
        val actual30 = input30.truncateToUtf8Bytes(4)
        assertEquals("abc", actual30)
        assertTrue(actual30.toByteArray(Charsets.UTF_8).size <= 4 || 4 <= 0)
        assertTrue(input30.startsWith(actual30))
        // case 31: bytes=5, input length=3
        val input31 = "abc"
        val actual31 = input31.truncateToUtf8Bytes(5)
        assertEquals("abc", actual31)
        assertTrue(actual31.toByteArray(Charsets.UTF_8).size <= 5 || 5 <= 0)
        assertTrue(input31.startsWith(actual31))
        // case 32: bytes=6, input length=3
        val input32 = "abc"
        val actual32 = input32.truncateToUtf8Bytes(6)
        assertEquals("abc", actual32)
        assertTrue(actual32.toByteArray(Charsets.UTF_8).size <= 6 || 6 <= 0)
        assertTrue(input32.startsWith(actual32))
        // case 33: bytes=7, input length=3
        val input33 = "abc"
        val actual33 = input33.truncateToUtf8Bytes(7)
        assertEquals("abc", actual33)
        assertTrue(actual33.toByteArray(Charsets.UTF_8).size <= 7 || 7 <= 0)
        assertTrue(input33.startsWith(actual33))
        // case 34: bytes=8, input length=3
        val input34 = "abc"
        val actual34 = input34.truncateToUtf8Bytes(8)
        assertEquals("abc", actual34)
        assertTrue(actual34.toByteArray(Charsets.UTF_8).size <= 8 || 8 <= 0)
        assertTrue(input34.startsWith(actual34))
        // case 35: bytes=9, input length=3
        val input35 = "abc"
        val actual35 = input35.truncateToUtf8Bytes(9)
        assertEquals("abc", actual35)
        assertTrue(actual35.toByteArray(Charsets.UTF_8).size <= 9 || 9 <= 0)
        assertTrue(input35.startsWith(actual35))
        // case 36: bytes=10, input length=3
        val input36 = "abc"
        val actual36 = input36.truncateToUtf8Bytes(10)
        assertEquals("abc", actual36)
        assertTrue(actual36.toByteArray(Charsets.UTF_8).size <= 10 || 10 <= 0)
        assertTrue(input36.startsWith(actual36))
        // case 37: bytes=12, input length=3
        val input37 = "abc"
        val actual37 = input37.truncateToUtf8Bytes(12)
        assertEquals("abc", actual37)
        assertTrue(actual37.toByteArray(Charsets.UTF_8).size <= 12 || 12 <= 0)
        assertTrue(input37.startsWith(actual37))
        // case 38: bytes=15, input length=3
        val input38 = "abc"
        val actual38 = input38.truncateToUtf8Bytes(15)
        assertEquals("abc", actual38)
        assertTrue(actual38.toByteArray(Charsets.UTF_8).size <= 15 || 15 <= 0)
        assertTrue(input38.startsWith(actual38))
        // case 39: bytes=0, input length=2
        val input39 = "中文"
        val actual39 = input39.truncateToUtf8Bytes(0)
        assertEquals("", actual39)
        assertTrue(actual39.toByteArray(Charsets.UTF_8).size <= 0 || 0 <= 0)
        assertTrue(input39.startsWith(actual39))
        // case 40: bytes=1, input length=2
        val input40 = "中文"
        val actual40 = input40.truncateToUtf8Bytes(1)
        assertEquals("", actual40)
        assertTrue(actual40.toByteArray(Charsets.UTF_8).size <= 1 || 1 <= 0)
        assertTrue(input40.startsWith(actual40))
        // case 41: bytes=2, input length=2
        val input41 = "中文"
        val actual41 = input41.truncateToUtf8Bytes(2)
        assertEquals("", actual41)
        assertTrue(actual41.toByteArray(Charsets.UTF_8).size <= 2 || 2 <= 0)
        assertTrue(input41.startsWith(actual41))
        // case 42: bytes=3, input length=2
        val input42 = "中文"
        val actual42 = input42.truncateToUtf8Bytes(3)
        assertEquals("中", actual42)
        assertTrue(actual42.toByteArray(Charsets.UTF_8).size <= 3 || 3 <= 0)
        assertTrue(input42.startsWith(actual42))
        // case 43: bytes=4, input length=2
        val input43 = "中文"
        val actual43 = input43.truncateToUtf8Bytes(4)
        assertEquals("中", actual43)
        assertTrue(actual43.toByteArray(Charsets.UTF_8).size <= 4 || 4 <= 0)
        assertTrue(input43.startsWith(actual43))
        // case 44: bytes=5, input length=2
        val input44 = "中文"
        val actual44 = input44.truncateToUtf8Bytes(5)
        assertEquals("中", actual44)
        assertTrue(actual44.toByteArray(Charsets.UTF_8).size <= 5 || 5 <= 0)
        assertTrue(input44.startsWith(actual44))
        // case 45: bytes=6, input length=2
        val input45 = "中文"
        val actual45 = input45.truncateToUtf8Bytes(6)
        assertEquals("中文", actual45)
        assertTrue(actual45.toByteArray(Charsets.UTF_8).size <= 6 || 6 <= 0)
        assertTrue(input45.startsWith(actual45))
        // case 46: bytes=7, input length=2
        val input46 = "中文"
        val actual46 = input46.truncateToUtf8Bytes(7)
        assertEquals("中文", actual46)
        assertTrue(actual46.toByteArray(Charsets.UTF_8).size <= 7 || 7 <= 0)
        assertTrue(input46.startsWith(actual46))
        // case 47: bytes=8, input length=2
        val input47 = "中文"
        val actual47 = input47.truncateToUtf8Bytes(8)
        assertEquals("中文", actual47)
        assertTrue(actual47.toByteArray(Charsets.UTF_8).size <= 8 || 8 <= 0)
        assertTrue(input47.startsWith(actual47))
        // case 48: bytes=9, input length=2
        val input48 = "中文"
        val actual48 = input48.truncateToUtf8Bytes(9)
        assertEquals("中文", actual48)
        assertTrue(actual48.toByteArray(Charsets.UTF_8).size <= 9 || 9 <= 0)
        assertTrue(input48.startsWith(actual48))
        // case 49: bytes=10, input length=2
        val input49 = "中文"
        val actual49 = input49.truncateToUtf8Bytes(10)
        assertEquals("中文", actual49)
        assertTrue(actual49.toByteArray(Charsets.UTF_8).size <= 10 || 10 <= 0)
        assertTrue(input49.startsWith(actual49))
        // case 50: bytes=12, input length=2
        val input50 = "中文"
        val actual50 = input50.truncateToUtf8Bytes(12)
        assertEquals("中文", actual50)
        assertTrue(actual50.toByteArray(Charsets.UTF_8).size <= 12 || 12 <= 0)
        assertTrue(input50.startsWith(actual50))
        // case 51: bytes=15, input length=2
        val input51 = "中文"
        val actual51 = input51.truncateToUtf8Bytes(15)
        assertEquals("中文", actual51)
        assertTrue(actual51.toByteArray(Charsets.UTF_8).size <= 15 || 15 <= 0)
        assertTrue(input51.startsWith(actual51))
        // case 52: bytes=0, input length=3
        val input52 = "中a文"
        val actual52 = input52.truncateToUtf8Bytes(0)
        assertEquals("", actual52)
        assertTrue(actual52.toByteArray(Charsets.UTF_8).size <= 0 || 0 <= 0)
        assertTrue(input52.startsWith(actual52))
        // case 53: bytes=1, input length=3
        val input53 = "中a文"
        val actual53 = input53.truncateToUtf8Bytes(1)
        assertEquals("", actual53)
        assertTrue(actual53.toByteArray(Charsets.UTF_8).size <= 1 || 1 <= 0)
        assertTrue(input53.startsWith(actual53))
        // case 54: bytes=2, input length=3
        val input54 = "中a文"
        val actual54 = input54.truncateToUtf8Bytes(2)
        assertEquals("", actual54)
        assertTrue(actual54.toByteArray(Charsets.UTF_8).size <= 2 || 2 <= 0)
        assertTrue(input54.startsWith(actual54))
        // case 55: bytes=3, input length=3
        val input55 = "中a文"
        val actual55 = input55.truncateToUtf8Bytes(3)
        assertEquals("中", actual55)
        assertTrue(actual55.toByteArray(Charsets.UTF_8).size <= 3 || 3 <= 0)
        assertTrue(input55.startsWith(actual55))
        // case 56: bytes=4, input length=3
        val input56 = "中a文"
        val actual56 = input56.truncateToUtf8Bytes(4)
        assertEquals("中a", actual56)
        assertTrue(actual56.toByteArray(Charsets.UTF_8).size <= 4 || 4 <= 0)
        assertTrue(input56.startsWith(actual56))
        // case 57: bytes=5, input length=3
        val input57 = "中a文"
        val actual57 = input57.truncateToUtf8Bytes(5)
        assertEquals("中a", actual57)
        assertTrue(actual57.toByteArray(Charsets.UTF_8).size <= 5 || 5 <= 0)
        assertTrue(input57.startsWith(actual57))
        // case 58: bytes=6, input length=3
        val input58 = "中a文"
        val actual58 = input58.truncateToUtf8Bytes(6)
        assertEquals("中a", actual58)
        assertTrue(actual58.toByteArray(Charsets.UTF_8).size <= 6 || 6 <= 0)
        assertTrue(input58.startsWith(actual58))
        // case 59: bytes=7, input length=3
        val input59 = "中a文"
        val actual59 = input59.truncateToUtf8Bytes(7)
        assertEquals("中a文", actual59)
        assertTrue(actual59.toByteArray(Charsets.UTF_8).size <= 7 || 7 <= 0)
        assertTrue(input59.startsWith(actual59))
        // case 60: bytes=8, input length=3
        val input60 = "中a文"
        val actual60 = input60.truncateToUtf8Bytes(8)
        assertEquals("中a文", actual60)
        assertTrue(actual60.toByteArray(Charsets.UTF_8).size <= 8 || 8 <= 0)
        assertTrue(input60.startsWith(actual60))
        // case 61: bytes=9, input length=3
        val input61 = "中a文"
        val actual61 = input61.truncateToUtf8Bytes(9)
        assertEquals("中a文", actual61)
        assertTrue(actual61.toByteArray(Charsets.UTF_8).size <= 9 || 9 <= 0)
        assertTrue(input61.startsWith(actual61))
        // case 62: bytes=10, input length=3
        val input62 = "中a文"
        val actual62 = input62.truncateToUtf8Bytes(10)
        assertEquals("中a文", actual62)
        assertTrue(actual62.toByteArray(Charsets.UTF_8).size <= 10 || 10 <= 0)
        assertTrue(input62.startsWith(actual62))
        // case 63: bytes=12, input length=3
        val input63 = "中a文"
        val actual63 = input63.truncateToUtf8Bytes(12)
        assertEquals("中a文", actual63)
        assertTrue(actual63.toByteArray(Charsets.UTF_8).size <= 12 || 12 <= 0)
        assertTrue(input63.startsWith(actual63))
        // case 64: bytes=15, input length=3
        val input64 = "中a文"
        val actual64 = input64.truncateToUtf8Bytes(15)
        assertEquals("中a文", actual64)
        assertTrue(actual64.toByteArray(Charsets.UTF_8).size <= 15 || 15 <= 0)
        assertTrue(input64.startsWith(actual64))
        // case 65: bytes=0, input length=1
        val input65 = "é"
        val actual65 = input65.truncateToUtf8Bytes(0)
        assertEquals("", actual65)
        assertTrue(actual65.toByteArray(Charsets.UTF_8).size <= 0 || 0 <= 0)
        assertTrue(input65.startsWith(actual65))
        // case 66: bytes=1, input length=1
        val input66 = "é"
        val actual66 = input66.truncateToUtf8Bytes(1)
        assertEquals("", actual66)
        assertTrue(actual66.toByteArray(Charsets.UTF_8).size <= 1 || 1 <= 0)
        assertTrue(input66.startsWith(actual66))
        // case 67: bytes=2, input length=1
        val input67 = "é"
        val actual67 = input67.truncateToUtf8Bytes(2)
        assertEquals("é", actual67)
        assertTrue(actual67.toByteArray(Charsets.UTF_8).size <= 2 || 2 <= 0)
        assertTrue(input67.startsWith(actual67))
        // case 68: bytes=3, input length=1
        val input68 = "é"
        val actual68 = input68.truncateToUtf8Bytes(3)
        assertEquals("é", actual68)
        assertTrue(actual68.toByteArray(Charsets.UTF_8).size <= 3 || 3 <= 0)
        assertTrue(input68.startsWith(actual68))
        // case 69: bytes=4, input length=1
        val input69 = "é"
        val actual69 = input69.truncateToUtf8Bytes(4)
        assertEquals("é", actual69)
        assertTrue(actual69.toByteArray(Charsets.UTF_8).size <= 4 || 4 <= 0)
        assertTrue(input69.startsWith(actual69))
        // case 70: bytes=5, input length=1
        val input70 = "é"
        val actual70 = input70.truncateToUtf8Bytes(5)
        assertEquals("é", actual70)
        assertTrue(actual70.toByteArray(Charsets.UTF_8).size <= 5 || 5 <= 0)
        assertTrue(input70.startsWith(actual70))
        // case 71: bytes=6, input length=1
        val input71 = "é"
        val actual71 = input71.truncateToUtf8Bytes(6)
        assertEquals("é", actual71)
        assertTrue(actual71.toByteArray(Charsets.UTF_8).size <= 6 || 6 <= 0)
        assertTrue(input71.startsWith(actual71))
        // case 72: bytes=7, input length=1
        val input72 = "é"
        val actual72 = input72.truncateToUtf8Bytes(7)
        assertEquals("é", actual72)
        assertTrue(actual72.toByteArray(Charsets.UTF_8).size <= 7 || 7 <= 0)
        assertTrue(input72.startsWith(actual72))
        // case 73: bytes=8, input length=1
        val input73 = "é"
        val actual73 = input73.truncateToUtf8Bytes(8)
        assertEquals("é", actual73)
        assertTrue(actual73.toByteArray(Charsets.UTF_8).size <= 8 || 8 <= 0)
        assertTrue(input73.startsWith(actual73))
        // case 74: bytes=9, input length=1
        val input74 = "é"
        val actual74 = input74.truncateToUtf8Bytes(9)
        assertEquals("é", actual74)
        assertTrue(actual74.toByteArray(Charsets.UTF_8).size <= 9 || 9 <= 0)
        assertTrue(input74.startsWith(actual74))
        // case 75: bytes=10, input length=1
        val input75 = "é"
        val actual75 = input75.truncateToUtf8Bytes(10)
        assertEquals("é", actual75)
        assertTrue(actual75.toByteArray(Charsets.UTF_8).size <= 10 || 10 <= 0)
        assertTrue(input75.startsWith(actual75))
        // case 76: bytes=12, input length=1
        val input76 = "é"
        val actual76 = input76.truncateToUtf8Bytes(12)
        assertEquals("é", actual76)
        assertTrue(actual76.toByteArray(Charsets.UTF_8).size <= 12 || 12 <= 0)
        assertTrue(input76.startsWith(actual76))
        // case 77: bytes=15, input length=1
        val input77 = "é"
        val actual77 = input77.truncateToUtf8Bytes(15)
        assertEquals("é", actual77)
        assertTrue(actual77.toByteArray(Charsets.UTF_8).size <= 15 || 15 <= 0)
        assertTrue(input77.startsWith(actual77))
        // case 78: bytes=0, input length=2
        val input78 = "éé"
        val actual78 = input78.truncateToUtf8Bytes(0)
        assertEquals("", actual78)
        assertTrue(actual78.toByteArray(Charsets.UTF_8).size <= 0 || 0 <= 0)
        assertTrue(input78.startsWith(actual78))
        // case 79: bytes=1, input length=2
        val input79 = "éé"
        val actual79 = input79.truncateToUtf8Bytes(1)
        assertEquals("", actual79)
        assertTrue(actual79.toByteArray(Charsets.UTF_8).size <= 1 || 1 <= 0)
        assertTrue(input79.startsWith(actual79))
        // case 80: bytes=2, input length=2
        val input80 = "éé"
        val actual80 = input80.truncateToUtf8Bytes(2)
        assertEquals("é", actual80)
        assertTrue(actual80.toByteArray(Charsets.UTF_8).size <= 2 || 2 <= 0)
        assertTrue(input80.startsWith(actual80))
        // case 81: bytes=3, input length=2
        val input81 = "éé"
        val actual81 = input81.truncateToUtf8Bytes(3)
        assertEquals("é", actual81)
        assertTrue(actual81.toByteArray(Charsets.UTF_8).size <= 3 || 3 <= 0)
        assertTrue(input81.startsWith(actual81))
        // case 82: bytes=4, input length=2
        val input82 = "éé"
        val actual82 = input82.truncateToUtf8Bytes(4)
        assertEquals("éé", actual82)
        assertTrue(actual82.toByteArray(Charsets.UTF_8).size <= 4 || 4 <= 0)
        assertTrue(input82.startsWith(actual82))
        // case 83: bytes=5, input length=2
        val input83 = "éé"
        val actual83 = input83.truncateToUtf8Bytes(5)
        assertEquals("éé", actual83)
        assertTrue(actual83.toByteArray(Charsets.UTF_8).size <= 5 || 5 <= 0)
        assertTrue(input83.startsWith(actual83))
        // case 84: bytes=6, input length=2
        val input84 = "éé"
        val actual84 = input84.truncateToUtf8Bytes(6)
        assertEquals("éé", actual84)
        assertTrue(actual84.toByteArray(Charsets.UTF_8).size <= 6 || 6 <= 0)
        assertTrue(input84.startsWith(actual84))
        // case 85: bytes=7, input length=2
        val input85 = "éé"
        val actual85 = input85.truncateToUtf8Bytes(7)
        assertEquals("éé", actual85)
        assertTrue(actual85.toByteArray(Charsets.UTF_8).size <= 7 || 7 <= 0)
        assertTrue(input85.startsWith(actual85))
        // case 86: bytes=8, input length=2
        val input86 = "éé"
        val actual86 = input86.truncateToUtf8Bytes(8)
        assertEquals("éé", actual86)
        assertTrue(actual86.toByteArray(Charsets.UTF_8).size <= 8 || 8 <= 0)
        assertTrue(input86.startsWith(actual86))
        // case 87: bytes=9, input length=2
        val input87 = "éé"
        val actual87 = input87.truncateToUtf8Bytes(9)
        assertEquals("éé", actual87)
        assertTrue(actual87.toByteArray(Charsets.UTF_8).size <= 9 || 9 <= 0)
        assertTrue(input87.startsWith(actual87))
        // case 88: bytes=10, input length=2
        val input88 = "éé"
        val actual88 = input88.truncateToUtf8Bytes(10)
        assertEquals("éé", actual88)
        assertTrue(actual88.toByteArray(Charsets.UTF_8).size <= 10 || 10 <= 0)
        assertTrue(input88.startsWith(actual88))
        // case 89: bytes=12, input length=2
        val input89 = "éé"
        val actual89 = input89.truncateToUtf8Bytes(12)
        assertEquals("éé", actual89)
        assertTrue(actual89.toByteArray(Charsets.UTF_8).size <= 12 || 12 <= 0)
        assertTrue(input89.startsWith(actual89))
        // case 90: bytes=15, input length=2
        val input90 = "éé"
        val actual90 = input90.truncateToUtf8Bytes(15)
        assertEquals("éé", actual90)
        assertTrue(actual90.toByteArray(Charsets.UTF_8).size <= 15 || 15 <= 0)
        assertTrue(input90.startsWith(actual90))
        // case 91: bytes=0, input length=2
        val input91 = "é中"
        val actual91 = input91.truncateToUtf8Bytes(0)
        assertEquals("", actual91)
        assertTrue(actual91.toByteArray(Charsets.UTF_8).size <= 0 || 0 <= 0)
        assertTrue(input91.startsWith(actual91))
        // case 92: bytes=1, input length=2
        val input92 = "é中"
        val actual92 = input92.truncateToUtf8Bytes(1)
        assertEquals("", actual92)
        assertTrue(actual92.toByteArray(Charsets.UTF_8).size <= 1 || 1 <= 0)
        assertTrue(input92.startsWith(actual92))
        // case 93: bytes=2, input length=2
        val input93 = "é中"
        val actual93 = input93.truncateToUtf8Bytes(2)
        assertEquals("é", actual93)
        assertTrue(actual93.toByteArray(Charsets.UTF_8).size <= 2 || 2 <= 0)
        assertTrue(input93.startsWith(actual93))
        // case 94: bytes=3, input length=2
        val input94 = "é中"
        val actual94 = input94.truncateToUtf8Bytes(3)
        assertEquals("é", actual94)
        assertTrue(actual94.toByteArray(Charsets.UTF_8).size <= 3 || 3 <= 0)
        assertTrue(input94.startsWith(actual94))
        // case 95: bytes=4, input length=2
        val input95 = "é中"
        val actual95 = input95.truncateToUtf8Bytes(4)
        assertEquals("é", actual95)
        assertTrue(actual95.toByteArray(Charsets.UTF_8).size <= 4 || 4 <= 0)
        assertTrue(input95.startsWith(actual95))
        // case 96: bytes=5, input length=2
        val input96 = "é中"
        val actual96 = input96.truncateToUtf8Bytes(5)
        assertEquals("é中", actual96)
        assertTrue(actual96.toByteArray(Charsets.UTF_8).size <= 5 || 5 <= 0)
        assertTrue(input96.startsWith(actual96))
        // case 97: bytes=6, input length=2
        val input97 = "é中"
        val actual97 = input97.truncateToUtf8Bytes(6)
        assertEquals("é中", actual97)
        assertTrue(actual97.toByteArray(Charsets.UTF_8).size <= 6 || 6 <= 0)
        assertTrue(input97.startsWith(actual97))
        // case 98: bytes=7, input length=2
        val input98 = "é中"
        val actual98 = input98.truncateToUtf8Bytes(7)
        assertEquals("é中", actual98)
        assertTrue(actual98.toByteArray(Charsets.UTF_8).size <= 7 || 7 <= 0)
        assertTrue(input98.startsWith(actual98))
        // case 99: bytes=8, input length=2
        val input99 = "é中"
        val actual99 = input99.truncateToUtf8Bytes(8)
        assertEquals("é中", actual99)
        assertTrue(actual99.toByteArray(Charsets.UTF_8).size <= 8 || 8 <= 0)
        assertTrue(input99.startsWith(actual99))
        // case 100: bytes=9, input length=2
        val input100 = "é中"
        val actual100 = input100.truncateToUtf8Bytes(9)
        assertEquals("é中", actual100)
        assertTrue(actual100.toByteArray(Charsets.UTF_8).size <= 9 || 9 <= 0)
        assertTrue(input100.startsWith(actual100))
        // case 101: bytes=10, input length=2
        val input101 = "é中"
        val actual101 = input101.truncateToUtf8Bytes(10)
        assertEquals("é中", actual101)
        assertTrue(actual101.toByteArray(Charsets.UTF_8).size <= 10 || 10 <= 0)
        assertTrue(input101.startsWith(actual101))
        // case 102: bytes=12, input length=2
        val input102 = "é中"
        val actual102 = input102.truncateToUtf8Bytes(12)
        assertEquals("é中", actual102)
        assertTrue(actual102.toByteArray(Charsets.UTF_8).size <= 12 || 12 <= 0)
        assertTrue(input102.startsWith(actual102))
        // case 103: bytes=15, input length=2
        val input103 = "é中"
        val actual103 = input103.truncateToUtf8Bytes(15)
        assertEquals("é中", actual103)
        assertTrue(actual103.toByteArray(Charsets.UTF_8).size <= 15 || 15 <= 0)
        assertTrue(input103.startsWith(actual103))
        // case 104: bytes=0, input length=1
        val input104 = "😀"
        val actual104 = input104.truncateToUtf8Bytes(0)
        assertEquals("", actual104)
        assertTrue(actual104.toByteArray(Charsets.UTF_8).size <= 0 || 0 <= 0)
        assertTrue(input104.startsWith(actual104))
        // case 105: bytes=1, input length=1
        val input105 = "😀"
        val actual105 = input105.truncateToUtf8Bytes(1)
        assertEquals("", actual105)
        assertTrue(actual105.toByteArray(Charsets.UTF_8).size <= 1 || 1 <= 0)
        assertTrue(input105.startsWith(actual105))
        // case 106: bytes=2, input length=1
        val input106 = "😀"
        val actual106 = input106.truncateToUtf8Bytes(2)
        assertEquals("", actual106)
        assertTrue(actual106.toByteArray(Charsets.UTF_8).size <= 2 || 2 <= 0)
        assertTrue(input106.startsWith(actual106))
        // case 107: bytes=3, input length=1
        val input107 = "😀"
        val actual107 = input107.truncateToUtf8Bytes(3)
        assertEquals("", actual107)
        assertTrue(actual107.toByteArray(Charsets.UTF_8).size <= 3 || 3 <= 0)
        assertTrue(input107.startsWith(actual107))
        // case 108: bytes=4, input length=1
        val input108 = "😀"
        val actual108 = input108.truncateToUtf8Bytes(4)
        assertEquals("", actual108)
        assertTrue(actual108.toByteArray(Charsets.UTF_8).size <= 4 || 4 <= 0)
        assertTrue(input108.startsWith(actual108))
        // case 109: bytes=5, input length=1
        val input109 = "😀"
        val actual109 = input109.truncateToUtf8Bytes(5)
        assertEquals("", actual109)
        assertTrue(actual109.toByteArray(Charsets.UTF_8).size <= 5 || 5 <= 0)
        assertTrue(input109.startsWith(actual109))
        // case 110: bytes=6, input length=1
        val input110 = "😀"
        val actual110 = input110.truncateToUtf8Bytes(6)
        assertEquals("😀", actual110)
        assertTrue(actual110.toByteArray(Charsets.UTF_8).size <= 6 || 6 <= 0)
        assertTrue(input110.startsWith(actual110))
        // case 111: bytes=7, input length=1
        val input111 = "😀"
        val actual111 = input111.truncateToUtf8Bytes(7)
        assertEquals("😀", actual111)
        assertTrue(actual111.toByteArray(Charsets.UTF_8).size <= 7 || 7 <= 0)
        assertTrue(input111.startsWith(actual111))
        // case 112: bytes=8, input length=1
        val input112 = "😀"
        val actual112 = input112.truncateToUtf8Bytes(8)
        assertEquals("😀", actual112)
        assertTrue(actual112.toByteArray(Charsets.UTF_8).size <= 8 || 8 <= 0)
        assertTrue(input112.startsWith(actual112))
        // case 113: bytes=9, input length=1
        val input113 = "😀"
        val actual113 = input113.truncateToUtf8Bytes(9)
        assertEquals("😀", actual113)
        assertTrue(actual113.toByteArray(Charsets.UTF_8).size <= 9 || 9 <= 0)
        assertTrue(input113.startsWith(actual113))
        // case 114: bytes=10, input length=1
        val input114 = "😀"
        val actual114 = input114.truncateToUtf8Bytes(10)
        assertEquals("😀", actual114)
        assertTrue(actual114.toByteArray(Charsets.UTF_8).size <= 10 || 10 <= 0)
        assertTrue(input114.startsWith(actual114))
        // case 115: bytes=12, input length=1
        val input115 = "😀"
        val actual115 = input115.truncateToUtf8Bytes(12)
        assertEquals("😀", actual115)
        assertTrue(actual115.toByteArray(Charsets.UTF_8).size <= 12 || 12 <= 0)
        assertTrue(input115.startsWith(actual115))
        // case 116: bytes=15, input length=1
        val input116 = "😀"
        val actual116 = input116.truncateToUtf8Bytes(15)
        assertEquals("😀", actual116)
        assertTrue(actual116.toByteArray(Charsets.UTF_8).size <= 15 || 15 <= 0)
        assertTrue(input116.startsWith(actual116))
        // case 117: bytes=0, input length=2
        val input117 = "😀a"
        val actual117 = input117.truncateToUtf8Bytes(0)
        assertEquals("", actual117)
        assertTrue(actual117.toByteArray(Charsets.UTF_8).size <= 0 || 0 <= 0)
        assertTrue(input117.startsWith(actual117))
        // case 118: bytes=1, input length=2
        val input118 = "😀a"
        val actual118 = input118.truncateToUtf8Bytes(1)
        assertEquals("", actual118)
        assertTrue(actual118.toByteArray(Charsets.UTF_8).size <= 1 || 1 <= 0)
        assertTrue(input118.startsWith(actual118))
        // case 119: bytes=2, input length=2
        val input119 = "😀a"
        val actual119 = input119.truncateToUtf8Bytes(2)
        assertEquals("", actual119)
        assertTrue(actual119.toByteArray(Charsets.UTF_8).size <= 2 || 2 <= 0)
        assertTrue(input119.startsWith(actual119))
        // case 120: bytes=3, input length=2
        val input120 = "😀a"
        val actual120 = input120.truncateToUtf8Bytes(3)
        assertEquals("", actual120)
        assertTrue(actual120.toByteArray(Charsets.UTF_8).size <= 3 || 3 <= 0)
        assertTrue(input120.startsWith(actual120))
        // case 121: bytes=4, input length=2
        val input121 = "😀a"
        val actual121 = input121.truncateToUtf8Bytes(4)
        assertEquals("", actual121)
        assertTrue(actual121.toByteArray(Charsets.UTF_8).size <= 4 || 4 <= 0)
        assertTrue(input121.startsWith(actual121))
        // case 122: bytes=5, input length=2
        val input122 = "😀a"
        val actual122 = input122.truncateToUtf8Bytes(5)
        assertEquals("", actual122)
        assertTrue(actual122.toByteArray(Charsets.UTF_8).size <= 5 || 5 <= 0)
        assertTrue(input122.startsWith(actual122))
        // case 123: bytes=6, input length=2
        val input123 = "😀a"
        val actual123 = input123.truncateToUtf8Bytes(6)
        assertEquals("😀", actual123)
        assertTrue(actual123.toByteArray(Charsets.UTF_8).size <= 6 || 6 <= 0)
        assertTrue(input123.startsWith(actual123))
        // case 124: bytes=7, input length=2
        val input124 = "😀a"
        val actual124 = input124.truncateToUtf8Bytes(7)
        assertEquals("😀a", actual124)
        assertTrue(actual124.toByteArray(Charsets.UTF_8).size <= 7 || 7 <= 0)
        assertTrue(input124.startsWith(actual124))
        // case 125: bytes=8, input length=2
        val input125 = "😀a"
        val actual125 = input125.truncateToUtf8Bytes(8)
        assertEquals("😀a", actual125)
        assertTrue(actual125.toByteArray(Charsets.UTF_8).size <= 8 || 8 <= 0)
        assertTrue(input125.startsWith(actual125))
        // case 126: bytes=9, input length=2
        val input126 = "😀a"
        val actual126 = input126.truncateToUtf8Bytes(9)
        assertEquals("😀a", actual126)
        assertTrue(actual126.toByteArray(Charsets.UTF_8).size <= 9 || 9 <= 0)
        assertTrue(input126.startsWith(actual126))
        // case 127: bytes=10, input length=2
        val input127 = "😀a"
        val actual127 = input127.truncateToUtf8Bytes(10)
        assertEquals("😀a", actual127)
        assertTrue(actual127.toByteArray(Charsets.UTF_8).size <= 10 || 10 <= 0)
        assertTrue(input127.startsWith(actual127))
        // case 128: bytes=12, input length=2
        val input128 = "😀a"
        val actual128 = input128.truncateToUtf8Bytes(12)
        assertEquals("😀a", actual128)
        assertTrue(actual128.toByteArray(Charsets.UTF_8).size <= 12 || 12 <= 0)
        assertTrue(input128.startsWith(actual128))
        // case 129: bytes=15, input length=2
        val input129 = "😀a"
        val actual129 = input129.truncateToUtf8Bytes(15)
        assertEquals("😀a", actual129)
        assertTrue(actual129.toByteArray(Charsets.UTF_8).size <= 15 || 15 <= 0)
        assertTrue(input129.startsWith(actual129))
        // case 130: bytes=0, input length=3
        val input130 = "a😀b"
        val actual130 = input130.truncateToUtf8Bytes(0)
        assertEquals("", actual130)
        assertTrue(actual130.toByteArray(Charsets.UTF_8).size <= 0 || 0 <= 0)
        assertTrue(input130.startsWith(actual130))
        // case 131: bytes=1, input length=3
        val input131 = "a😀b"
        val actual131 = input131.truncateToUtf8Bytes(1)
        assertEquals("a", actual131)
        assertTrue(actual131.toByteArray(Charsets.UTF_8).size <= 1 || 1 <= 0)
        assertTrue(input131.startsWith(actual131))
        // case 132: bytes=2, input length=3
        val input132 = "a😀b"
        val actual132 = input132.truncateToUtf8Bytes(2)
        assertEquals("a", actual132)
        assertTrue(actual132.toByteArray(Charsets.UTF_8).size <= 2 || 2 <= 0)
        assertTrue(input132.startsWith(actual132))
        // case 133: bytes=3, input length=3
        val input133 = "a😀b"
        val actual133 = input133.truncateToUtf8Bytes(3)
        assertEquals("a", actual133)
        assertTrue(actual133.toByteArray(Charsets.UTF_8).size <= 3 || 3 <= 0)
        assertTrue(input133.startsWith(actual133))
        // case 134: bytes=4, input length=3
        val input134 = "a😀b"
        val actual134 = input134.truncateToUtf8Bytes(4)
        assertEquals("a", actual134)
        assertTrue(actual134.toByteArray(Charsets.UTF_8).size <= 4 || 4 <= 0)
        assertTrue(input134.startsWith(actual134))
        // case 135: bytes=5, input length=3
        val input135 = "a😀b"
        val actual135 = input135.truncateToUtf8Bytes(5)
        assertEquals("a", actual135)
        assertTrue(actual135.toByteArray(Charsets.UTF_8).size <= 5 || 5 <= 0)
        assertTrue(input135.startsWith(actual135))
        // case 136: bytes=6, input length=3
        val input136 = "a😀b"
        val actual136 = input136.truncateToUtf8Bytes(6)
        assertEquals("a", actual136)
        assertTrue(actual136.toByteArray(Charsets.UTF_8).size <= 6 || 6 <= 0)
        assertTrue(input136.startsWith(actual136))
        // case 137: bytes=7, input length=3
        val input137 = "a😀b"
        val actual137 = input137.truncateToUtf8Bytes(7)
        assertEquals("a😀", actual137)
        assertTrue(actual137.toByteArray(Charsets.UTF_8).size <= 7 || 7 <= 0)
        assertTrue(input137.startsWith(actual137))
        // case 138: bytes=8, input length=3
        val input138 = "a😀b"
        val actual138 = input138.truncateToUtf8Bytes(8)
        assertEquals("a😀b", actual138)
        assertTrue(actual138.toByteArray(Charsets.UTF_8).size <= 8 || 8 <= 0)
        assertTrue(input138.startsWith(actual138))
        // case 139: bytes=9, input length=3
        val input139 = "a😀b"
        val actual139 = input139.truncateToUtf8Bytes(9)
        assertEquals("a😀b", actual139)
        assertTrue(actual139.toByteArray(Charsets.UTF_8).size <= 9 || 9 <= 0)
        assertTrue(input139.startsWith(actual139))
        // case 140: bytes=10, input length=3
        val input140 = "a😀b"
        val actual140 = input140.truncateToUtf8Bytes(10)
        assertEquals("a😀b", actual140)
        assertTrue(actual140.toByteArray(Charsets.UTF_8).size <= 10 || 10 <= 0)
        assertTrue(input140.startsWith(actual140))
        // case 141: bytes=12, input length=3
        val input141 = "a😀b"
        val actual141 = input141.truncateToUtf8Bytes(12)
        assertEquals("a😀b", actual141)
        assertTrue(actual141.toByteArray(Charsets.UTF_8).size <= 12 || 12 <= 0)
        assertTrue(input141.startsWith(actual141))
        // case 142: bytes=15, input length=3
        val input142 = "a😀b"
        val actual142 = input142.truncateToUtf8Bytes(15)
        assertEquals("a😀b", actual142)
        assertTrue(actual142.toByteArray(Charsets.UTF_8).size <= 15 || 15 <= 0)
        assertTrue(input142.startsWith(actual142))
        // case 143: bytes=0, input length=3
        val input143 = "中😀文"
        val actual143 = input143.truncateToUtf8Bytes(0)
        assertEquals("", actual143)
        assertTrue(actual143.toByteArray(Charsets.UTF_8).size <= 0 || 0 <= 0)
        assertTrue(input143.startsWith(actual143))
        // case 144: bytes=1, input length=3
        val input144 = "中😀文"
        val actual144 = input144.truncateToUtf8Bytes(1)
        assertEquals("", actual144)
        assertTrue(actual144.toByteArray(Charsets.UTF_8).size <= 1 || 1 <= 0)
        assertTrue(input144.startsWith(actual144))
        // case 145: bytes=2, input length=3
        val input145 = "中😀文"
        val actual145 = input145.truncateToUtf8Bytes(2)
        assertEquals("", actual145)
        assertTrue(actual145.toByteArray(Charsets.UTF_8).size <= 2 || 2 <= 0)
        assertTrue(input145.startsWith(actual145))
        // case 146: bytes=3, input length=3
        val input146 = "中😀文"
        val actual146 = input146.truncateToUtf8Bytes(3)
        assertEquals("中", actual146)
        assertTrue(actual146.toByteArray(Charsets.UTF_8).size <= 3 || 3 <= 0)
        assertTrue(input146.startsWith(actual146))
        // case 147: bytes=4, input length=3
        val input147 = "中😀文"
        val actual147 = input147.truncateToUtf8Bytes(4)
        assertEquals("中", actual147)
        assertTrue(actual147.toByteArray(Charsets.UTF_8).size <= 4 || 4 <= 0)
        assertTrue(input147.startsWith(actual147))
        // case 148: bytes=5, input length=3
        val input148 = "中😀文"
        val actual148 = input148.truncateToUtf8Bytes(5)
        assertEquals("中", actual148)
        assertTrue(actual148.toByteArray(Charsets.UTF_8).size <= 5 || 5 <= 0)
        assertTrue(input148.startsWith(actual148))
        // case 149: bytes=6, input length=3
        val input149 = "中😀文"
        val actual149 = input149.truncateToUtf8Bytes(6)
        assertEquals("中", actual149)
        assertTrue(actual149.toByteArray(Charsets.UTF_8).size <= 6 || 6 <= 0)
        assertTrue(input149.startsWith(actual149))
        // case 150: bytes=7, input length=3
        val input150 = "中😀文"
        val actual150 = input150.truncateToUtf8Bytes(7)
        assertEquals("中", actual150)
        assertTrue(actual150.toByteArray(Charsets.UTF_8).size <= 7 || 7 <= 0)
        assertTrue(input150.startsWith(actual150))
        // case 151: bytes=8, input length=3
        val input151 = "中😀文"
        val actual151 = input151.truncateToUtf8Bytes(8)
        assertEquals("中", actual151)
        assertTrue(actual151.toByteArray(Charsets.UTF_8).size <= 8 || 8 <= 0)
        assertTrue(input151.startsWith(actual151))
        // case 152: bytes=9, input length=3
        val input152 = "中😀文"
        val actual152 = input152.truncateToUtf8Bytes(9)
        assertEquals("中😀", actual152)
        assertTrue(actual152.toByteArray(Charsets.UTF_8).size <= 9 || 9 <= 0)
        assertTrue(input152.startsWith(actual152))
        // case 153: bytes=10, input length=3
        val input153 = "中😀文"
        val actual153 = input153.truncateToUtf8Bytes(10)
        assertEquals("中😀", actual153)
        assertTrue(actual153.toByteArray(Charsets.UTF_8).size <= 10 || 10 <= 0)
        assertTrue(input153.startsWith(actual153))
        // case 154: bytes=12, input length=3
        val input154 = "中😀文"
        val actual154 = input154.truncateToUtf8Bytes(12)
        assertEquals("中😀文", actual154)
        assertTrue(actual154.toByteArray(Charsets.UTF_8).size <= 12 || 12 <= 0)
        assertTrue(input154.startsWith(actual154))
        // case 155: bytes=15, input length=3
        val input155 = "中😀文"
        val actual155 = input155.truncateToUtf8Bytes(15)
        assertEquals("中😀文", actual155)
        assertTrue(actual155.toByteArray(Charsets.UTF_8).size <= 15 || 15 <= 0)
        assertTrue(input155.startsWith(actual155))
        // case 156: bytes=0, input length=2
        val input156 = "🙂🙃"
        val actual156 = input156.truncateToUtf8Bytes(0)
        assertEquals("", actual156)
        assertTrue(actual156.toByteArray(Charsets.UTF_8).size <= 0 || 0 <= 0)
        assertTrue(input156.startsWith(actual156))
        // case 157: bytes=1, input length=2
        val input157 = "🙂🙃"
        val actual157 = input157.truncateToUtf8Bytes(1)
        assertEquals("", actual157)
        assertTrue(actual157.toByteArray(Charsets.UTF_8).size <= 1 || 1 <= 0)
        assertTrue(input157.startsWith(actual157))
        // case 158: bytes=2, input length=2
        val input158 = "🙂🙃"
        val actual158 = input158.truncateToUtf8Bytes(2)
        assertEquals("", actual158)
        assertTrue(actual158.toByteArray(Charsets.UTF_8).size <= 2 || 2 <= 0)
        assertTrue(input158.startsWith(actual158))
        // case 159: bytes=3, input length=2
        val input159 = "🙂🙃"
        val actual159 = input159.truncateToUtf8Bytes(3)
        assertEquals("", actual159)
        assertTrue(actual159.toByteArray(Charsets.UTF_8).size <= 3 || 3 <= 0)
        assertTrue(input159.startsWith(actual159))
        // case 160: bytes=4, input length=2
        val input160 = "🙂🙃"
        val actual160 = input160.truncateToUtf8Bytes(4)
        assertEquals("", actual160)
        assertTrue(actual160.toByteArray(Charsets.UTF_8).size <= 4 || 4 <= 0)
        assertTrue(input160.startsWith(actual160))
        // case 161: bytes=5, input length=2
        val input161 = "🙂🙃"
        val actual161 = input161.truncateToUtf8Bytes(5)
        assertEquals("", actual161)
        assertTrue(actual161.toByteArray(Charsets.UTF_8).size <= 5 || 5 <= 0)
        assertTrue(input161.startsWith(actual161))
        // case 162: bytes=6, input length=2
        val input162 = "🙂🙃"
        val actual162 = input162.truncateToUtf8Bytes(6)
        assertEquals("🙂", actual162)
        assertTrue(actual162.toByteArray(Charsets.UTF_8).size <= 6 || 6 <= 0)
        assertTrue(input162.startsWith(actual162))
        // case 163: bytes=7, input length=2
        val input163 = "🙂🙃"
        val actual163 = input163.truncateToUtf8Bytes(7)
        assertEquals("🙂", actual163)
        assertTrue(actual163.toByteArray(Charsets.UTF_8).size <= 7 || 7 <= 0)
        assertTrue(input163.startsWith(actual163))
        // case 164: bytes=8, input length=2
        val input164 = "🙂🙃"
        val actual164 = input164.truncateToUtf8Bytes(8)
        assertEquals("🙂", actual164)
        assertTrue(actual164.toByteArray(Charsets.UTF_8).size <= 8 || 8 <= 0)
        assertTrue(input164.startsWith(actual164))
        // case 165: bytes=9, input length=2
        val input165 = "🙂🙃"
        val actual165 = input165.truncateToUtf8Bytes(9)
        assertEquals("🙂", actual165)
        assertTrue(actual165.toByteArray(Charsets.UTF_8).size <= 9 || 9 <= 0)
        assertTrue(input165.startsWith(actual165))
        // case 166: bytes=10, input length=2
        val input166 = "🙂🙃"
        val actual166 = input166.truncateToUtf8Bytes(10)
        assertEquals("🙂", actual166)
        assertTrue(actual166.toByteArray(Charsets.UTF_8).size <= 10 || 10 <= 0)
        assertTrue(input166.startsWith(actual166))
        // case 167: bytes=12, input length=2
        val input167 = "🙂🙃"
        val actual167 = input167.truncateToUtf8Bytes(12)
        assertEquals("🙂🙃", actual167)
        assertTrue(actual167.toByteArray(Charsets.UTF_8).size <= 12 || 12 <= 0)
        assertTrue(input167.startsWith(actual167))
        // case 168: bytes=15, input length=2
        val input168 = "🙂🙃"
        val actual168 = input168.truncateToUtf8Bytes(15)
        assertEquals("🙂🙃", actual168)
        assertTrue(actual168.toByteArray(Charsets.UTF_8).size <= 15 || 15 <= 0)
        assertTrue(input168.startsWith(actual168))
        // case 169: bytes=0, input length=5
        val input169 = "aé中😀z"
        val actual169 = input169.truncateToUtf8Bytes(0)
        assertEquals("", actual169)
        assertTrue(actual169.toByteArray(Charsets.UTF_8).size <= 0 || 0 <= 0)
        assertTrue(input169.startsWith(actual169))
        // case 170: bytes=1, input length=5
        val input170 = "aé中😀z"
        val actual170 = input170.truncateToUtf8Bytes(1)
        assertEquals("a", actual170)
        assertTrue(actual170.toByteArray(Charsets.UTF_8).size <= 1 || 1 <= 0)
        assertTrue(input170.startsWith(actual170))
        // case 171: bytes=2, input length=5
        val input171 = "aé中😀z"
        val actual171 = input171.truncateToUtf8Bytes(2)
        assertEquals("a", actual171)
        assertTrue(actual171.toByteArray(Charsets.UTF_8).size <= 2 || 2 <= 0)
        assertTrue(input171.startsWith(actual171))
        // case 172: bytes=3, input length=5
        val input172 = "aé中😀z"
        val actual172 = input172.truncateToUtf8Bytes(3)
        assertEquals("aé", actual172)
        assertTrue(actual172.toByteArray(Charsets.UTF_8).size <= 3 || 3 <= 0)
        assertTrue(input172.startsWith(actual172))
        // case 173: bytes=4, input length=5
        val input173 = "aé中😀z"
        val actual173 = input173.truncateToUtf8Bytes(4)
        assertEquals("aé", actual173)
        assertTrue(actual173.toByteArray(Charsets.UTF_8).size <= 4 || 4 <= 0)
        assertTrue(input173.startsWith(actual173))
        // case 174: bytes=5, input length=5
        val input174 = "aé中😀z"
        val actual174 = input174.truncateToUtf8Bytes(5)
        assertEquals("aé", actual174)
        assertTrue(actual174.toByteArray(Charsets.UTF_8).size <= 5 || 5 <= 0)
        assertTrue(input174.startsWith(actual174))
        // case 175: bytes=6, input length=5
        val input175 = "aé中😀z"
        val actual175 = input175.truncateToUtf8Bytes(6)
        assertEquals("aé中", actual175)
        assertTrue(actual175.toByteArray(Charsets.UTF_8).size <= 6 || 6 <= 0)
        assertTrue(input175.startsWith(actual175))
        // case 176: bytes=7, input length=5
        val input176 = "aé中😀z"
        val actual176 = input176.truncateToUtf8Bytes(7)
        assertEquals("aé中", actual176)
        assertTrue(actual176.toByteArray(Charsets.UTF_8).size <= 7 || 7 <= 0)
        assertTrue(input176.startsWith(actual176))
        // case 177: bytes=8, input length=5
        val input177 = "aé中😀z"
        val actual177 = input177.truncateToUtf8Bytes(8)
        assertEquals("aé中", actual177)
        assertTrue(actual177.toByteArray(Charsets.UTF_8).size <= 8 || 8 <= 0)
        assertTrue(input177.startsWith(actual177))
        // case 178: bytes=9, input length=5
        val input178 = "aé中😀z"
        val actual178 = input178.truncateToUtf8Bytes(9)
        assertEquals("aé中", actual178)
        assertTrue(actual178.toByteArray(Charsets.UTF_8).size <= 9 || 9 <= 0)
        assertTrue(input178.startsWith(actual178))
        // case 179: bytes=10, input length=5
        val input179 = "aé中😀z"
        val actual179 = input179.truncateToUtf8Bytes(10)
        assertEquals("aé中", actual179)
        assertTrue(actual179.toByteArray(Charsets.UTF_8).size <= 10 || 10 <= 0)
        assertTrue(input179.startsWith(actual179))
        // case 180: bytes=12, input length=5
        val input180 = "aé中😀z"
        val actual180 = input180.truncateToUtf8Bytes(12)
        assertEquals("aé中😀", actual180)
        assertTrue(actual180.toByteArray(Charsets.UTF_8).size <= 12 || 12 <= 0)
        assertTrue(input180.startsWith(actual180))
        // case 181: bytes=15, input length=5
        val input181 = "aé中😀z"
        val actual181 = input181.truncateToUtf8Bytes(15)
        assertEquals("aé中😀z", actual181)
        assertTrue(actual181.toByteArray(Charsets.UTF_8).size <= 15 || 15 <= 0)
        assertTrue(input181.startsWith(actual181))
        // case 182: bytes=0, input length=10
        val input182 = "0123456789"
        val actual182 = input182.truncateToUtf8Bytes(0)
        assertEquals("", actual182)
        assertTrue(actual182.toByteArray(Charsets.UTF_8).size <= 0 || 0 <= 0)
        assertTrue(input182.startsWith(actual182))
        // case 183: bytes=1, input length=10
        val input183 = "0123456789"
        val actual183 = input183.truncateToUtf8Bytes(1)
        assertEquals("0", actual183)
        assertTrue(actual183.toByteArray(Charsets.UTF_8).size <= 1 || 1 <= 0)
        assertTrue(input183.startsWith(actual183))
        // case 184: bytes=2, input length=10
        val input184 = "0123456789"
        val actual184 = input184.truncateToUtf8Bytes(2)
        assertEquals("01", actual184)
        assertTrue(actual184.toByteArray(Charsets.UTF_8).size <= 2 || 2 <= 0)
        assertTrue(input184.startsWith(actual184))
        // case 185: bytes=3, input length=10
        val input185 = "0123456789"
        val actual185 = input185.truncateToUtf8Bytes(3)
        assertEquals("012", actual185)
        assertTrue(actual185.toByteArray(Charsets.UTF_8).size <= 3 || 3 <= 0)
        assertTrue(input185.startsWith(actual185))
        // case 186: bytes=4, input length=10
        val input186 = "0123456789"
        val actual186 = input186.truncateToUtf8Bytes(4)
        assertEquals("0123", actual186)
        assertTrue(actual186.toByteArray(Charsets.UTF_8).size <= 4 || 4 <= 0)
        assertTrue(input186.startsWith(actual186))
        // case 187: bytes=5, input length=10
        val input187 = "0123456789"
        val actual187 = input187.truncateToUtf8Bytes(5)
        assertEquals("01234", actual187)
        assertTrue(actual187.toByteArray(Charsets.UTF_8).size <= 5 || 5 <= 0)
        assertTrue(input187.startsWith(actual187))
        // case 188: bytes=6, input length=10
        val input188 = "0123456789"
        val actual188 = input188.truncateToUtf8Bytes(6)
        assertEquals("012345", actual188)
        assertTrue(actual188.toByteArray(Charsets.UTF_8).size <= 6 || 6 <= 0)
        assertTrue(input188.startsWith(actual188))
        // case 189: bytes=7, input length=10
        val input189 = "0123456789"
        val actual189 = input189.truncateToUtf8Bytes(7)
        assertEquals("0123456", actual189)
        assertTrue(actual189.toByteArray(Charsets.UTF_8).size <= 7 || 7 <= 0)
        assertTrue(input189.startsWith(actual189))
        // case 190: bytes=8, input length=10
        val input190 = "0123456789"
        val actual190 = input190.truncateToUtf8Bytes(8)
        assertEquals("01234567", actual190)
        assertTrue(actual190.toByteArray(Charsets.UTF_8).size <= 8 || 8 <= 0)
        assertTrue(input190.startsWith(actual190))
        // case 191: bytes=9, input length=10
        val input191 = "0123456789"
        val actual191 = input191.truncateToUtf8Bytes(9)
        assertEquals("012345678", actual191)
        assertTrue(actual191.toByteArray(Charsets.UTF_8).size <= 9 || 9 <= 0)
        assertTrue(input191.startsWith(actual191))
        // case 192: bytes=10, input length=10
        val input192 = "0123456789"
        val actual192 = input192.truncateToUtf8Bytes(10)
        assertEquals("0123456789", actual192)
        assertTrue(actual192.toByteArray(Charsets.UTF_8).size <= 10 || 10 <= 0)
        assertTrue(input192.startsWith(actual192))
        // case 193: bytes=12, input length=10
        val input193 = "0123456789"
        val actual193 = input193.truncateToUtf8Bytes(12)
        assertEquals("0123456789", actual193)
        assertTrue(actual193.toByteArray(Charsets.UTF_8).size <= 12 || 12 <= 0)
        assertTrue(input193.startsWith(actual193))
        // case 194: bytes=15, input length=10
        val input194 = "0123456789"
        val actual194 = input194.truncateToUtf8Bytes(15)
        assertEquals("0123456789", actual194)
        assertTrue(actual194.toByteArray(Charsets.UTF_8).size <= 15 || 15 <= 0)
        assertTrue(input194.startsWith(actual194))
        // case 195: bytes=0, input length=4
        val input195 = "你好世界"
        val actual195 = input195.truncateToUtf8Bytes(0)
        assertEquals("", actual195)
        assertTrue(actual195.toByteArray(Charsets.UTF_8).size <= 0 || 0 <= 0)
        assertTrue(input195.startsWith(actual195))
        // case 196: bytes=1, input length=4
        val input196 = "你好世界"
        val actual196 = input196.truncateToUtf8Bytes(1)
        assertEquals("", actual196)
        assertTrue(actual196.toByteArray(Charsets.UTF_8).size <= 1 || 1 <= 0)
        assertTrue(input196.startsWith(actual196))
        // case 197: bytes=2, input length=4
        val input197 = "你好世界"
        val actual197 = input197.truncateToUtf8Bytes(2)
        assertEquals("", actual197)
        assertTrue(actual197.toByteArray(Charsets.UTF_8).size <= 2 || 2 <= 0)
        assertTrue(input197.startsWith(actual197))
        // case 198: bytes=3, input length=4
        val input198 = "你好世界"
        val actual198 = input198.truncateToUtf8Bytes(3)
        assertEquals("你", actual198)
        assertTrue(actual198.toByteArray(Charsets.UTF_8).size <= 3 || 3 <= 0)
        assertTrue(input198.startsWith(actual198))
        // case 199: bytes=4, input length=4
        val input199 = "你好世界"
        val actual199 = input199.truncateToUtf8Bytes(4)
        assertEquals("你", actual199)
        assertTrue(actual199.toByteArray(Charsets.UTF_8).size <= 4 || 4 <= 0)
        assertTrue(input199.startsWith(actual199))
        // case 200: bytes=5, input length=4
        val input200 = "你好世界"
        val actual200 = input200.truncateToUtf8Bytes(5)
        assertEquals("你", actual200)
        assertTrue(actual200.toByteArray(Charsets.UTF_8).size <= 5 || 5 <= 0)
        assertTrue(input200.startsWith(actual200))
        // case 201: bytes=6, input length=4
        val input201 = "你好世界"
        val actual201 = input201.truncateToUtf8Bytes(6)
        assertEquals("你好", actual201)
        assertTrue(actual201.toByteArray(Charsets.UTF_8).size <= 6 || 6 <= 0)
        assertTrue(input201.startsWith(actual201))
        // case 202: bytes=7, input length=4
        val input202 = "你好世界"
        val actual202 = input202.truncateToUtf8Bytes(7)
        assertEquals("你好", actual202)
        assertTrue(actual202.toByteArray(Charsets.UTF_8).size <= 7 || 7 <= 0)
        assertTrue(input202.startsWith(actual202))
        // case 203: bytes=8, input length=4
        val input203 = "你好世界"
        val actual203 = input203.truncateToUtf8Bytes(8)
        assertEquals("你好", actual203)
        assertTrue(actual203.toByteArray(Charsets.UTF_8).size <= 8 || 8 <= 0)
        assertTrue(input203.startsWith(actual203))
        // case 204: bytes=9, input length=4
        val input204 = "你好世界"
        val actual204 = input204.truncateToUtf8Bytes(9)
        assertEquals("你好世", actual204)
        assertTrue(actual204.toByteArray(Charsets.UTF_8).size <= 9 || 9 <= 0)
        assertTrue(input204.startsWith(actual204))
        // case 205: bytes=10, input length=4
        val input205 = "你好世界"
        val actual205 = input205.truncateToUtf8Bytes(10)
        assertEquals("你好世", actual205)
        assertTrue(actual205.toByteArray(Charsets.UTF_8).size <= 10 || 10 <= 0)
        assertTrue(input205.startsWith(actual205))
        // case 206: bytes=12, input length=4
        val input206 = "你好世界"
        val actual206 = input206.truncateToUtf8Bytes(12)
        assertEquals("你好世界", actual206)
        assertTrue(actual206.toByteArray(Charsets.UTF_8).size <= 12 || 12 <= 0)
        assertTrue(input206.startsWith(actual206))
        // case 207: bytes=15, input length=4
        val input207 = "你好世界"
        val actual207 = input207.truncateToUtf8Bytes(15)
        assertEquals("你好世界", actual207)
        assertTrue(actual207.toByteArray(Charsets.UTF_8).size <= 15 || 15 <= 0)
        assertTrue(input207.startsWith(actual207))
        // case 208: bytes=0, input length=10
        val input208 = "混合ABC中文é😀尾"
        val actual208 = input208.truncateToUtf8Bytes(0)
        assertEquals("", actual208)
        assertTrue(actual208.toByteArray(Charsets.UTF_8).size <= 0 || 0 <= 0)
        assertTrue(input208.startsWith(actual208))
        // case 209: bytes=1, input length=10
        val input209 = "混合ABC中文é😀尾"
        val actual209 = input209.truncateToUtf8Bytes(1)
        assertEquals("", actual209)
        assertTrue(actual209.toByteArray(Charsets.UTF_8).size <= 1 || 1 <= 0)
        assertTrue(input209.startsWith(actual209))
        // case 210: bytes=2, input length=10
        val input210 = "混合ABC中文é😀尾"
        val actual210 = input210.truncateToUtf8Bytes(2)
        assertEquals("", actual210)
        assertTrue(actual210.toByteArray(Charsets.UTF_8).size <= 2 || 2 <= 0)
        assertTrue(input210.startsWith(actual210))
        // case 211: bytes=3, input length=10
        val input211 = "混合ABC中文é😀尾"
        val actual211 = input211.truncateToUtf8Bytes(3)
        assertEquals("混", actual211)
        assertTrue(actual211.toByteArray(Charsets.UTF_8).size <= 3 || 3 <= 0)
        assertTrue(input211.startsWith(actual211))
        // case 212: bytes=4, input length=10
        val input212 = "混合ABC中文é😀尾"
        val actual212 = input212.truncateToUtf8Bytes(4)
        assertEquals("混", actual212)
        assertTrue(actual212.toByteArray(Charsets.UTF_8).size <= 4 || 4 <= 0)
        assertTrue(input212.startsWith(actual212))
        // case 213: bytes=5, input length=10
        val input213 = "混合ABC中文é😀尾"
        val actual213 = input213.truncateToUtf8Bytes(5)
        assertEquals("混", actual213)
        assertTrue(actual213.toByteArray(Charsets.UTF_8).size <= 5 || 5 <= 0)
        assertTrue(input213.startsWith(actual213))
        // case 214: bytes=6, input length=10
        val input214 = "混合ABC中文é😀尾"
        val actual214 = input214.truncateToUtf8Bytes(6)
        assertEquals("混合", actual214)
        assertTrue(actual214.toByteArray(Charsets.UTF_8).size <= 6 || 6 <= 0)
        assertTrue(input214.startsWith(actual214))
        // case 215: bytes=7, input length=10
        val input215 = "混合ABC中文é😀尾"
        val actual215 = input215.truncateToUtf8Bytes(7)
        assertEquals("混合A", actual215)
        assertTrue(actual215.toByteArray(Charsets.UTF_8).size <= 7 || 7 <= 0)
        assertTrue(input215.startsWith(actual215))
        // case 216: bytes=8, input length=10
        val input216 = "混合ABC中文é😀尾"
        val actual216 = input216.truncateToUtf8Bytes(8)
        assertEquals("混合AB", actual216)
        assertTrue(actual216.toByteArray(Charsets.UTF_8).size <= 8 || 8 <= 0)
        assertTrue(input216.startsWith(actual216))
        // case 217: bytes=9, input length=10
        val input217 = "混合ABC中文é😀尾"
        val actual217 = input217.truncateToUtf8Bytes(9)
        assertEquals("混合ABC", actual217)
        assertTrue(actual217.toByteArray(Charsets.UTF_8).size <= 9 || 9 <= 0)
        assertTrue(input217.startsWith(actual217))
        // case 218: bytes=10, input length=10
        val input218 = "混合ABC中文é😀尾"
        val actual218 = input218.truncateToUtf8Bytes(10)
        assertEquals("混合ABC", actual218)
        assertTrue(actual218.toByteArray(Charsets.UTF_8).size <= 10 || 10 <= 0)
        assertTrue(input218.startsWith(actual218))
        // case 219: bytes=12, input length=10
        val input219 = "混合ABC中文é😀尾"
        val actual219 = input219.truncateToUtf8Bytes(12)
        assertEquals("混合ABC中", actual219)
        assertTrue(actual219.toByteArray(Charsets.UTF_8).size <= 12 || 12 <= 0)
        assertTrue(input219.startsWith(actual219))
        // case 220: bytes=15, input length=10
        val input220 = "混合ABC中文é😀尾"
        val actual220 = input220.truncateToUtf8Bytes(15)
        assertEquals("混合ABC中文", actual220)
        assertTrue(actual220.toByteArray(Charsets.UTF_8).size <= 15 || 15 <= 0)
        assertTrue(input220.startsWith(actual220))
    }

    @Test
    fun semVerParseMatrix_preservesNumericFieldsAndPreRelease() {
        val v0 = SemVer.parse("1.2.3")
        assertNotNull(v0)
        assertEquals(1, v0!!.major)
        assertEquals(2, v0!!.minor)
        assertEquals(3, v0!!.patch)
        assertEquals(emptyList<String>(), v0!!.preRelease)
        val v1 = SemVer.parse("0.0.0")
        assertNotNull(v1)
        assertEquals(0, v1!!.major)
        assertEquals(0, v1!!.minor)
        assertEquals(0, v1!!.patch)
        assertEquals(emptyList<String>(), v1!!.preRelease)
        val v2 = SemVer.parse("10.20.30")
        assertNotNull(v2)
        assertEquals(10, v2!!.major)
        assertEquals(20, v2!!.minor)
        assertEquals(30, v2!!.patch)
        assertEquals(emptyList<String>(), v2!!.preRelease)
        val v3 = SemVer.parse("1.2.3-alpha")
        assertNotNull(v3)
        assertEquals(1, v3!!.major)
        assertEquals(2, v3!!.minor)
        assertEquals(3, v3!!.patch)
        assertEquals(listOf("alpha"), v3!!.preRelease)
        val v4 = SemVer.parse("1.2.3-alpha.1")
        assertNotNull(v4)
        assertEquals(1, v4!!.major)
        assertEquals(2, v4!!.minor)
        assertEquals(3, v4!!.patch)
        assertEquals(listOf("alpha", "1"), v4!!.preRelease)
        val v5 = SemVer.parse("1.2.3-beta.2.build")
        assertNotNull(v5)
        assertEquals(1, v5!!.major)
        assertEquals(2, v5!!.minor)
        assertEquals(3, v5!!.patch)
        assertEquals(listOf("beta", "2", "build"), v5!!.preRelease)
        val v6 = SemVer.parse("1.2.3+build.456")
        assertNotNull(v6)
        assertEquals(1, v6!!.major)
        assertEquals(2, v6!!.minor)
        assertEquals(3, v6!!.patch)
        assertEquals(emptyList<String>(), v6!!.preRelease)
        val v7 = SemVer.parse("1.2.3-rc.1+sha.abc")
        assertNotNull(v7)
        assertEquals(1, v7!!.major)
        assertEquals(2, v7!!.minor)
        assertEquals(3, v7!!.patch)
        assertEquals(listOf("rc", "1"), v7!!.preRelease)
        val v8 = SemVer.parse("999.888.777")
        assertNotNull(v8)
        assertEquals(999, v8!!.major)
        assertEquals(888, v8!!.minor)
        assertEquals(777, v8!!.patch)
        assertEquals(emptyList<String>(), v8!!.preRelease)
        val v9 = SemVer.parse("1.0.0-0")
        assertNotNull(v9)
        assertEquals(1, v9!!.major)
        assertEquals(0, v9!!.minor)
        assertEquals(0, v9!!.patch)
        assertEquals(listOf("0"), v9!!.preRelease)
        val v10 = SemVer.parse("2.3.4-x-y-z")
        assertNotNull(v10)
        assertEquals(2, v10!!.major)
        assertEquals(3, v10!!.minor)
        assertEquals(4, v10!!.patch)
        assertEquals(listOf("x-y-z"), v10!!.preRelease)
        val v11 = SemVer.parse("  1.2.3  ")
        assertNotNull(v11)
        assertEquals(1, v11!!.major)
        assertEquals(2, v11!!.minor)
        assertEquals(3, v11!!.patch)
        assertEquals(emptyList<String>(), v11!!.preRelease)
        assertNull(SemVer.parse(""))
        assertNull(SemVer.parse(" "))
        assertNull(SemVer.parse("1"))
        assertNull(SemVer.parse("1.2"))
        assertNull(SemVer.parse("1.2.3.4"))
        assertNull(SemVer.parse("v1.2.3"))
        assertNull(SemVer.parse("1.02.3"))
        assertNull(SemVer.parse("01.2.3"))
        assertNull(SemVer.parse("1.2.03"))
        assertNull(SemVer.parse("1.2.3-"))
        assertNull(SemVer.parse("1.2.3-01"))
        assertNull(SemVer.parse("1.2.3-alpha..1"))
        assertNull(SemVer.parse("1.2.3+a+b"))
        assertNull(SemVer.parse("1.2.3-?"))
        assertNull(SemVer.parse("a.b.c"))
        assertNull(SemVer.parse("1.2.3\n4"))
        assertNull(SemVer.parse("-1.0.0"))
        assertNull(SemVer.parse("1.2.-3"))
        assertNull(SemVer.parse("1.2.3-ä"))
        assertNull(SemVer.parse("abc"))
    }

    @Test
    fun semVerCompareMatrix_ordersByPrecedence() {
        val c0 = SemVer.parse("1.2.3")!!.compareTo(SemVer.parse("1.2.4")!!)
        assertEquals(-1, c0.coerceIn(-1, 1))
        assertEquals(true, c0 < 0)
        assertEquals(false, c0 > 0)
        assertEquals(false, c0 == 0)
        val c1 = SemVer.parse("1.2.4")!!.compareTo(SemVer.parse("1.2.3")!!)
        assertEquals(1, c1.coerceIn(-1, 1))
        assertEquals(false, c1 < 0)
        assertEquals(true, c1 > 0)
        assertEquals(false, c1 == 0)
        val c2 = SemVer.parse("1.9.0")!!.compareTo(SemVer.parse("1.10.0")!!)
        assertEquals(-1, c2.coerceIn(-1, 1))
        assertEquals(true, c2 < 0)
        assertEquals(false, c2 > 0)
        assertEquals(false, c2 == 0)
        val c3 = SemVer.parse("2.0.0")!!.compareTo(SemVer.parse("1.99.99")!!)
        assertEquals(1, c3.coerceIn(-1, 1))
        assertEquals(false, c3 < 0)
        assertEquals(true, c3 > 0)
        assertEquals(false, c3 == 0)
        val c4 = SemVer.parse("1.0.0-alpha")!!.compareTo(SemVer.parse("1.0.0")!!)
        assertEquals(-1, c4.coerceIn(-1, 1))
        assertEquals(true, c4 < 0)
        assertEquals(false, c4 > 0)
        assertEquals(false, c4 == 0)
        val c5 = SemVer.parse("1.0.0")!!.compareTo(SemVer.parse("1.0.0-alpha")!!)
        assertEquals(1, c5.coerceIn(-1, 1))
        assertEquals(false, c5 < 0)
        assertEquals(true, c5 > 0)
        assertEquals(false, c5 == 0)
        val c6 = SemVer.parse("1.0.0-alpha.2")!!.compareTo(SemVer.parse("1.0.0-alpha.10")!!)
        assertEquals(-1, c6.coerceIn(-1, 1))
        assertEquals(true, c6 < 0)
        assertEquals(false, c6 > 0)
        assertEquals(false, c6 == 0)
        val c7 = SemVer.parse("1.0.0-alpha.10")!!.compareTo(SemVer.parse("1.0.0-alpha.2")!!)
        assertEquals(1, c7.coerceIn(-1, 1))
        assertEquals(false, c7 < 0)
        assertEquals(true, c7 > 0)
        assertEquals(false, c7 == 0)
        val c8 = SemVer.parse("1.0.0-alpha")!!.compareTo(SemVer.parse("1.0.0-beta")!!)
        assertEquals(-1, c8.coerceIn(-1, 1))
        assertEquals(true, c8 < 0)
        assertEquals(false, c8 > 0)
        assertEquals(false, c8 == 0)
        val c9 = SemVer.parse("1.0.0-alpha.1")!!.compareTo(SemVer.parse("1.0.0-alpha")!!)
        assertEquals(1, c9.coerceIn(-1, 1))
        assertEquals(false, c9 < 0)
        assertEquals(true, c9 > 0)
        assertEquals(false, c9 == 0)
        val c10 = SemVer.parse("1.0.0-1")!!.compareTo(SemVer.parse("1.0.0-alpha")!!)
        assertEquals(-1, c10.coerceIn(-1, 1))
        assertEquals(true, c10 < 0)
        assertEquals(false, c10 > 0)
        assertEquals(false, c10 == 0)
        val c11 = SemVer.parse("1.0.0-alpha")!!.compareTo(SemVer.parse("1.0.0-1")!!)
        assertEquals(1, c11.coerceIn(-1, 1))
        assertEquals(false, c11 < 0)
        assertEquals(true, c11 > 0)
        assertEquals(false, c11 == 0)
        val c12 = SemVer.parse("1.0.0-a.b")!!.compareTo(SemVer.parse("1.0.0-a.c")!!)
        assertEquals(-1, c12.coerceIn(-1, 1))
        assertEquals(true, c12 < 0)
        assertEquals(false, c12 > 0)
        assertEquals(false, c12 == 0)
        val c13 = SemVer.parse("1.0.0+1")!!.compareTo(SemVer.parse("1.0.0+2")!!)
        assertEquals(0, c13.coerceIn(-1, 1))
        assertEquals(false, c13 < 0)
        assertEquals(false, c13 > 0)
        assertEquals(true, c13 == 0)
        val c14 = SemVer.parse("3.4.5")!!.compareTo(SemVer.parse("3.4.5")!!)
        assertEquals(0, c14.coerceIn(-1, 1))
        assertEquals(false, c14 < 0)
        assertEquals(false, c14 > 0)
        assertEquals(true, c14 == 0)
    }

    @Test
    fun semVerRangeMatrix_matchesCaretTildeAndBounds() {
        val r0 = SemVerRange.parse("^1.2.3")
        assertNotNull(r0)
        assertEquals(true, r0!!.matches(SemVer.parse("1.2.3")!!))
        assertEquals(true, r0!!.matches(SemVer.parse("1.9.9")!!))
        assertEquals(false, r0!!.matches(SemVer.parse("1.2.2")!!))
        assertEquals(false, r0!!.matches(SemVer.parse("2.0.0")!!))
        val r1 = SemVerRange.parse("^0.2.3")
        assertNotNull(r1)
        assertEquals(true, r1!!.matches(SemVer.parse("0.2.3")!!))
        assertEquals(true, r1!!.matches(SemVer.parse("0.2.9")!!))
        assertEquals(false, r1!!.matches(SemVer.parse("0.3.0")!!))
        assertEquals(false, r1!!.matches(SemVer.parse("0.2.2")!!))
        val r2 = SemVerRange.parse("^0.0.3")
        assertNotNull(r2)
        assertEquals(true, r2!!.matches(SemVer.parse("0.0.3")!!))
        assertEquals(false, r2!!.matches(SemVer.parse("0.0.4")!!))
        val r3 = SemVerRange.parse("~1.2.3")
        assertNotNull(r3)
        assertEquals(true, r3!!.matches(SemVer.parse("1.2.3")!!))
        assertEquals(true, r3!!.matches(SemVer.parse("1.2.9")!!))
        assertEquals(false, r3!!.matches(SemVer.parse("1.3.0")!!))
        assertEquals(false, r3!!.matches(SemVer.parse("1.2.2")!!))
        val r4 = SemVerRange.parse(">=1.0.0 <2.0.0")
        assertNotNull(r4)
        assertEquals(true, r4!!.matches(SemVer.parse("1.0.0")!!))
        assertEquals(true, r4!!.matches(SemVer.parse("1.5.0")!!))
        assertEquals(false, r4!!.matches(SemVer.parse("2.0.0")!!))
        assertEquals(false, r4!!.matches(SemVer.parse("0.9.9")!!))
        val r5 = SemVerRange.parse(">1.0.0 <=2.0.0")
        assertNotNull(r5)
        assertEquals(false, r5!!.matches(SemVer.parse("1.0.0")!!))
        assertEquals(true, r5!!.matches(SemVer.parse("1.0.1")!!))
        assertEquals(true, r5!!.matches(SemVer.parse("2.0.0")!!))
        assertEquals(false, r5!!.matches(SemVer.parse("2.0.1")!!))
        val r6 = SemVerRange.parse("=1.2.3")
        assertNotNull(r6)
        assertEquals(true, r6!!.matches(SemVer.parse("1.2.3")!!))
        assertEquals(false, r6!!.matches(SemVer.parse("1.2.4")!!))
        val r7 = SemVerRange.parse("1.2.3")
        assertNotNull(r7)
        assertEquals(true, r7!!.matches(SemVer.parse("1.2.3")!!))
        assertEquals(false, r7!!.matches(SemVer.parse("9.9.9")!!))
        val r8 = SemVerRange.parse("<2.0.0 >=1.2.3")
        assertNotNull(r8)
        assertEquals(true, r8!!.matches(SemVer.parse("1.2.3")!!))
        assertEquals(true, r8!!.matches(SemVer.parse("1.9.0")!!))
        assertEquals(false, r8!!.matches(SemVer.parse("2.0.0")!!))
        assertEquals(false, r8!!.matches(SemVer.parse("1.2.2")!!))
        assertNull(SemVerRange.parse(""))
        assertNull(SemVerRange.parse(" "))
        assertNull(SemVerRange.parse("1.x"))
        assertNull(SemVerRange.parse("*"))
        assertNull(SemVerRange.parse(">="))
        assertNull(SemVerRange.parse(">=wat"))
        assertNull(SemVerRange.parse("^1.2"))
        assertNull(SemVerRange.parse("~bad"))
        assertNull(SemVerRange.parse("||"))
        assertNull(SemVerRange.parse("1.2.3 wtf"))
        assertNull(SemVerRange.parse(">=1.0.0 <2.0.0 || 3.0.0"))
    }
}
