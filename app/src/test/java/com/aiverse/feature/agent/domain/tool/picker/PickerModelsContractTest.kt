package com.aiverse.feature.agent.domain.tool.picker

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PickerModelsContractTest {
    @Test fun optionAndPendingDefaults() {
        val o = PickerOption("id", "Label")
        assertEquals("", o.description)
        val p = PendingPicker("p", "Title", listOf(o))
        assertEquals("", p.sessionId)
        assertEquals("", p.pluginId)
        assertEquals("id", p.options.single().id)
    }

    @Test fun pickerAnswerDefaultsToNoSelection() {
        val a = PickerAnswer()
        assertNull(a.selected)
        assertFalse(a.canceled)
    }

    @Test fun answerCopyModelsSelectionAndCancel() {
        val selected = PickerAnswer(selected = "x")
        val canceled = selected.copy(selected = null, canceled = true)
        assertEquals("x", selected.selected)
        assertNull(canceled.selected)
        assertTrue(canceled.canceled)
        assertEquals(selected, selected.copy())
    }
}
