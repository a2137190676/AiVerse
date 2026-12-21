package com.aiverse.feature.agent.domain.command

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SlashCommandModelContractTest {
    @Test fun kindHasActionAndSkill() {
        assertEquals(listOf(SlashCommandKind.ACTION, SlashCommandKind.SKILL), SlashCommandKind.entries)
    }

    @Test fun commandDefaultsDoNotAcceptArgsOrChildren() {
        val c = SlashCommand("status", "Show status", SlashCommandKind.ACTION)
        assertEquals("status", c.name)
        assertEquals("", c.name.take(0))
        assertFalse(c.acceptsArgs)
        assertTrue(c.children.isEmpty())
    }

    @Test fun childrenTreeAndArgsCanBeConfigured() {
        val child = SlashCommand("sub", "sub cmd", SlashCommandKind.ACTION, acceptsArgs = true)
        val parent = SlashCommand("root", "root cmd", SlashCommandKind.SKILL, children = listOf(child))
        assertEquals(1, parent.children.size)
        assertEquals("sub", parent.children[0].name)
        assertTrue(parent.children[0].acceptsArgs)
        assertFalse(parent.acceptsArgs)
    }

    @Test fun commandEqualityCoversAllFields() {
        val c = SlashCommand("a", "d", SlashCommandKind.ACTION)
        assertEquals(c, c.copy())
        assertTrue(c != c.copy(acceptsArgs = true))
        assertTrue(c != c.copy(kind = SlashCommandKind.SKILL))
        assertEquals(c.hashCode(), c.copy().hashCode())
    }

    @Test fun substituteReplacesEveryPlaceholder() {
        assertEquals("a 1 b 1", substituteArguments("a \$ARGUMENTS b \$ARGUMENTS", "1"))
        assertEquals("prefix", substituteArguments("prefix", ""))
        assertEquals("prefix", substituteArguments("prefix", "   "))
        assertEquals("prefix\n\n用户附加输入：args", substituteArguments("prefix", "args"))
    }
}
