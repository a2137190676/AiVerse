package com.aiverse.feature.agent.domain.model

import com.aiverse.feature.agent.domain.skill.Skill
import com.aiverse.feature.agent.domain.skill.SkillScope
import com.aiverse.feature.agent.domain.skill.SkillEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SkillModelsContractTest {
    @Test fun skillScopeEntriesAreStable() {
        assertEquals(listOf("GLOBAL", "PROJECT", "PLUGIN"), SkillScope.entries.map { it.name })
        assertEquals(3, SkillScope.entries.size)
    }

    @Test fun skillDefaultsAreEmptyCollectionsAndNullDir() {
        val s = Skill(name = "pdf", description = "d", instructions = "body")
        assertTrue(s.requiredTools.isEmpty())
        assertTrue(s.fileWhitelist.isEmpty())
        assertNull(s.dirPath)
        assertEquals("body", s.instructions)
    }

    @Test fun skillEntryPreservesSkillAndScope() {
        val skill = Skill("pdf", "d", listOf("t"), listOf("/w"), "/skills/pdf", "do")
        val e = SkillEntry(skill = skill, scope = SkillScope.PROJECT)
        assertEquals(skill, e.skill)
        assertEquals(SkillScope.PROJECT, e.scope)
        assertEquals(e, e.copy())
        assertTrue(e != e.copy(scope = SkillScope.PLUGIN))
    }
}
