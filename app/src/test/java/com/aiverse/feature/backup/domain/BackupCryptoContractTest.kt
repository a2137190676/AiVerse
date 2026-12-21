package com.aiverse.feature.backup.domain

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupCryptoContractTest {
    private fun encrypt(data: ByteArray, password: String): ByteArray {
        val out = ByteArrayOutputStream()
        BackupCrypto.encryptStream(ByteArrayInputStream(data), out, password.toCharArray())
        return out.toByteArray()
    }
    private fun decrypt(data: ByteArray, password: String): ByteArray {
        val out = ByteArrayOutputStream()
        BackupCrypto.decryptStream(ByteArrayInputStream(data), out, password.toCharArray())
        return out.toByteArray()
    }

    @Test fun derivesStable32ByteAesKey() {
        val salt = ByteArray(BackupCrypto.SALT_LEN) { it.toByte() }
        val k1 = BackupCrypto.deriveKey("pass".toCharArray(), salt)
        val k2 = BackupCrypto.deriveKey("pass".toCharArray(), salt)
        assertEquals("AES", k1.algorithm)
        assertEquals(32, k1.encoded.size)
        assertArrayEquals(k1.encoded, k2.encoded)
    }

    @Test fun differentPasswordsOrSaltsDeriveDifferentKeys() {
        val salt = ByteArray(16) { it.toByte() }
        val salt2 = ByteArray(16) { (it + 1).toByte() }
        val k = BackupCrypto.deriveKey("pass".toCharArray(), salt).encoded
        assertFalse(k.contentEquals(BackupCrypto.deriveKey("other".toCharArray(), salt).encoded))
        assertFalse(k.contentEquals(BackupCrypto.deriveKey("pass".toCharArray(), salt2).encoded))
    }

    @Test fun emptyPayloadRoundTrips() {
        val cipher = encrypt(ByteArray(0), "pw")
        assertArrayEquals(ByteArray(0), decrypt(cipher, "pw"))
    }

    @Test fun smallPayloadRoundTrips() {
        val data = "hello backup".toByteArray()
        val cipher = encrypt(data, "secret")
        assertFalse(cipher.contentEquals(data))
        assertArrayEquals(data, decrypt(cipher, "secret"))
    }

    @Test fun eachEncryptionUsesFreshSaltAndNonce() {
        val data = "same".toByteArray()
        val c1 = encrypt(data, "pw")
        val c2 = encrypt(data, "pw")
        assertFalse(c1.contentEquals(c2))
        assertTrue(c1.size > data.size)
    }

    @Test fun wrongPasswordThrowsDecryptionException() {
        val cipher = encrypt("payload".toByteArray(), "right")
        assertThrows(BackupDecryptionException::class.java) { decrypt(cipher, "wrong") }
    }

    @Test fun truncatedCipherThrowsDecryptionException() {
        val cipher = encrypt(ByteArray(100) { it.toByte() }, "pw")
        assertThrows(BackupDecryptionException::class.java) { decrypt(cipher.copyOf(cipher.size - 1), "pw") }
        assertThrows(BackupDecryptionException::class.java) { decrypt(ByteArray(0), "pw") }
    }

    @Test fun tamperedCipherByteThrowsDecryptionException() {
        val cipher = encrypt(ByteArray(64) { it.toByte() }, "pw")
        cipher[cipher.size / 2] = (cipher[cipher.size / 2].toInt() xor 0x55).toByte()
        assertThrows(BackupDecryptionException::class.java) { decrypt(cipher, "pw") }
    }

    @Test fun multiChunkPayloadRoundTrips() {
        val data = ByteArray(600_000) { (it * 31).toByte() }
        val cipher = encrypt(data, "pw")
        assertTrue(cipher.size > data.size)
        assertArrayEquals(data, decrypt(cipher, "pw"))
    }
}
