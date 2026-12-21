package com.aiverse.feature.backup.domain

import org.junit.Assert.assertEquals
import org.junit.Test
class HandoffChannelValuesTest {
    @Test fun hasTwoChannels() { assertEquals(2, HandoffChannel.entries.size) }
}
