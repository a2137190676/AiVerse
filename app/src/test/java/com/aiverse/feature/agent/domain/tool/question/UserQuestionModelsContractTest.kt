package com.aiverse.feature.agent.domain.tool.question

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UserQuestionModelsContractTest {
    private val q = QuestionItem("Pick", "Choice", listOf(QuestionOption("A", "first"), QuestionOption("B", "second")))

    @Test fun defaultsForQuestionsAndSession() {
        val p = PendingUserQuestion("id", listOf(q))
        assertEquals("", p.sessionId)
        assertFalse(q.multiSelect)
        assertEquals("A", q.options[0].label)
        assertEquals("first", q.options[0].description)
    }

    @Test fun answerDefaultsToSubmitted() {
        val a = UserQuestionAnswer(listOf(SingleAnswer("Pick", listOf("A"))))
        assertEquals(QuestionResolution.SUBMITTED, a.resolution)
        assertNull(a.answers[0].customText)
    }

    @Test fun resolutionEnumCoversAllStates() {
        assertEquals(listOf("SUBMITTED", "SUPPLEMENT", "IGNORED"), QuestionResolution.entries.map { it.name })
        assertTrue(QuestionResolution.entries.size == 3)
    }

    @Test fun dataEqualityAndCopy() {
        val a = UserQuestionAnswer(listOf(SingleAnswer("Pick", listOf("A"), "custom")))
        assertEquals(a, a.copy())
        assertEquals(a.hashCode(), a.copy().hashCode())
        assertTrue(a != a.copy(resolution = QuestionResolution.IGNORED))
        assertEquals("custom", a.answers.single().customText)
    }
}
