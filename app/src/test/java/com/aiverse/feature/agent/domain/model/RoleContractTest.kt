package com.aiverse.feature.agent.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RoleContractTest {
    @Test fun roleDefaultsAreSafeAndInert() {
        val r = Role("id", "name")
        assertEquals("", r.description)
        assertEquals("", r.identityPrompt)
        assertTrue(r.tags.isEmpty())
        assertEquals(AvatarKind.NONE, r.avatarKind)
        assertEquals("", r.avatarValue)
        assertTrue(r.enabled)
        assertFalse(r.isBuiltin)
        assertEquals(0, r.sortOrder)
        assertEquals(0L, r.createdAt)
        assertEquals(0L, r.updatedAt)
        assertNull(r.workspaceId)
    }

    @Test fun companionLimitsAreStable() {
        assertEquals("role_default_builtin", Role.DEFAULT_ROLE_ID)
        assertEquals(24, Role.NAME_MAX_BYTES)
        assertEquals(listOf("EMOJI", "IMAGE", "NONE"), AvatarKind.entries.map { it.name })
    }

    @Test fun copyPreservesUnchangedFieldsAndChangesSingleField() {
        val r = Role("id", "name", identityPrompt = "you are")
        val disabled = r.copy(enabled = false, workspaceId = "ws", avatarKind = AvatarKind.EMOJI, avatarValue = "🤖")
        assertFalse(disabled.enabled)
        assertEquals("ws", disabled.workspaceId)
        assertEquals(AvatarKind.EMOJI, disabled.avatarKind)
        assertEquals("🤖", disabled.avatarValue)
        assertEquals("you are", disabled.identityPrompt)
        assertEquals(r, disabled.copy(enabled = true, workspaceId = null, avatarKind = AvatarKind.NONE, avatarValue = ""))
    }

    @Test fun equalityIncludesTagsAndIdentity() {
        val base = Role("id", "n", tags = listOf("a"), identityPrompt = "p")
        assertEquals(base, base.copy())
        assertTrue(base != base.copy(tags = listOf("b")))
        assertTrue(base != base.copy(identityPrompt = "q"))
    }
}
