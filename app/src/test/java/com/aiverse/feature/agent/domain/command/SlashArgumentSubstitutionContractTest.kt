package com.aiverse.feature.agent.domain.command

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SlashArgumentSubstitutionContractTest {
    @Test fun placeholderConstantsAreStable() {
        assertEquals("\$ARGUMENTS", ARGUMENTS_PLACEHOLDER)
        assertEquals("ACTION", SlashCommandKind.ACTION.name)
        assertEquals("SKILL", SlashCommandKind.SKILL.name)
    }

    @Test fun replacesEveryPlaceholderWithArguments() {
        assertEquals("one two and one two", substituteArguments("\$ARGUMENTS and \$ARGUMENTS", "one two"))
    }

    @Test fun appendsArgumentWhenTemplateHasNoPlaceholder() {
        assertEquals("prompt", substituteArguments("prompt", ""))
        assertEquals("prompt\n\n用户附加输入：tail", substituteArguments("prompt", "tail"))
    }

    @Test fun trimsArgumentsBeforeAppending() {
        assertEquals("prompt\n\n用户附加输入：  x  ", substituteArguments("prompt", "  x  "))
        assertEquals("prompt", substituteArguments("prompt", "   "))
    }

    @Test fun emptyArgumentsWithPlaceholderLeavesTemplateAroundIt() {
        assertEquals("before  after", substituteArguments("before \$ARGUMENTS after", ""))
    }

    @Test fun handlesMultilineArguments() {
        assertEquals(" line1\nline2 ", substituteArguments("\$ARGUMENTS", " line1\nline2 "))
    }

    @Test fun slashCommandChildrenDefaultEmpty() {
        val c = SlashCommand(name = "git", description = "Git", kind = SlashCommandKind.ACTION)
        assertTrue(c.children.isEmpty())
        assertFalse(c.acceptsArgs)
    }
}
