package com.aiverse.feature.workspace.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkspaceModelsContractTest {
    @Test fun workspaceDefaultsMatchInternalWorkspace() {
        val w = Workspace("proj", "/w/proj")
        assertEquals(WorkspaceType.INTERNAL, w.type)
        assertTrue(w.available)
        assertNull(w.displayName)
        assertEquals("proj", w.id)
        assertEquals("", w.backendId)
        assertEquals("", w.instanceId)
        assertEquals("", w.group)
        assertTrue(w.canCreateChild)
        assertTrue(w.canDelete)
    }

    @Test fun displayLabelPrefersNonBlankAlias() {
        val w = Workspace("proj", "/w/proj")
        assertEquals("proj", w.displayLabel)
        assertEquals("Alias", w.copy(displayName = "Alias").displayLabel)
        assertEquals("proj", w.copy(displayName = "   ").displayLabel)
        assertEquals("proj", w.copy(displayName = "").displayLabel)
    }

    @Test fun workspaceTypesAndRemoteConnectionDefaults() {
        assertEquals(listOf("INTERNAL", "EXTERNAL_LOCAL", "REMOTE"), WorkspaceType.entries.map { it.name })
        val c = RemoteConnection("id", "name", RemoteProtocol.SFTP, "host", 22, "u")
        assertEquals("", c.password)
        assertEquals("password", c.authType)
        assertEquals("", c.authData)
        assertEquals(0, c.sortOrder)
        assertEquals(RemoteProtocol.FTP, c.copy(protocol = RemoteProtocol.FTP).protocol)
    }

    @Test fun remoteMountDefaultsAndState() {
        val m = RemoteMount("m", "c", "/remote", "/local")
        assertEquals(false, m.isActive)
        assertEquals(true, m.autoConnect)
        assertNull(m.connectionState)
        assertNull(m.connection)
        val active = m.copy(isActive = true, connectionState = SyncConnectionState.CONNECTED)
        assertTrue(active.isActive)
        assertEquals(SyncConnectionState.CONNECTED, active.connectionState)
        assertEquals(listOf("CONNECTED", "RECONNECTING", "DISCONNECTED"), SyncConnectionState.entries.map { it.name })
    }

    @Test fun remoteModelsDataEquality() {
        val w = Workspace("p", "/p", type = WorkspaceType.REMOTE, backendId = "ssh:1")
        assertEquals("ssh:1", w.instanceId)
        assertEquals(w, w.copy())
        assertFalse(w == w.copy(available = false))
    }
}
