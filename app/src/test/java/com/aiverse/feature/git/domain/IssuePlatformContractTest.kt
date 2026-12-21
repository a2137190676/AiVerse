package com.aiverse.feature.git.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class IssuePlatformContractTest {
    @Test fun parsesHttpsForEachSupportedPlatform() {
        assertEquals(Triple(IssuePlatform.GITHUB, "o", "r"), parseIssueRepo("https://github.com/o/r"))
        assertEquals(Triple(IssuePlatform.GITEE, "o", "r"), parseIssueRepo("https://gitee.com/o/r"))
        assertEquals(Triple(IssuePlatform.GITCODE, "o", "r"), parseIssueRepo("https://gitcode.com/o/r"))
        assertEquals(Triple(IssuePlatform.GITCODE, "o", "r"), parseIssueRepo("https://atomgit.com/o/r"))
    }

    @Test fun stripsGitSuffixAndTrailingSlash() {
        assertEquals(Triple(IssuePlatform.GITHUB, "o", "r"), parseIssueRepo("https://github.com/o/r.git"))
        assertEquals(Triple(IssuePlatform.GITHUB, "o", "r"), parseIssueRepo("https://github.com/o/r/"))
        assertEquals(Triple(IssuePlatform.GITHUB, "o", "r"), parseIssueRepo("  https://github.com/o/r.git/  "))
    }

    @Test fun parsesScpStyleSshRemote() {
        assertEquals(Triple(IssuePlatform.GITHUB, "o", "r"), parseIssueRepo("git@github.com:o/r.git"))
        assertEquals(Triple(IssuePlatform.GITEE, "o", "r"), parseIssueRepo("git@gitee.com:o/r"))
        assertEquals(Triple(IssuePlatform.GITCODE, "o", "r"), parseIssueRepo("git@atomgit.com:o/r.git"))
    }

    @Test fun supportsHttpAndSshSchemes() {
        assertEquals(Triple(IssuePlatform.GITHUB, "o", "r"), parseIssueRepo("http://github.com/o/r"))
        assertEquals(Triple(IssuePlatform.GITHUB, "o", "r"), parseIssueRepo("ssh://github.com/o/r"))
    }

    @Test fun hostMatchingIsCaseInsensitiveAndAllowsSubdomain() {
        assertEquals(IssuePlatform.GITHUB, parseIssueRepo("HTTPS://GITHUB.COM/o/r")?.first)
        assertEquals(IssuePlatform.GITHUB, parseIssueRepo("https://www.github.com/o/r")?.first)
        assertEquals(IssuePlatform.GITEE, parseIssueRepo("https://enterprise.gitee.com/o/r")?.first)
        assertNull(parseIssueRepo("https://fakegithub.com/o/r"))
    }

    @Test fun rejectsBlankAndUnsupportedHosts() {
        assertNull(parseIssueRepo(""))
        assertNull(parseIssueRepo("   "))
        assertNull(parseIssueRepo("https://gitlab.com/o/r"))
        assertNull(parseIssueRepo("git@gitlab.com:o/r.git"))
        assertNull(parseIssueRepo("not a url"))
    }

    @Test fun rejectsMalformedOwnerOrRepo() {
        assertNull(parseIssueRepo("https://github.com/onlyowner"))
        assertNull(parseIssueRepo("https://github.com//repo"))
        assertNull(parseIssueRepo("https://github.com/owner/"))
        assertNull(parseIssueRepo("git@github.com:only.git"))
    }

    @Test fun keepsOnlyOwnerAndRepoForNestedPaths() {
        assertEquals(Triple(IssuePlatform.GITHUB, "o", "r"), parseIssueRepo("https://github.com/o/r/tree/main"))
    }

    @Test fun targetBuildsApiWebUrls() {
        val t = IssueTarget(IssuePlatform.GITHUB, "o", "r", "tok")
        assertEquals("https://api.github.com/repos/o/r", t.repoBase)
        assertEquals("https://github.com/o/r/issues", t.issueWebBase)
        val g = IssueTarget(IssuePlatform.GITEE, "o", "r", "tok")
        assertEquals("https://gitee.com/api/v5/repos/o/r", g.repoBase)
        assertEquals("https://gitee.com/o/r/issues", g.issueWebBase)
        val c = IssueTarget(IssuePlatform.GITCODE, "o", "r", "tok")
        assertEquals("https://api.gitcode.com/api/v5/repos/o/r", c.repoBase)
        assertEquals("https://gitcode.com/o/r/issues", c.issueWebBase)
    }

    @Test fun platformMetadataIsStable() {
        assertEquals("GitHub", IssuePlatform.GITHUB.label)
        assertEquals("Gitee", IssuePlatform.GITEE.label)
        assertEquals("GitCode", IssuePlatform.GITCODE.label)
        assertTrue(IssuePlatform.entries.all { it.supportsIssueWrite })
        assertEquals(3, IssuePlatform.entries.size)
        assertFalse(IssuePlatform.GITCODE.hosts.isEmpty())
    }
}
