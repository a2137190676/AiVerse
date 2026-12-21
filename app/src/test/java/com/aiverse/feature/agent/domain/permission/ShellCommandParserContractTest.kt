package com.aiverse.feature.agent.domain.permission

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ShellCommandParserContractTest {
    private fun a(cmd: String) = ShellCommandParser.analyze(cmd)

    @Test fun splitsTopLevelSegments() {
        val r = a("echo a && git status; ls | cat")
        assertEquals(4, r.segments.size)
        assertEquals(listOf("echo", "a"), r.segments[0])
        assertEquals(listOf("git", "status"), r.segments[1])
        assertEquals(listOf("ls"), r.segments[2])
        assertEquals(listOf("cat"), r.segments[3])
        assertTrue(r.analyzable)
    }

    @Test fun quotesHideSeparatorsAndStripQuotes() {
        val r = a("""echo "a && b | c" 'x ; y'""")
        assertEquals(1, r.segments.size)
        assertEquals(listOf("echo", "a && b | c", "x ; y"), r.segments[0])
        assertTrue(r.analyzable)
    }

    @Test fun emptyCommandHasNoSegments() {
        val r = a("   \n  ")
        assertTrue(r.segments.isEmpty())
        assertTrue(r.analyzable)
        assertTrue(r.blockers.isEmpty())
    }

    @Test fun commandSubstitutionOutsideQuotesBlocks() {
        val r = a("echo $(whoami)")
        assertFalse(r.analyzable)
        assertTrue(ShellCommandParser.BLOCK_COMMAND_SUBSTITUTION in r.blockers)
        assertTrue(r.blockers.any { it.contains("命令替换") })
    }

    @Test fun commandSubstitutionInsideDoubleQuotesBlocksButInsideSingleDoesNot() {
        assertFalse(a("echo \"$(whoami)\"").analyzable)
        assertTrue(a("echo '\$(whoami)'").analyzable)
        assertTrue(a("echo '`id`'").analyzable)
        assertFalse(a("echo `id`").analyzable)
        assertFalse(a("echo \"`id`\"").analyzable)
    }

    @Test fun backticksBlockAndDeduplicateReason() {
        val r = a("echo `a` `b`")
        assertFalse(r.analyzable)
        assertEquals(listOf(ShellCommandParser.BLOCK_BACKTICK), r.blockers)
    }

    @Test fun subshellAndGroupingParenthesesBlock() {
        listOf("(cd x && ls)", "echo (a)", "cat <(echo x)").forEach { cmd ->
            val r = a(cmd)
            assertFalse(cmd, r.analyzable)
            assertTrue(cmd, ShellCommandParser.BLOCK_SUBSHELL_GROUP in r.blockers)
        }
    }

    @Test fun absoluteOutputRedirectBlocksButRelativeAndTmpAllowed() {
        assertFalse(a("echo x > /etc/passwd").analyzable)
        assertFalse(a("echo x >>/var/log/a").analyzable)
        assertTrue(a("echo x > out.txt").analyzable)
        assertTrue(a("echo x > /tmp/out.txt").analyzable)
        assertTrue(a("cat < input.txt").analyzable)
    }

    @Test fun tmpRedirectWithParentTraversalStillBlocks() {
        val r = a("echo x > /tmp/../etc/passwd")
        assertFalse(r.analyzable)
        assertTrue(r.blockers.any { it.startsWith(ShellCommandParser.BLOCK_REDIRECT_ABSOLUTE_PREFIX) })
    }

    @Test fun unclosedSingleAndDoubleQuotesBlock() {
        assertEquals(listOf(ShellCommandParser.BLOCK_UNCLOSED_QUOTE), a("echo 'abc").blockers)
        assertEquals(listOf(ShellCommandParser.BLOCK_UNCLOSED_QUOTE), a("echo \"abc").blockers)
        assertFalse(a("echo 'abc").analyzable)
    }

    @Test fun escapedCharactersBecomeLiteral() {
        val r = a("""echo a\ b \${"$"}HOME""")
        assertEquals(listOf("echo", "a b", "\$HOME"), r.segments[0])
        assertTrue(r.analyzable)
    }

    @Test fun lineContinuationIsSkipped() {
        val r = a("echo a\\\nb")
        assertEquals(listOf("echo", "ab"), r.segments.single())
        assertTrue(r.analyzable)
    }

    @Test fun programPrefixSkipsLeadingEnvAssignments() {
        assertEquals("git", ShellCommandParser.programPrefix(listOf("FOO=1", "BAR=x", "git", "status")))
        assertNull(ShellCommandParser.programPrefix(listOf("A=1", "B=2")))
        assertNull(ShellCommandParser.programPrefix(emptyList()))
        assertEquals("cat", ShellCommandParser.programPrefix(listOf("cat", "a")))
    }

    @Test fun rmInfoHandlesFlagsAndTargets() {
        val r = ShellCommandParser.parseRmInfo(listOf("rm", "-rf", "build", "dist"))
        assertTrue(r.isRm)
        assertTrue(r.isRecursive)
        assertFalse(r.isWildcard)
        assertEquals(listOf("build", "dist"), r.targetPaths)
        val w = ShellCommandParser.parseRmInfo(listOf("FOO=1", "rm", "-r", "*.tmp"))
        assertTrue(w.isRecursive)
        assertTrue(w.isWildcard)
        val after = ShellCommandParser.parseRmInfo(listOf("rm", "--", "-weird"))
        assertEquals(listOf("-weird"), after.targetPaths)
        assertFalse(ShellCommandParser.parseRmInfo(listOf("ls", "-r")).isRm)
    }
}
