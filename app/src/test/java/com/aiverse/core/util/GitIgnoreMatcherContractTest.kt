package com.aiverse.core.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GitIgnoreMatcherContractTest {
    @Test fun exactSegmentsMatchAnywhereWhenUnanchored() {
        assertTrue(GitIgnoreMatcher.matches("build", listOf("app", "build")))
        assertTrue(GitIgnoreMatcher.matches("build", listOf("build", "out")))
        assertFalse(GitIgnoreMatcher.matches("build", listOf("src", "main.kt")))
    }

    @Test fun anchoredPatternStartsFromRoot() {
        assertTrue(GitIgnoreMatcher.matches("/build", listOf("build", "x"), anchored = true))
        assertFalse(GitIgnoreMatcher.matches("build", listOf("app", "build"), anchored = true))
        assertFalse(GitIgnoreMatcher.matches("/dist/lib", listOf("src", "dist", "lib"), anchored = true))
        assertTrue(GitIgnoreMatcher.matches("/dist/lib", listOf("dist", "lib", "a"), anchored = true))
    }

    @Test fun wildcardExtensionMatchesAnyDepth() {
        assertTrue(GitIgnoreMatcher.matches("*.log", listOf("app.log")))
        assertTrue(GitIgnoreMatcher.matches("*.log", listOf("a", "b", "c.log")))
        assertFalse(GitIgnoreMatcher.matches("*.log", listOf("a", "log")))
        assertTrue(GitIgnoreMatcher.matches("*.class", listOf("src", "Main.class")))
    }

    @Test fun recursivePrefixOverridesAnchoring() {
        assertTrue(GitIgnoreMatcher.matches("**/build", listOf("a", "b", "build"), anchored = true))
        assertTrue(GitIgnoreMatcher.matches("**/tmp/x.txt", listOf("p", "tmp", "x.txt"), anchored = true))
        assertFalse(GitIgnoreMatcher.matches("**/build", listOf("a", "builder")))
    }

    @Test fun pathWithMultipleSegmentsMatchesAnywhere() {
        assertTrue(GitIgnoreMatcher.matches("build/*.log", listOf("build", "a.log")))
        assertTrue(GitIgnoreMatcher.matches("build/*.log", listOf("x", "build", "b.log")))
        assertFalse(GitIgnoreMatcher.matches("build/*.log", listOf("build", "a.txt")))
        assertFalse(GitIgnoreMatcher.matches("build/*.log", listOf("build")))
    }

    @Test fun segmentWildcardEscapesRegexSpecials() {
        assertTrue(GitIgnoreMatcher.matches("a.b", listOf("a.b")))
        assertFalse(GitIgnoreMatcher.matches("a.b", listOf("axb")))
        assertTrue(GitIgnoreMatcher.matches("a?b", listOf("a?b")))
        assertFalse(GitIgnoreMatcher.matches("a?b", listOf("axb")))
        assertTrue(GitIgnoreMatcher.matches("a+b", listOf("a+b")))
        assertTrue(GitIgnoreMatcher.matches("a(1)", listOf("a(1)")))
        assertTrue(GitIgnoreMatcher.matches("foo*bar", listOf("fooXYZbar")))
    }

    @Test fun trimsWhitespaceSlashesAndIgnoresEmptyPatterns() {
        assertFalse(GitIgnoreMatcher.matches("", listOf("a")))
        assertFalse(GitIgnoreMatcher.matches("   ", listOf("a")))
        assertFalse(GitIgnoreMatcher.matches("/", listOf("a")))
        assertTrue(GitIgnoreMatcher.matches("  /build/  ", listOf("x", "build")))
        assertTrue(GitIgnoreMatcher.matches("dist/", listOf("a", "dist")))
    }

    @Test fun patternLongerThanPathNeverMatches() {
        assertFalse(GitIgnoreMatcher.matches("a/b/c", listOf("a", "b")))
        assertFalse(GitIgnoreMatcher.matches("a/b", listOf("a")))
        assertFalse(GitIgnoreMatcher.matches("a/b/c", emptyList()))
    }

    @Test fun anyPatternCanIgnorePath() {
        val patterns = listOf("build", "*.tmp", "node_modules")
        assertTrue(GitIgnoreMatcher.isIgnored(patterns, listOf("x", "a.tmp")))
        assertTrue(GitIgnoreMatcher.isIgnored(patterns, listOf("node_modules", "pkg")))
        assertTrue(GitIgnoreMatcher.isIgnored(patterns, listOf("app", "build")))
        assertFalse(GitIgnoreMatcher.isIgnored(patterns, listOf("app", "src", "Main.kt")))
        assertFalse(GitIgnoreMatcher.isIgnored(emptyList(), listOf("any")))
    }
}
