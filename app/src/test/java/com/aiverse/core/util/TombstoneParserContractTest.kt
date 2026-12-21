package com.aiverse.core.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.ByteArrayOutputStream

class TombstoneParserContractTest {
    private fun ByteArrayOutputStream.varint(v: Long) {
        var x = v
        while (true) {
            if (x and 0x7FL.inv() == 0L) { write(x.toInt()); return }
            write(((x and 0x7F) or 0x80).toInt())
            x = x ushr 7
        }
    }
    private fun bytes(vararg b: Int) = ByteArray(b.size) { b[it].toByte() }
    private fun varintBytes(v: Long) = ByteArrayOutputStream().also { it.varint(v) }.toByteArray()
    private fun fieldVarint(field: Int, v: Long) = varintBytes(((field shl 3) or 0).toLong()) + varintBytes(v)
    private fun fieldBytes(field: Int, data: ByteArray) = varintBytes(((field shl 3) or 2).toLong()) + varintBytes(data.size.toLong()) + data
    private fun fieldString(field: Int, s: String) = fieldBytes(field, s.toByteArray())
    private fun concat(vararg parts: ByteArray): ByteArray { val o = ByteArrayOutputStream(); parts.forEach { o.write(it) }; return o.toByteArray() }

    @Test fun emptyInputStillRendersDefaultsAndTruncatedInputReturnsNull() {
        val empty = TombstoneParser.parse(ByteArray(0))
        assertNotNull(empty)
        assertTrue(empty!!.contains("arch=ARM32"))
        assertNull(TombstoneParser.parse(bytes(0xFF, 0xFF, 0xFF)))
        assertNull(TombstoneParser.parse(bytes(0x08, 0x80)))
        assertNull(TombstoneParser.parse(bytes(0x12, 0x05, 0x61)))
    }

    @Test fun minimalArchOnlyTombstoneRendersHeader() {
        val out = TombstoneParser.parse(fieldVarint(1, 1))!!
        assertTrue(out.contains("arch=ARM64"))
        assertTrue(out.contains("pid=0 tid=0 uid=0"))
        assertTrue(out.contains("threads=0"))
        assertTrue(out.contains("未找到 tid=0"))
        assertTrue(TombstoneParser.parse(fieldVarint(1, 3))!!.contains("arch=X86_64"))
        assertTrue(TombstoneParser.parse(fieldVarint(1, 99))!!.contains("arch=UNKNOWN(99)"))
    }

    @Test fun pidTidFingerprintTimestampAndCmdlineAreRendered() {
        val payload = concat(
            fieldVarint(1, 3),
            fieldString(2, "google/device"),
            fieldString(4, "2026-12-21 10:00:00"),
            fieldVarint(5, 1234),
            fieldVarint(6, 1234),
            fieldVarint(7, 10000),
            fieldString(8, "u:r:untrusted_app:s0"),
            fieldString(9, "/system/bin/app"),
            fieldString(9, "--flag")
        )
        val out = TombstoneParser.parse(payload)!!
        assertTrue(out.contains("fingerprint=google/device"))
        assertTrue(out.contains("timestamp=2026-12-21 10:00:00"))
        assertTrue(out.contains("pid=1234 tid=1234 uid=10000"))
        assertTrue(out.contains("selinux=u:r:untrusted_app:s0"))
        assertTrue(out.contains("cmdline=/system/bin/app --flag"))
        assertFalse(out.contains("signal="))
    }

    @Test fun signalBlockRendersNameCodeAndFaultAddress() {
        val signal = concat(
            fieldVarint(1, 11),
            fieldString(2, "SIGSEGV"),
            fieldVarint(3, 1),
            fieldString(4, "SEGV_MAPERR"),
            fieldVarint(8, 1),
            fieldVarint(9, 0xdeadbeefL)
        )
        val out = TombstoneParser.parse(concat(fieldVarint(1, 1), fieldBytes(10, signal), fieldString(14, "abort reason")))!!
        assertTrue(out.contains("signal=11(SIGSEGV) code=1(SEGV_MAPERR) fault_addr=0xdeadbeef"))
        assertTrue(out.contains("abort_message=abort reason"))
    }

