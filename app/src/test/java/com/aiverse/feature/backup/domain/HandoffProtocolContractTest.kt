package com.aiverse.feature.backup.domain

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class HandoffProtocolContractTest {
    private fun write(password: String, payload: ByteArray = byteArrayOf(1, 2, 3)): ByteArray {
        val out = ByteArrayOutputStream()
        HandoffProtocol.writeKeyHeader(out, password.toCharArray())
        out.write(payload)
        return out.toByteArray()
    }

    @Test fun newKeyPasswordIsLowercaseHex64() {
        val k = String(HandoffProtocol.newKeyPassword())
        assertEquals(64, k.length)
        assertTrue(k.all { it in '0'..'9' || it in 'a'..'f' })
        assertTrue(String(HandoffProtocol.newKeyPassword()) != k)
    }

    @Test fun writeAndStripRoundTrip() {
        val file = write("a1b2c3", byteArrayOf(9, 8, 7))
        val payload = ByteArrayOutputStream()
        val password = HandoffProtocol.stripKeyHeader(ByteArrayInputStream(file), payload)
        assertEquals("a1b2c3", String(password))
        assertArrayEquals(byteArrayOf(9, 8, 7), payload.toByteArray())
    }

    @Test fun stripNormalizesUppercaseHexToLowercase() {
        val file = write("AABBCC")
        val out = ByteArrayOutputStream()
        assertEquals("aabbcc", String(HandoffProtocol.stripKeyHeader(ByteArrayInputStream(file), out)))
    }

    @Test fun stripAllowsEmptyPayload() {
        val out = ByteArrayOutputStream()
        assertEquals("00ff", String(HandoffProtocol.stripKeyHeader(ByteArrayInputStream(write("00ff", ByteArray(0))), out)))
        assertEquals(0, out.size())
    }

    @Test fun missingHeaderThrows() {
        val out = ByteArrayOutputStream()
        assertThrows(IllegalArgumentException::class.java) {
            HandoffProtocol.stripKeyHeader(ByteArrayInputStream(ByteArray(0)), out)
        }
        assertThrows(IllegalArgumentException::class.java) {
            HandoffProtocol.stripKeyHeader(ByteArrayInputStream("normal content\n".toByteArray()), out)
        }
    }

    @Test fun wrongMagicThrows() {
        val out = ByteArrayOutputStream()
        assertThrows(IllegalArgumentException::class.java) {
            HandoffProtocol.stripKeyHeader(ByteArrayInputStream("OTHER v1 00\n".toByteArray()), out)
        }
    }

    @Test fun oddHexOrInvalidHexThrows() {
        val out = ByteArrayOutputStream()
        assertThrows(IllegalArgumentException::class.java) {
            HandoffProtocol.stripKeyHeader(ByteArrayInputStream("AIVERSE-HANDOFF v1 abc\n".toByteArray()), out)
        }
        assertThrows(IllegalArgumentException::class.java) {
            HandoffProtocol.stripKeyHeader(ByteArrayInputStream("AIVERSE-HANDOFF v1 zz\n".toByteArray()), out)
        }
    }

    @Test fun oversizedHeaderLineThrows() {
        val out = ByteArrayOutputStream()
        val line = "AIVERSE-HANDOFF v1 " + "a".repeat(600) + "\n"
        assertThrows(IllegalArgumentException::class.java) {
            HandoffProtocol.stripKeyHeader(ByteArrayInputStream(line.toByteArray()), out)
        }
    }

    @Test fun constantsStayStable() {
        assertEquals("com.aiverse.beta", HandoffProtocol.BETA_PACKAGE)
        assertEquals("requestId", HandoffProtocol.EXTRA_REQUEST_ID)
        assertEquals("handoffUri", HandoffProtocol.EXTRA_HANDOFF_URI)
        assertEquals("handoffPort", HandoffProtocol.EXTRA_HANDOFF_PORT)
        assertEquals("handoffFile", HandoffProtocol.EXTRA_HANDOFF_FILE)
    }
}
