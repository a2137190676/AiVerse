package com.aiverse.feature.workspace.data.local.entity

import com.aiverse.feature.workspace.domain.model.RemoteProtocol
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class RemoteEntitiesContractTest {
    @Test fun connectionEntityDefaultsAndIds() {
        val e = RemoteConnectionEntity(name = "n", protocol = RemoteProtocol.SFTP, host = "h", port = 22, username = "u", authData = "p")
        assertNotNull(e.id)
        assertEquals("password", e.authType)
        assertNull(e.passphrase)
        assertEquals(0L, e.createdAt)
        assertEquals(0, e.sortOrder)
        assertEquals(e, e.copy())
    }

    @Test fun connectionEntityPreservesKeyAuthAndPassphrase() {
        val e = RemoteConnectionEntity(
            id = "id", name = "n", protocol = RemoteProtocol.FTP, host = "h", port = 21,
            username = "u", authType = "key", authData = "/k", passphrase = "secret", createdAt = 5, sortOrder = 2
        )
        assertEquals("id", e.id)
        assertEquals(RemoteProtocol.FTP, e.protocol)
        assertEquals("key", e.authType)
        assertEquals("secret", e.passphrase)
        assertEquals(2, e.sortOrder)
    }

    @Test fun mountEntityDefaultsAndCopy() {
        val m = RemoteMountEntity(id = "m", connectionId = "c", remotePath = "/r", localMountPath = "/l")
        assertEquals("m", m.id)
        assertFalse(m.isActive)
        assertEquals(true, m.autoConnect)
        assertEquals(0L, m.createdAt)
        val active = m.copy(isActive = true, autoConnect = false)
        assertEquals(true, active.isActive)
        assertEquals(false, active.autoConnect)
        assertEquals(m, m.copy())
    }

    @Test fun bothEntitiesUseProvidedIdInsteadOfGeneratingNewOne() {
        val a = RemoteConnectionEntity(id = "fixed", name = "n", protocol = RemoteProtocol.SFTP, host = "h", port = 22, username = "u", authData = "p")
        val b = RemoteConnectionEntity(name = "n", protocol = RemoteProtocol.SFTP, host = "h", port = 22, username = "u", authData = "p")
        assertEquals("fixed", a.id)
        assertEquals(a, a.copy())
        assertNotNull(b.id)
    }
}
