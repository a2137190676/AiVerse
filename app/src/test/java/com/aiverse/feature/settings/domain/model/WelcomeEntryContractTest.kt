package com.aiverse.feature.settings.domain.model

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WelcomeEntryContractTest {
    @Test fun defaultsMatchCustomPromptEntry() {
        val e = WelcomeEntry(id = "x", title = "Title")
        assertEquals("", e.subtitle)
        assertEquals(WelcomeIconKind.VECTOR, e.iconKind)
        assertEquals(VECTOR_ICON_DEFAULT, e.iconValue)
        assertEquals(WelcomeEntryAction.FILL_PROMPT, e.action)
        assertEquals("", e.promptText)
        assertTrue(e.enabled)
        assertFalse(e.isPreset)
    }

    @Test fun enumsCoverAllActionsAndIconKinds() {
        assertEquals(listOf("OPEN_TERMINAL", "OPEN_GIT", "FILL_PROMPT", "OPEN_BROWSER", "OPEN_HISTORY"), WelcomeEntryAction.entries.map { it.name })
        assertEquals(listOf("VECTOR", "EMOJI", "TEXT", "IMAGE"), WelcomeIconKind.entries.map { it.name })
        assertEquals("preset_terminal", PRESET_ID_TERMINAL)
        assertEquals("preset_git", PRESET_ID_GIT)
        assertEquals("preset_assist", PRESET_ID_ASSIST)
        assertEquals("preset_analyze", PRESET_ID_ANALYZE)
    }

    @Test fun serializationRoundTripPreservesAllFields() {
        val e = WelcomeEntry(
            id = "preset_terminal", title = "终端", subtitle = "打开终端", iconKind = WelcomeIconKind.TEXT,
            iconValue = "AI", action = WelcomeEntryAction.OPEN_TERMINAL, promptText = "p", enabled = false, isPreset = true
        )
        val json = Json.encodeToString(e)
        assertEquals(e, Json.decodeFromString<WelcomeEntry>(json))
        assertTrue(json.contains("OPEN_TERMINAL"))
        assertTrue(json.contains("TEXT"))
    }

    @Test fun vectorIconConstantsAreDistinct() {
        val names = setOf(VECTOR_ICON_TERMINAL, VECTOR_ICON_GIT_BRANCH, VECTOR_ICON_DEFAULT)
        assertEquals(3, names.size - (if (names.size == 2) 1 else 0))
        assertEquals("Terminal", VECTOR_ICON_TERMINAL)
        assertEquals("GitBranch", VECTOR_ICON_GIT_BRANCH)
    }

    @Test fun copyIsIndependent() {
        val e = WelcomeEntry("id", "t", promptText = "hello")
        val disabled = e.copy(enabled = false, promptText = "bye", action = WelcomeEntryAction.OPEN_BROWSER)
        assertFalse(disabled.enabled)
        assertEquals("bye", disabled.promptText)
        assertEquals(WelcomeEntryAction.OPEN_BROWSER, disabled.action)
        assertTrue(e != disabled)
    }
}
