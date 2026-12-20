package com.aiverse.feature.credentials.domain.model

import org.junit.Assert.assertEquals
import org.junit.Test
class GitCredentialCopyTest {
    @Test fun copyChangesToken() { assertEquals("new", GitCredential("h", "h", "u", "old").copy(token = "new").token) }
}
