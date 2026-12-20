package com.aiverse.core.util

import org.junit.Assert.assertNotNull
import org.junit.Test
class ZipUtilEmptyEntriesTest {
    @Test fun emptyListStillZip() { assertNotNull(buildZip(emptyList())) }
}
