package com.aiverse.feature.credentials.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test
class GitCredentialEqualityTest {
    @Test fun dataClassEquality() { assertEquals(GitCredential("h", "h", "u", "t"), GitCredential("h", "h", "u", "t")) }
}
