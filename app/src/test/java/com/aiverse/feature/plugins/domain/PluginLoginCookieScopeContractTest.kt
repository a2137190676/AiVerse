package com.aiverse.feature.plugins.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PluginLoginCookieScopeContractTest {
    @Test fun isInScopeMatchesExactHostAndSubdomainsOnly() {
        assertTrue(PluginLoginCookieScope.isInScope("example.com", "example.com"))
        assertTrue(PluginLoginCookieScope.isInScope("passport.example.com", "example.com"))
        assertTrue(PluginLoginCookieScope.isInScope("A.B.EXAMPLE.COM", "example.com"))
        assertTrue(PluginLoginCookieScope.isInScope("example.com.", "example.com"))
        assertFalse(PluginLoginCookieScope.isInScope("evilexample.com", "example.com"))
        assertFalse(PluginLoginCookieScope.isInScope("example.com.evil.com", "example.com"))
        assertFalse(PluginLoginCookieScope.isInScope("com", "example.com"))
        assertFalse(PluginLoginCookieScope.isInScope(null, "example.com"))
        assertFalse(PluginLoginCookieScope.isInScope("example.com", ""))
        assertFalse(PluginLoginCookieScope.isInScope("  ", "example.com"))
    }

    @Test fun scopedHostAcceptsOnlyHttpAndHttpsInsideScope() {
        assertEquals("sub.example.com", PluginLoginCookieScope.scopedHost("https://sub.example.com/path", "example.com"))
        assertEquals("example.com", PluginLoginCookieScope.scopedHost("HTTP://Example.COM:8080/x", "example.com"))
        assertNull(PluginLoginCookieScope.scopedHost("ftp://example.com/x", "example.com"))
        assertNull(PluginLoginCookieScope.scopedHost("javascript:alert(1)", "example.com"))
        assertNull(PluginLoginCookieScope.scopedHost("https://evil.com/x", "example.com"))
        assertNull(PluginLoginCookieScope.scopedHost("https://evilexample.com/x", "example.com"))
        assertNull(PluginLoginCookieScope.scopedHost(null, "example.com"))
        assertNull(PluginLoginCookieScope.scopedHost("  ", "example.com"))
        assertNull(PluginLoginCookieScope.scopedHost("http:///nohost", "example.com"))
        assertNull(PluginLoginCookieScope.scopedHost("ht tp://[bad", "example.com"))
        assertNull(PluginLoginCookieScope.scopedHost("https://example.com/x", ""))
    }

    @Test fun parseCookieInfoHandlesValuesWithEqualsAndAttributes() {
        val info = PluginLoginCookieScope.parseCookieInfo("sid=abc=def==; Path=/app; Domain=.example.com; Secure; HttpOnly; SameSite=Lax")
        assertEquals(PluginLoginCookieScope.CookieInfo("sid", ".example.com", "/app"), info)
        val minimal = PluginLoginCookieScope.parseCookieInfo("sid=1")
        assertEquals(PluginLoginCookieScope.CookieInfo("sid", null, "/"), minimal)
    }

    @Test fun parseCookieInfoRejectsMalformedLinesAndDefaultsBlankPath() {
        assertNull(PluginLoginCookieScope.parseCookieInfo(""))
        assertNull(PluginLoginCookieScope.parseCookieInfo("   "))
        assertNull(PluginLoginCookieScope.parseCookieInfo("novalue"))
        assertNull(PluginLoginCookieScope.parseCookieInfo("=value"))
        assertNull(PluginLoginCookieScope.parseCookieInfo(" ; Path=/"))
        assertNull(PluginLoginCookieScope.parseCookieInfo("=; Path=/"))
        val blankPath = PluginLoginCookieScope.parseCookieInfo("a=b; Path=; Domain=; Secure")
        assertEquals(PluginLoginCookieScope.CookieInfo("a", null, "/"), blankPath)
        val spaced = PluginLoginCookieScope.parseCookieInfo("  name = v ;domain= .x.com ; PATH = /p ")
        assertEquals(PluginLoginCookieScope.CookieInfo("name", ".x.com", "/p"), spaced)
    }

    @Test fun deletionForHostOnlyOmitsDomainAttribute() {
        val hostOnly = PluginLoginCookieScope.CookieInfo("sid", null, "/")
        assertEquals("sid=; Max-Age=0; Path=/", PluginLoginCookieScope.deletionFor(hostOnly, "www.example.com", "example.com"))
        val noDot = PluginLoginCookieScope.CookieInfo("sid", "example.com", "/a")
        assertEquals("sid=; Max-Age=0; Path=/a", PluginLoginCookieScope.deletionFor(noDot, "example.com", "example.com"))
        val bareDot = PluginLoginCookieScope.CookieInfo("sid", ".", "/")
        assertEquals("sid=; Max-Age=0; Path=/", PluginLoginCookieScope.deletionFor(bareDot, "example.com", "example.com"))
    }

    @Test fun deletionForDomainCookieKeepsDomainAndRejectsOutOfScope() {
        val domain = PluginLoginCookieScope.CookieInfo("sid", ".passport.example.com", "/p")
        assertEquals("sid=; Max-Age=0; Path=/p; Domain=.passport.example.com", PluginLoginCookieScope.deletionFor(domain, "passport.example.com", "example.com"))
        val escape = PluginLoginCookieScope.CookieInfo("sid", ".example.com", "/")
        assertNull(PluginLoginCookieScope.deletionFor(escape, "passport.example.com", "passport.example.com"))
        val blankName = PluginLoginCookieScope.CookieInfo(" ", null, "/")
        assertNull(PluginLoginCookieScope.deletionFor(blankName, "example.com", "example.com"))
        assertNull(PluginLoginCookieScope.deletionFor(PluginLoginCookieScope.CookieInfo("a", null, "/"), "evil.com", "example.com"))
    }

    @Test fun isDomainInScopeTreatsMissingDomainAsInScopeAndStripsLeadingDot() {
        assertTrue(PluginLoginCookieScope.isDomainInScope(null, "example.com"))
        assertTrue(PluginLoginCookieScope.isDomainInScope(".", "example.com"))
        assertTrue(PluginLoginCookieScope.isDomainInScope("example.com", "example.com"))
        assertTrue(PluginLoginCookieScope.isDomainInScope(".sub.example.com", "example.com"))
        assertFalse(PluginLoginCookieScope.isDomainInScope(".other.com", "example.com"))
    }

    @Test fun fallbackDeletionsEnumerateHostAndParentsUpToTarget() {
        val list = PluginLoginCookieScope.fallbackDeletions("a.b.example.com", "example.com", "sid")
        assertEquals(listOf(
            "sid=; Max-Age=0; Path=/",
            "sid=; Max-Age=0; Path=/; Domain=a.b.example.com",
            "sid=; Max-Age=0; Path=/; Domain=b.example.com",
            "sid=; Max-Age=0; Path=/; Domain=example.com"
        ), list)
        assertEquals(listOf("sid=; Max-Age=0; Path=/", "sid=; Max-Age=0; Path=/; Domain=example.com"),
            PluginLoginCookieScope.fallbackDeletions("example.com", "example.com", "sid"))
    }

    @Test fun fallbackDeletionsRejectsBlankOrOutOfScopeInputs() {
        assertTrue(PluginLoginCookieScope.fallbackDeletions("", "example.com", "sid").isEmpty())
        assertTrue(PluginLoginCookieScope.fallbackDeletions("example.com", "", "sid").isEmpty())
        assertTrue(PluginLoginCookieScope.fallbackDeletions("example.com", "example.com", "").isEmpty())
        assertTrue(PluginLoginCookieScope.fallbackDeletions("evil.com", "example.com", "sid").isEmpty())
        assertTrue(PluginLoginCookieScope.fallbackDeletions("evil-example.com", "example.com", "sid").isEmpty())
    }
}