    @Test fun crashThreadRendersItsFramesAndOtherThreadsOnlyFirstFrame() {
        val frameA = concat(fieldVarint(1, 0x1000), fieldString(4, "foo"), fieldVarint(5, 0x20), fieldString(6, "/apex/libfoo.so"))
        val frameB = concat(fieldVarint(2, 0x2000), fieldString(4, "bar"), fieldString(8, "build-id"))
        val crash = concat(fieldVarint(1, 7), fieldString(2, "main"), fieldBytes(4, frameA), fieldBytes(4, frameB))
        val other = concat(fieldVarint(1, 8), fieldString(2, "worker"), fieldBytes(4, frameB), fieldBytes(4, frameA))
        fun entry(k: Long, v: ByteArray) = fieldBytes(16, concat(fieldVarint(1, k), fieldBytes(2, v)))
        val out = TombstoneParser.parse(concat(fieldVarint(1, 1), fieldVarint(6, 7), entry(7, crash), entry(8, other)))!!
        assertTrue(out.contains("threads=2"))
        assertTrue(out.contains("--- 崩溃线程 tid=7 name=\"main\" ---"))
        assertTrue(out.contains("#00 pc 0x1000 foo+0x20 (/apex/libfoo.so)"))
        assertTrue(out.contains("#01 pc 0x2000 bar [build-id]"))
        assertTrue(out.contains("--- 其他线程（仅首帧）---"))
        assertTrue(out.contains("tid=8 worker"))
        assertTrue(out.contains("@ bar [build-id]"))
    }

    @Test fun causesAreJoinedWithSeparator() {
        val out = TombstoneParser.parse(concat(
            fieldVarint(1, 1),
            fieldBytes(15, fieldString(1, "first")),
            fieldBytes(15, fieldString(1, "second"))
        ))!!
        assertTrue(out.contains("causes=first; second"))
    }

    @Test fun unknownFieldsAreSkippedByWireType() {
        val payload = concat(
            fieldVarint(1, 1),
            fieldVarint(50, 999),
            fieldBytes(51, bytes(1, 2)),
            concat(varintBytes((52L shl 3) or 1L), ByteArray(8)),
            concat(varintBytes((53L shl 3) or 5L), ByteArray(4)),
            fieldVarint(5, 42)
        )
        val out = TombstoneParser.parse(payload)!!
        assertTrue(out.contains("pid=42"))
    }

    @Test fun missingCrashThreadAndTooManyFramesAreReported() {
        val manyFrames = ByteArrayOutputStream()
        repeat(130) { manyFrames.write(fieldBytes(4, concat(fieldVarint(1, it.toLong() + 1L), fieldString(4, "fn$it")))) }
        val thread = concat(fieldString(1, "x"), fieldVarint(1, 9), fieldString(2, "t"), manyFrames.toByteArray())
        val entry = fieldBytes(16, concat(fieldVarint(1, 9), fieldBytes(2, thread)))
        val out = TombstoneParser.parse(concat(fieldVarint(1, 1), fieldVarint(6, 9), entry))!!
        assertTrue(out.contains("#127 pc 0x80 fn127"))
        assertFalse(out.contains("#128 pc"))
        assertTrue(out.contains("... 省略 2 帧"))
    }

    @Test fun x86UnknownFrameAndZeroPcFallbackToRelPc() {
        val frame = concat(fieldVarint(1, 0x10))
        val thread = concat(fieldVarint(1, 1), fieldBytes(4, frame))
        val entry = fieldBytes(16, concat(fieldVarint(1, 1), fieldBytes(2, thread)))
        val out = TombstoneParser.parse(concat(fieldVarint(1, 1), fieldVarint(6, 1), entry))!!
        assertTrue(out.contains("#00 pc 0x10 ??"))
    }
}
