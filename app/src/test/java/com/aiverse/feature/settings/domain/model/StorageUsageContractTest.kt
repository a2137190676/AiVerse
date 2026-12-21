package com.aiverse.feature.settings.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StorageUsageContractTest {
    @Test fun storageCategoriesKeepDisplayOrder() {
        assertEquals(
            listOf("Chat", "Container", "ContainerImages", "Workspaces", "AiConfig", "Checkpoints", "Logs", "Caches", "OtherData", "Apk"),
            StorageCategory.entries.map { it.name }
        )
    }

    @Test fun cleanupKindsAreStable() {
        assertEquals(listOf("Caches", "Logs", "ToolOutput", "VisionSessions"), CleanupKind.entries.map { it.name })
        assertEquals("toolOutput", StorageDetailKey.TOOL_OUTPUT)
        assertEquals("visionSessions", StorageDetailKey.VISION_SESSIONS)
    }

    @Test fun entryDefaultsToNoDetailsAndDetailDefaults() {
        val e = StorageEntry(StorageCategory.Chat, 10L)
        assertTrue(e.details.isEmpty())
        val d = StorageDetail("label", 5L)
        assertNull(d.note)
        assertNull(d.key)
        assertFalse(d.indent)
        val marked = StorageDetail("l", 5L, note = "n", key = StorageDetailKey.TOOL_OUTPUT, indent = true)
        assertEquals("n", marked.note)
        assertEquals(StorageDetailKey.TOOL_OUTPUT, marked.key)
        assertTrue(marked.indent)
    }

    @Test fun formatStorageSizeUsesBinaryUnits() {
        assertEquals("0 B", formatStorageSize(0))
        assertEquals("1023 B", formatStorageSize(1023))
        assertEquals("1.0 KB", formatStorageSize(1024))
        assertEquals("1.5 KB", formatStorageSize(1536))
        assertEquals("1.0 MB", formatStorageSize(1024L * 1024))
        assertEquals("1.5 MB", formatStorageSize(1024L * 1024 + 512 * 1024))
        assertEquals("1.00 GB", formatStorageSize(1024L * 1024 * 1024))
        assertEquals("2.50 GB", formatStorageSize(1024L * 1024 * 1024 * 5 / 2))
    }

    @Test fun deviceSpaceAndStorageDetailEquality() {
        val s = DeviceSpace(100L, 40L)
        assertEquals(s, s.copy())
        assertEquals(DeviceSpace(100L, 40L).hashCode(), s.hashCode())
        assertTrue(StorageDetail("a", 1) != StorageDetail("a", 2))
        assertEquals(CleanupKind.Caches, CleanupKind.valueOf("Caches"))
    }
}
